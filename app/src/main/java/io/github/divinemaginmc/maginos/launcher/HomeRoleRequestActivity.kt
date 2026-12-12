package io.github.divinemaginmc.maginos.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Invisible trampoline for the official Home role prompt.
 *
 * Some OEM shells only route the HOME_ROLE request through an activity. This
 * exists so the request behaves identically from Settings, and it never performs
 * a switch on its own — the system prompt does the asking, the user decides.
 */
class HomeRoleRequestActivity : ComponentActivity() {

    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (HomeRoleController.requestRole(this, launcher)) {
            HomeRoleController.RequestOutcome.AlreadyHome,
            HomeRoleController.RequestOutcome.NeedsSystemSettings -> openSettingsAndFinish()
            HomeRoleController.RequestOutcome.PromptShown -> Unit
        }
    }

    private fun openSettingsAndFinish() {
        runCatching {
            startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        finish()
    }
}
