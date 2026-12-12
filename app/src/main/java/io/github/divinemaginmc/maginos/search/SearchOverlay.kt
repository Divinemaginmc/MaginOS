package io.github.divinemaginmc.maginos.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Search is presented *inside* the drawer in Phase One (the drawer owns the
 * text field and the results list) so there is exactly one input surface and
 * one back behavior. This file exists as the seam for the optional future
 * dedicated search surface and Ask Magin hand-off, and is intentionally inert.
 */
@Composable
fun SearchOverlay(
    visible: Boolean,
    query: String,
    sections: SearchSections,
    onQueryChange: (String) -> Unit,
    onLaunch: (io.github.divinemaginmc.maginos.data.model.AppInfo) -> Unit,
    onDismiss: () -> Unit,
    askMaginEnabled: Boolean,
    onOpenSettings: () -> Unit,
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(Modifier) {
            // Reserved: dedicated full-bleed search. Phase One routes search through
            // the drawer so there is a single, tested implementation.
        }
    }
}

/** Keyboard/IME hardening helper used by the drawer's search field. */
@Composable
internal fun <T> rememberLifecycleState(flow: kotlinx.coroutines.flow.StateFlow<T>): T {
    val value by flow.collectAsStateWithLifecycle()
    return value
}
