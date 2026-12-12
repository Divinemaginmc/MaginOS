package io.github.divinemaginmc.maginos.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.MaginTheme
import io.github.divinemaginmc.maginos.home.MaginViewModel

/**
 * Standalone Settings activity.
 *
 * Home presents Settings as an in-place overlay for speed. This activity is the
 * deep-link / long-press-shortcut entry and renders the same content, so there is
 * no duplicated settings logic. It opens as an ordinary app activity and never
 * interferes with the Home role.
 */
class MaginSettingsActivity : ComponentActivity() {

    /** Stable Activity reference for lambdas composed inside BoxScope. */
    private val activity get() = this

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = MaginViewModel.from(this)
        viewModel.refreshHomeRole()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val isDefaultHome by viewModel.isDefaultHome.collectAsStateWithLifecycle()
            MaginTheme {
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .fillMaxSize()
                        .background(GenesisPalette.Background),
                ) {
                    SettingsOverlay(
                        state = state,
                        isDefaultHome = isDefaultHome,
                        onRequestHomeRole = {
                            // This activity has no ActivityResult plumbing for the role prompt,
                            // so it routes straight to the documented system Home settings screen.
                            io.github.divinemaginmc.maginos.launcher.HomeRoleController
                                .openHomeSettings(activity)
                        },
                        onOpenSystemHomeSettings = {
                            io.github.divinemaginmc.maginos.launcher.HomeRoleController.openHomeSettings(activity)
                        },
                        onOpenAppInfoForSelf = {
                            runCatching {
                                startActivity(
                                    android.content.Intent(
                                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    ).setData(android.net.Uri.fromParts("package", packageName, null)),
                                )
                            }
                        },
                        viewModel = viewModel,
                        onDismiss = { finish() },
                    )
                }
            }
        }
    }
}
