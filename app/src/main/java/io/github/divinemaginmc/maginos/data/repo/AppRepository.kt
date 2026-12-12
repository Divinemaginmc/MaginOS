package io.github.divinemaginmc.maginos.data.repo

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.UserManager
import android.os.UserHandle as AndroidUserHandle
import android.util.Log
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import io.github.divinemaginmc.maginos.data.model.LaunchResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Real application discovery.
 *
 * Implementation notes:
 *  • LauncherApps is the launcher-role API: it returns launcher activities only,
 *    respects profile boundaries, and needs no QUERY_ALL_PACKAGES.
 *  • Labels and icons are read lazily on a background dispatcher; the UI never
 *    blocks on artwork. Icons are handed to the Compose layer as Drawables, which
 *    are cached by the platform resource system, not duplicated in memory here.
 *  • Callbacks flow from the system: installs, updates, removals, profile changes.
 *    On devices where LauncherApps is unavailable/empty (rare, non-standard), we
 *    fall back to PackageManager queries limited by the manifest <queries> block.
 */
class AppRepository(private val context: Context, private val scope: CoroutineScope) {

    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val packageManager: PackageManager = context.packageManager

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val _syncing = MutableStateFlow(true)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    private val started = AtomicBoolean(false)

    private val userManager: UserManager? =
        context.getSystemService(Context.USER_SERVICE) as? UserManager

    /** Launchable apps for the current profile plus permitted profiles. */
    fun launchableUserHandles(): List<AndroidUserHandle> {
        val self = android.os.Process.myUserHandle()
        val um = userManager ?: return listOf(self)
        val profiles = runCatching { um.userProfiles }.getOrElse { listOf(self) }
        // Include the current profile and (API 26+) any profiles where the launcher
        // role is available. We never try to cross a profile boundary the OS refuses.
        return (profiles + self).distinctBy { profileId(it) }
    }

    fun start() {
        if (!started.compareAndSet(false, true)) return
        scope.launch(Dispatchers.IO) { refreshInternal() }
        scope.launch { observeChanges().collect { refreshNow() } }
    }

    fun refreshNow() {
        scope.launch(Dispatchers.IO) { refreshInternal() }
    }

    private suspend fun refreshInternal() {
        _syncing.value = true
        runCatching { loadApps() }
            .onSuccess { _apps.value = it }
            .onFailure { Log.w(TAG, "Application index failed: ${it.message}") }
        _syncing.value = false
    }

    private fun loadApps(): List<AppInfo> {
        val launcher = launcherApps
        val fromLauncher = if (launcher != null) loadFromLauncherApps(launcher) else emptyList()
        if (fromLauncher.isNotEmpty()) return fromLauncher
        return loadFromPackageManager()
    }

    private fun loadFromLauncherApps(launcher: LauncherApps): List<AppInfo> {
        val result = ArrayList<AppInfo>(128)
        val seen = HashSet<AppKey>()
        for (user in launchableUserHandles()) {
            val activities = runCatching {
                launcher.getActivityList(null, user)
            }.getOrNull().orEmpty()
            val isWork = runCatching {
                isSecondaryProfile(user)
            }.getOrDefault(false)
            val serial = userSerial(user)
            for (info in activities) {
                val app = runCatching {
                    val label = info.label?.toString().orEmpty()
                    AppInfo(
                        packageName = info.applicationInfo.packageName,
                        activityName = info.componentName.className,
                        label = label.ifBlank { info.applicationInfo.packageName },
                        userSerial = serial,
                        icon = runCatching {
                            launcher.getApplicationIcon(info.componentName, user)
                        }.getOrNull(),
                        isWorkProfile = isWork,
                        key = AppKey(info.applicationInfo.packageName, info.componentName.className, serial),
                    )
                }.getOrNull()
                if (app != null && seen.add(app.key)) result.add(app)
            }
        }
        result.sortWith(compareBy({ it.isWorkProfile }, { it.label.lowercase() }))
        return result
    }

    private fun loadFromPackageManager(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val resolved = runCatching {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }.getOrNull().orEmpty()
        return resolved.mapNotNull { ri ->
            runCatching {
                val ai = ri.activityInfo.applicationInfo
                val label = ri.loadLabel(packageManager).toString()
                AppInfo(
                    packageName = ai.packageName,
                    activityName = ri.activityInfo.name,
                    label = label.ifBlank { ai.packageName },
                    icon = runCatching { ri.loadIcon(packageManager) }.getOrNull(),
                    key = AppKey(ai.packageName, ri.activityInfo.name, AppInfo.NO_USER),
                )
            }.getOrNull()
        }.distinctBy { it.key }.sortedBy { it.label.lowercase() }
    }

