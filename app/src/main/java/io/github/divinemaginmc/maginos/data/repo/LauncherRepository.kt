package io.github.divinemaginmc.maginos.data.repo

import android.content.Context
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import io.github.divinemaginmc.maginos.data.model.LauncherPrefs
import io.github.divinemaginmc.maginos.data.model.LaunchResult
import io.github.divinemaginmc.maginos.data.prefs.LauncherPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The single orchestration point between real platform state (apps) and
 * personalization (DataStore). ViewModels talk to this, never to the platform
 * directly, which keeps UI code free of lifecycle traps.
 */
class LauncherRepository(
    context: Context,
    private val scope: CoroutineScope,
) {
    val appRepository = AppRepository(context, scope)
    private val preferences = LauncherPreferences(context)
    private val selfPackage = context.packageName

    val prefs: StateFlow<LauncherPrefs> = preferences.prefs.stateIn(
        scope, SharingStarted.Eagerly, LauncherPrefs(),
    )

    val state: StateFlow<LauncherState> = combine(
        preferences.prefs,
        appRepository.apps,
        appRepository.syncing,
    ) { prefs, apps, syncing ->
        LauncherState(prefs = prefs, apps = apps, syncing = syncing)
    }.stateIn(scope, SharingStarted.Eagerly, LauncherState(LauncherPrefs(), emptyList(), true))

    fun start() {
        appRepository.start()
        scope.launch {
            // Seed once, after the first real app index arrives.
            appRepository.apps.collect { apps ->
                if (apps.isEmpty()) return@collect
                val current = prefs.value
                val seeded = LayoutSeeder.seed(current, apps, selfPackage) ?: return@collect
                preferences.updateDock(seeded.dock)
                if (seeded.favorites.isNotEmpty()) preferences.updateFavorites(seeded.favorites)
                preferences.markSeeded()
            }
        }
    }

    fun refreshNow() = appRepository.refreshNow()

    fun launch(app: AppInfo): LaunchResult = appRepository.launch(app)

    fun openAppInfo(app: AppInfo) = appRepository.openAppInfo(app)

    fun openSystemHomeSettings() = appRepository.openSystemHomeSettings()

    fun isPackageInstalled(pkg: String): Boolean = appRepository.isPackageInstalled(pkg)

    // ---- Personalization writes (all persisted locally) ----

    fun toggleDock(key: AppKey) = scope.launch { preferences.toggleDock(key.serialized) }
    fun toggleFavorite(key: AppKey) = scope.launch { preferences.toggleFavorite(key.serialized) }
    fun removeFromDock(key: AppKey) = scope.launch {
        preferences.updateDock(prefs.value.dock - key.serialized)
    }
    fun removeFromFavorites(key: AppKey) = scope.launch {
        preferences.updateFavorites(prefs.value.favorites - key.serialized)
    }
    fun moveDock(from: Int, to: Int) = scope.launch(Dispatchers.Default) {
        val list = prefs.value.dock.toMutableList()
        if (from !in list.indices || to !in list.indices) return@launch
        val item = list.removeAt(from)
        list.add(to, item)
        preferences.updateDock(list)
    }
    fun setColumns(value: Int) = scope.launch { preferences.setColumns(value) }
    fun setMaginIcons(value: Boolean) = scope.launch { preferences.setMaginIcons(value) }
    fun setReducedMotion(value: Boolean) = scope.launch { preferences.setReducedMotion(value) }
    fun setClockSeconds(value: Boolean) = scope.launch { preferences.setClockSeconds(value) }
    fun setShowEcosystem(value: Boolean) = scope.launch { preferences.setShowEcosystem(value) }
    fun dismissHomeHint() = scope.launch { preferences.dismissHomeHint() }
    fun setAskMaginEnabled(value: Boolean) = scope.launch { preferences.setAskMaginEnabled(value) }
    fun assignEcosystem(entryId: String, key: AppKey?) = scope.launch {
        preferences.assignEcosystemEntry(entryId, key?.serialized)
    }
    fun restoreDefaultDock() = scope.launch {
        val self = state.value.apps.firstOrNull { it.packageName == selfPackage }
        val list = buildList {
            if (self != null) add(self.key.serialized)
            // Add installed Magin products in registry order, capped for a tidy dock.
            state.value.ecosystem.filter { it.installed && it.app?.packageName != selfPackage }
                .take(4).forEach { add(it.app!!.key.serialized) }
        }
        preferences.updateDock(list)
    }

    fun syncNowOnResume() = appRepository.refreshNow()
}
