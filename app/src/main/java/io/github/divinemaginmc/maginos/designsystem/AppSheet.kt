package io.github.divinemaginmc.maginos.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.MaginRegistry

/**
 * Long-press app actions. This is deliberately *not* a generic Material bottom
 * sheet: it is a smoked-glass capsule card with the app's real identity at the
 * top and a short, honest list of OS-backed actions.
 */
@Composable
fun AppActionSheet(
    app: AppInfo,
    isPinned: Boolean,
    isFavorite: Boolean,
    ecosystemEntry: MaginRegistry.Matcher.Match?,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onLinkEcosystem: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        scrimColor = GenesisPalette.Scrim.copy(alpha = 0.72f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 18.dp)
                .glassPanel(RoundedCornerShape(RadiusLarge), elevated = true),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app = app, size = 54.dp, corner = 16.dp)
                    Spacer(Modifier.size(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = GenesisText.Title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = app.packageName,
                            style = GenesisText.Label.copy(letterSpacing = 0.4.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = GenesisPalette.TextSecondary.copy(alpha = 0.7f),
                        )
                        if (ecosystemEntry != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ecosystemEntry.entry.displayName + " · " + ecosystemEntry.entry.role,
                                style = GenesisText.Caption,
                                color = GenesisPalette.CrystalMint.copy(alpha = 0.9f),
                            )
                        }
                    }
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(GenesisPalette.CrystalMint, CircleShape),
                    )
                }
                Spacer(Modifier.height(18.dp))
                ActionRow(
                    title = androidx.compose.ui.res.stringResource(io.github.divinemaginmc.maginos.R.string.action_open),
                    subtitle = "Launch this application",
                    accent = true,
                    onClick = onOpen,
                )
                ActionRow(
                    title = androidx.compose.ui.res.stringResource(
                        if (isPinned) R_ACTION_UNPIN else R_ACTION_PIN,
                    ),
                    subtitle = if (isPinned) "Keep the dock for your daily essentials" else "Always within thumb reach",
                    onClick = onTogglePin,
                )
                ActionRow(
                    title = androidx.compose.ui.res.stringResource(
                        if (isFavorite) R_ACTION_REMOVE_FAVORITE else R_ACTION_ADD_FAVORITE,
                    ),
                    subtitle = "Place among your Home favorites",
                    onClick = onToggleFavorite,
                )
                if (onLinkEcosystem != null) {
                    ActionRow(
                        title = androidx.compose.ui.res.stringResource(R_ACTION_ADD_ECOSYSTEM),
                        subtitle = "Assign this app to a Magin product entry",
                        onClick = onLinkEcosystem,
                        divider = false,
                    )
                }
                ActionRow(
                    title = androidx.compose.ui.res.stringResource(R_ACTION_APP_INFO),
                    subtitle = "Android settings for this app",
                    onClick = onAppInfo,
                    divider = false,
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    divider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = GenesisText.BodyStrong,
                    color = if (accent) GenesisPalette.AuroraBlue else GenesisPalette.TextPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(text = subtitle, style = GenesisText.Caption)
            }
        }
        if (divider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GenesisPalette.HairlineSoft),
            )
        }
    }
}

private val R_ACTION_PIN = io.github.divinemaginmc.maginos.R.string.action_pin
private val R_ACTION_UNPIN = io.github.divinemaginmc.maginos.R.string.action_unpin
private val R_ACTION_ADD_FAVORITE = io.github.divinemaginmc.maginos.R.string.action_add_favorite
private val R_ACTION_REMOVE_FAVORITE = io.github.divinemaginmc.maginos.R.string.action_remove_favorite
private val R_ACTION_ADD_ECOSYSTEM = io.github.divinemaginmc.maginos.R.string.action_add_to_ecosystem
private val R_ACTION_APP_INFO = io.github.divinemaginmc.maginos.R.string.action_app_info

