package io.github.divinemaginmc.maginos.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.divinemaginmc.maginos.designsystem.MaginTheme
import io.github.divinemaginmc.maginos.home.HomeRoute
import io.github.divinemaginmc.maginos.home.MaginViewModel

/**
 * The real Android HOME activity.
 *
 * Responsibilities kept intentionally thin:
 *  • Window setup (edge-to-edge, no splash delay).
 *  • Compose entry point.
 *  • Lifecycle-driven app index refresh — cheap, only on resume.
 *  • Manual deep-link handling for the in-app "open settings" action.
 */
class MaginHomeActivity : ComponentActivity() {

    private lateinit var viewModel: MaginViewModel

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { _ ->
        // The prompt may or may not change the role; re-read the truth from the OS.
        viewModel.refreshHomeRole()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // No artificial splash hold: a launcher must be visible immediately.
        installSplashScreen().setKeepOnScreenCondition { false }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = MaginViewModel.from(this)
        viewModel.refreshHomeRole()

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val isDefaultHome by viewModel.isDefaultHome.collectAsStateWithLifecycle()
            MaginTheme {
                HomeRoute(
                    viewModel = viewModel,
                    state = state,
                    isDefaultHome = isDefaultHome,
                    onRequestHomeRole = {
                        when (HomeRoleController.requestRole(this, roleRequestLauncher)) {
                            HomeRoleController.RequestOutcome.AlreadyHome,
                            HomeRoleController.RequestOutcome.PromptShown -> Unit
                            HomeRoleController.RequestOutcome.NeedsSystemSettings ->
                                HomeRoleController.openHomeSettings(this)
                        }
                    },
                    onOpenSystemHomeSettings = { HomeRoleController.openHomeSettings(this) },
                    onOpenAppInfoForSelf = {
                        runCatching {
                            startActivity(
                                Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                    .setData(android.net.Uri.fromParts("package", packageName, null)),
                            )
                        }
                    },
                )
            }
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        // Keep the index truthful after installs made elsewhere, and re-check the role
        // because the user may have switched launchers while we were backgrounded.
        viewModel.refreshHomeRole()
        viewModel.syncNow()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == ACTION_SETTINGS) {
            runCatching { startActivity(Intent(this, io.github.divinemaginmc.maginos.settings.MaginSettingsActivity::class.java)) }
        }
    }

    companion object {
        const val ACTION_SETTINGS = "io.github.divinemaginmc.maginos.action.SETTINGS"
    }
}
