package io.github.divinemaginmc.maginos.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.R
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.repo.EcosystemSlot
import io.github.divinemaginmc.maginos.designsystem.AppIcon
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.GenesisText
import io.github.divinemaginmc.maginos.designsystem.MaginIcon
import io.github.divinemaginmc.maginos.designsystem.RadiusLarge
import io.github.divinemaginmc.maginos.designsystem.glassPanel
import androidx.compose.ui.res.stringResource

/**
 * The full Magin ecosystem collection.
 *
 * Honesty contract:
 *  • Installed products show their real identity and open the real app.
 *  • Missing products say "Not installed" and offer a manual link.
 *  • Future products are labelled as future and never offer a fake download.
 */
@Composable
fun EcosystemSheet(
    slots: List<EcosystemSlot>,
    showMaginIcons: Boolean,
    onOpen: (EcosystemSlot) -> Unit,
    onAssign: (EcosystemSlot) -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Transparent,
        scrimColor = GenesisPalette.Scrim.copy(alpha = 0.7f),
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp)
                .glassPanel(RoundedCornerShape(RadiusLarge), elevated = true),
        ) {
            SheetHeader(
                kicker = stringResource(R.string.ecosystem_subtitle),
                title = stringResource(R.string.ecosystem_title),
                trailing = "${slots.count { it.installed }} of ${slots.size} installed",
                onDismiss = onDismiss,
            )
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 18.dp, end = 18.dp, bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(slots, key = { it.entry.id }) { slot ->
                    EcosystemCard(
                        slot = slot,
                        showMaginIcons = showMaginIcons,
                        onOpen = { onOpen(slot) },
                        onAssign = { onAssign(slot) },
                    )
                }
                item(key = "learn") {
                    Text(
                        text = stringResource(R.string.ecosystem_missing_hint),
                        style = GenesisText.Caption,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EcosystemCard(
    slot: EcosystemSlot,
    showMaginIcons: Boolean,
    onOpen: () -> Unit,
    onAssign: () -> Unit,
) {
    val installed = slot.installed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(RoundedCornerShape(20.dp))
            .clickable(enabled = installed, onClick = onOpen)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            if (showMaginIcons || !installed) {
                MaginIcon(
                    drawableRes = slot.entry.iconRes,
                    label = slot.entry.displayName,
                    size = 52.dp,
                    corner = 14.dp,
                    modifier = Modifier.alpha(if (installed) 1f else 0.45f),
                )
            } else {
                AppIcon(app = slot.app!!, size = 52.dp, corner = 14.dp)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = slot.entry.displayName,
                    style = GenesisText.BodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (slot.manuallyAssigned) {
                    Spacer(Modifier.width(8.dp))
                    Badge(stringResource(R.string.ecosystem_manual_badge), GenesisPalette.AtmosphericViolet)
                }
                if (slot.isDebugMatch) {
                    Spacer(Modifier.width(8.dp))
                    Badge("DEBUG", GenesisPalette.CrystalMint)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(text = slot.entry.role, style = GenesisText.Caption)
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    installed -> slot.app?.let { "Installed · ${it.packageName}" } ?: ""
                    slot.entry.future -> "Planned product in the Magin ecosystem"
                    else -> stringResource(R.string.ecosystem_missing)
                },
                style = GenesisText.LabelSmall.copy(letterSpacing = 0.5.sp),
                color = when {
                    installed -> GenesisPalette.CrystalMint.copy(alpha = 0.8f)
                    else -> GenesisPalette.TextSecondary.copy(alpha = 0.6f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!slot.entry.future) {
            Text(
                text = if (installed) "OPEN" else "LINK",
                style = GenesisText.Label,
                color = if (installed) GenesisPalette.AuroraBlue else GenesisPalette.TextSecondary,
                modifier = Modifier
                    .clickable {
                        if (installed) onOpen() else onAssign()
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        }
    }
}

/**
 * Manual linking: the user picks any installed app for a registry entry when the
 * package identifiers are ambiguous. This is the only way an entry becomes
 * "installed" without an identifier match — no guessing.
 */
@Composable
fun AssignEcosystemSheet(
    slot: EcosystemSlot,
    apps: List<AppInfo>,
    onAssign: (AppInfo) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    val filtered = remember(filter, apps) {
        if (filter.isBlank()) apps
        else apps.filter {
            it.label.contains(filter, ignoreCase = true) ||
                it.packageName.contains(filter, ignoreCase = true)
        }
    }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Transparent,
        scrimColor = GenesisPalette.Scrim.copy(alpha = 0.72f),
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp)
                .glassPanel(RoundedCornerShape(RadiusLarge), elevated = true),
        ) {
            SheetHeader(
                kicker = "Assign an installed application",
                title = slot.entry.displayName,
                trailing = if (slot.installed) "Change link" else "Link app",
                onDismiss = onDismiss,
            )
            Text(
                text = stringResource(R.string.ecosystem_missing_hint),
                style = GenesisText.Caption,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Spacer(Modifier.height(10.dp))
            DrawerFilterField(
                value = filter,
                onChange = { filter = it },
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 14.dp, end = 14.dp, bottom = 20.dp,
                ),
            ) {
                if (slot.installed) {
                    item(key = "clear") {
                        Text(
                            text = stringResource(R.string.ecosystem_clear_assignment),
                            style = GenesisText.Label,
                            color = GenesisPalette.AuroraBlue,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onClear)
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                        )
                    }
                }
                items(filtered, key = { it.key.serialized }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAssign(app) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(app = app, size = 40.dp, corner = 11.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.label, style = GenesisText.BodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                app.packageName,
                                style = GenesisText.LabelSmall.copy(letterSpacing = 0.3.sp),
                                color = GenesisPalette.TextSecondary.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerFilterField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = GenesisText.Input.copy(fontSize = 15.sp),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(GenesisPalette.CrystalMint),
        modifier = modifier
            .fillMaxWidth()
            .background(GenesisPalette.SurfaceRaised.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        "Filter by name or package",
                        style = GenesisText.Body,
                        color = GenesisPalette.TextSecondary.copy(alpha = 0.55f),
                    )
                }
                inner()
            }
        },
    )
}

@Composable
fun SheetHeader(
    kicker: String,
    title: String,
    trailing: String?,
    onDismiss: () -> Unit,
) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(26.dp)
                    .height(2.dp)
                    .background(GenesisPalette.CrystalMint.copy(alpha = 0.8f), RoundedCornerShape(50)),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = kicker.uppercase(),
                style = GenesisText.LabelSmall,
                color = GenesisPalette.TextSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "CLOSE",
                style = GenesisText.LabelSmall,
                color = GenesisPalette.TextSecondary.copy(alpha = 0.8f),
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = title,
                style = GenesisText.Title.copy(fontSize = 26.sp),
                modifier = Modifier.weight(1f),
            )
            if (trailing != null) {
                Text(text = trailing, style = GenesisText.LabelSmall, color = GenesisPalette.CrystalMint.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun Badge(text: String, tint: Color) {
    Text(
        text = text.uppercase(),
        style = GenesisText.LabelSmall.copy(fontSize = 7.5.sp, letterSpacing = 0.8.sp),
        color = tint,
        modifier = Modifier
            .background(tint.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
