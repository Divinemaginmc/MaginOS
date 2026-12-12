package io.github.divinemaginmc.maginos.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.result.ActivityResultLauncher

/**
 * Official Home role handling.
 *
 * Policy:
 *  • Never force the user. We only *offer* the role through the sanctioned system
 *    prompt (RoleManager on API 29+) or the system Home settings screen.
 *  • On API 26–28, RoleManager does not exist; the documented path is the system
 *    "Home app" setting, which we open instead.
 *  • We also expose whether Magin OS currently holds the role so Settings can be
 *    honest ("you are Home" vs "you are installed as an app").
 */
object HomeRoleController {

    /**
     * `RoleManager.ROLE_HOME` is a compile-time String constant. Exposing it as a
     * getter (rather than a const field) keeps class loading off API 26 devices,
     * and every caller also checks [isRoleManagerAvailable] first.
     */
    @get:Suppress("InlinedApi")
    val HOME_ROLE: String
        get() = RoleManager.ROLE_HOME

    fun isRoleManagerAvailable(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            context.getSystemService(RoleManager::class.java) != null

    /** Is Magin OS the active Home app right now? */
    fun isDefaultHome(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(HOME_ROLE)) {
                return runCatching { rm.isRoleHeld(HOME_ROLE) }.getOrDefault(false)
            }
        }
        // Universal fallback: resolve the HOME intent and check our own package.
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = context.packageManager.resolveActivity(intent, 0)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    /**
     * Launch the official role prompt. Returns true when a prompt was started; the
     * caller observes the result through [registerLauncher].
     */
    fun requestRole(activity: Activity, launcher: ActivityResultLauncher<Intent>?): RequestOutcome {
        if (isDefaultHome(activity)) return RequestOutcome.AlreadyHome
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = activity.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(HOME_ROLE)) {
                if (launcher == null) return RequestOutcome.NeedsSystemSettings
                return runCatching {
                    launcher.launch(rm.createRequestRoleIntent(HOME_ROLE))
                    RequestOutcome.PromptShown
                }.getOrElse { RequestOutcome.NeedsSystemSettings }
            }
        }
        return RequestOutcome.NeedsSystemSettings
    }

    /** Open the documented system Home settings screen. */
    fun openHomeSettings(context: Context) {
        val intents = listOf(
            Intent("android.settings.HOME_SETTINGS"),
            Intent(android.provider.Settings.ACTION_HOME_SETTINGS),
            Intent(android.provider.Settings.ACTION_SETTINGS),
        )
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    enum class RequestOutcome {
        AlreadyHome,
        PromptShown,
        NeedsSystemSettings,
    }
}