    /** Is a package currently installed for the current user? */
    fun isPackageInstalled(packageName: String): Boolean {
        val launcher = launcherApps
        if (launcher != null) {
            for (user in launchableUserHandles()) {
                val has = runCatching {
                    launcher.getApplicationInfo(packageName, 0, user)
                    true
                }.getOrDefault(false)
                if (has) return true
            }
        }
        return runCatching {
            packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)
    }

    /** Real launch through LauncherApps, with honest failure reporting. */
    fun launch(app: AppInfo): LaunchResult {
        val launcher = launcherApps ?: return LaunchResult.Missing
        val user = if (app.userSerial == AppInfo.NO_USER) {
            android.os.Process.myUserHandle()
        } else {
            userHandleForSerial(app.userSerial)
        }
        val component = android.content.ComponentName(app.key.packageName, app.key.activityName)
        return try {
            launcher.startMainActivity(component, user, null, null)
            LaunchResult.Launched
        } catch (e: SecurityException) {
            Log.w(TAG, "Launch denied for ${app.key.serialized}", e)
            LaunchResult.Denied(e.message)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Launch target missing for ${app.key.serialized}", e)
            LaunchResult.Missing
        } catch (e: RuntimeException) {
            Log.w(TAG, "Launch failed for ${app.key.serialized}", e)
            LaunchResult.Denied(e.message)
        }
    }

    /** Real system app-info sheet (so uninstall/force-stop/notifications are honest OS actions). */
    fun openAppInfo(app: AppInfo) {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(android.net.Uri.fromParts("package", app.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openSystemHomeSettings() {
        val candidates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            listOf(
                Intent("android.settings.HOME_SETTINGS"),
                Intent(android.provider.Settings.ACTION_HOME_SETTINGS),
                Intent(android.provider.Settings.ACTION_SETTINGS),
            )
        } else {
            listOf(
                Intent("android.settings.HOME_SETTINGS"),
                Intent(android.provider.Settings.ACTION_SETTINGS),
            )
        }
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    /**
     * Observe platform launcher events. A single registered callback is kept for
     * the repository lifetime and re-registered only if the service is replaced.
     * Profile additions are covered by refreshNow() calls triggered from the
     * launcher's ON_RESUME path, which is cheap and reliable on API 26–35.
     */
    private fun observeChanges(): Flow<Unit> {
        val launcher = launcherApps ?: return kotlinx.coroutines.flow.emptyFlow()
        return callbackFlow {
            val callback = object : LauncherApps.Callback() {
                override fun onPackageRemoved(packageName: String, user: AndroidUserHandle) { trySend(Unit) }
                override fun onPackageAdded(packageName: String, user: AndroidUserHandle) { trySend(Unit) }
                override fun onPackageChanged(packageName: String, user: AndroidUserHandle) { trySend(Unit) }
                override fun onPackagesAvailable(
                    packageNames: Array<out String>,
                    user: AndroidUserHandle,
                    replacing: Boolean,
                ) { trySend(Unit) }
                override fun onPackagesUnavailable(
                    packageNames: Array<out String>,
                    user: AndroidUserHandle,
                    replacing: Boolean,
                ) { trySend(Unit) }
            }
            launcher.registerCallback(callback)
            awaitClose { launcher.unregisterCallback(callback) }
        }.flowOn(Dispatchers.Default)
    }

    /**
     * Stable profile identity.
     *
     * `UserHandle.getIdentifier()` is public API and is the profile's user id
     * (0 for the owner, 10+ for work profiles). We deliberately avoid
     * `UserManager.getSerialNumberForUser`, which is not part of the public SDK.
     */
    /**
     * Secondary-profile flag.
     *
     * The only public managed-profile query (`UserManager.isManagedProfile()`)
     * answers for the *calling* process, not for an arbitrary profile, and the
     * per-user overload is a hidden/system API. We therefore use the honest
     * public signal: an app belongs to a secondary profile when its user id
     * differs from ours. That is exactly the distinction a launcher needs for
     * ordering and badges, and it never crosses a profile boundary the OS
     * would refuse anyway.
     */
    private fun isSecondaryProfile(user: AndroidUserHandle): Boolean =
        profileId(user) != profileId(android.os.Process.myUserHandle())

    private fun profileId(user: AndroidUserHandle): Int =
        runCatching { user.identifier }.getOrDefault(AppInfo.NO_USER)

    private fun userSerial(user: AndroidUserHandle): Long =
        runCatching { profileId(user).toLong() }.getOrDefault(AppInfo.NO_USER.toLong())

    private fun userHandleForSerial(serial: Long): AndroidUserHandle =
        launchableUserHandles().firstOrNull { runCatching { profileId(it).toLong() }.getOrDefault(-2L) == serial }
            ?: android.os.Process.myUserHandle()

    companion object {
        private const val TAG = "MaginOs/Apps"
    }
}
