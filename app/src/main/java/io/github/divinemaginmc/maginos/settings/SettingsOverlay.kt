package io.github.divinemaginmc.maginos.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.BuildConfig
import io.github.divinemaginmc.maginos.R
import io.github.divinemaginmc.maginos.data.model.LauncherPrefs
import io.github.divinemaginmc.maginos.data.repo.LauncherState
import io.github.divinemaginmc.maginos.designsystem.GenesisCoreMark
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.GenesisText
import io.github.divinemaginmc.maginos.designsystem.Gutter
import io.github.divinemaginmc.maginos.designsystem.RadiusLarge
import io.github.divinemaginmc.maginos.designsystem.SectionLabel
import io.github.divinemaginmc.maginos.designsystem.glassPanel
import io.github.divinemaginmc.maginos.home.MaginViewModel

/**
 * In-Home Settings surface.
 *
 * Presented as a full overlay (not a second Activity) so opening Settings is
 * instant and Home state survives untouched. The standalone
 * [MaginSettingsActivity] exists only for deep links and shares this content.
 */
@Composable
fun SettingsOverlay(
    state: LauncherState,
    isDefaultHome: Boolean,
    onRequestHomeRole: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onOpenAppInfoForSelf: () -> Unit,
    viewModel: MaginViewModel,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to GenesisPalette.Background,
                    1f to Color(0xFF0B0F16),
                ),
            )
            .testTag("settings_overlay"),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Gutter),
        ) {
            Spacer(Modifier.height(14.dp))
            SettingsTopBar(onDismiss = onDismiss)
            Spacer(Modifier.height(18.dp))

            HomeRoleCard(
                isDefaultHome = isDefaultHome,
                onRequestHomeRole = onRequestHomeRole,
                onOpenSystemHomeSettings = onOpenSystemHomeSettings,
            )

            Spacer(Modifier.height(22.dp))

            SettingsGroup(stringResource(R.string.settings_personalization)) {
                ToggleRow(
                    title = stringResource(R.string.settings_show_magin_icons),
                    subtitle = stringResource(R.string.settings_show_magin_icons_desc),
                    checked = state.prefs.maginIcons,
                    onCheckedChange = viewModel::setMaginIcons,
                )
                ToggleRow(
                    title = stringResource(R.string.settings_show_ecosystem_rail),
                    subtitle = "A compact Magin collection beneath your favorites.",
                    checked = state.prefs.showEcosystem,
                    onCheckedChange = viewModel::setShowEcosystem,
                )
                ToggleRow(
                    title = stringResource(R.string.settings_reduced_motion),
                    subtitle = stringResource(R.string.settings_reduced_motion_desc),
                    checked = state.prefs.reducedMotion,
                    onCheckedChange = viewModel::setReducedMotion,
                )
                ToggleRow(
                    title = stringResource(R.string.settings_show_clock_seconds),
                    subtitle = "Adds a live seconds counter to the Genesis clock.",
                    checked = state.prefs.clockSeconds,
                    onCheckedChange = viewModel::setClockSeconds,
                    last = false,
                )
                ColumnsRow(
                    selected = state.prefs.columns,
                    onSelect = viewModel::setColumns,
                )
            }

            Spacer(Modifier.height(22.dp))

            SettingsGroup(stringResource(R.string.settings_home_experience)) {
                ActionRow(
                    title = stringResource(R.string.settings_restore_favorites),
                    subtitle = stringResource(R.string.settings_restore_favorites_desc),
                    action = stringResource(R.string.action_reset),
                    onAction = viewModel::restoreDefaultDock,
                )
                ActionRow(
                    title = "Application info",
                    subtitle = "Android settings for Magin OS.",
                    action = "OPEN",
                    onAction = onOpenAppInfoForSelf,
                )
                ActionRow(
                    title = stringResource(R.string.settings_default_home),
                    subtitle = stringResource(R.string.settings_default_home_desc),
                    action = "HOME",
                    onAction = onRequestHomeRole,
                )
            }

            Spacer(Modifier.height(22.dp))

            SettingsGroup(stringResource(R.string.settings_about)) {
                InfoRow(stringResource(R.string.settings_version), "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                InfoRow("Design codename", stringResource(R.string.genesis_codename))
                InfoRow("Application ID", BuildConfig.APPLICATION_ID)
                InfoRow("Minimum Android", "8.0 (API 26)")
                InfoRow(
                    stringResource(R.string.settings_local_only),
                    stringResource(R.string.settings_local_only_desc),
                )
            }

            Spacer(Modifier.height(26.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GenesisCoreMark(size = 54.dp, reducedMotion = state.prefs.reducedMotion)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.tagline),
                    style = GenesisText.Caption,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "GENESIS · PHASE ONE",
                    style = GenesisText.LabelSmall.copy(letterSpacing = 2.sp),
                    color = GenesisPalette.TextSecondary.copy(alpha = 0.45f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
fun SettingsTopBar(onDismiss: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            SectionLabel("MAGIN OS")
            Spacer(Modifier.height(4.dp))
            Text(text = stringResource(R.string.settings_title), style = GenesisText.Title)
        }
        Box(
            Modifier
                .size(40.dp)
                .border(1.dp, GenesisPalette.Hairline, CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
                val w = 1.6.dp.toPx()
                drawLine(
                    color = GenesisPalette.TextSecondary,
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                    strokeWidth = w,
                )
                drawLine(
                    color = GenesisPalette.TextSecondary,
                    start = androidx.compose.ui.geometry.Offset(size.width, 0f),
                    end = androidx.compose.ui.geometry.Offset(0f, size.height),
                    strokeWidth = w,
                )
            }
        }
    }
}

@Composable
private fun HomeRoleCard(
    isDefaultHome: Boolean,
    onRequestHomeRole: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .glassPanel(RoundedCornerShape(RadiusLarge), elevated = true)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(
                        if (isDefaultHome) GenesisPalette.CrystalMint else GenesisPalette.AuroraBlue,
                        CircleShape,
                    ),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isDefaultHome) {
                    stringResource(R.string.settings_is_default_home)
                } else {
                    stringResource(R.string.settings_is_not_default_home)
                },
                style = GenesisText.BodyStrong,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.role_settings_hint),
            style = GenesisText.Caption,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isDefaultHome) {
                PrimaryChip(
                    text = stringResource(R.string.role_request),
                    onClick = onRequestHomeRole,
                    modifier = Modifier.weight(1f),
                )
            }
            GhostChip(
                text = stringResource(R.string.role_open_system_home_settings),
                onClick = onOpenSystemHomeSettings,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PrimaryChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(46.dp)
            .background(GenesisPalette.TextPrimary, RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = GenesisText.Label.copy(letterSpacing = 0.8.sp),
            color = GenesisPalette.Ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun GhostChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(46.dp)
            .border(1.dp, GenesisPalette.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = GenesisText.Caption,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        SectionLabel(title)
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .glassPanel(RoundedCornerShape(RadiusLarge))
                .padding(horizontal = 18.dp, vertical = 6.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    last: Boolean = false,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(text = title, style = GenesisText.BodyStrong)
                Spacer(Modifier.height(3.dp))
                Text(text = subtitle, style = GenesisText.Caption)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GenesisPalette.Ink,
                    checkedTrackColor = GenesisPalette.CrystalMint,
                    uncheckedThumbColor = GenesisPalette.TextSecondary,
                    uncheckedTrackColor = GenesisPalette.SurfaceRaised,
                    uncheckedBorderColor = GenesisPalette.Hairline,
                ),
            )
        }
        if (!last) Divider()
    }
}

@Composable
private fun ColumnsRow(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = stringResource(R.string.settings_grid), style = GenesisText.BodyStrong)
            Spacer(Modifier.height(3.dp))
            Text(text = stringResource(R.string.settings_grid_desc), style = GenesisText.Caption)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LauncherPrefs.ColumnOptions.forEach { option ->
                val active = option == selected
                Box(
                    Modifier
                        .size(36.dp)
                        .background(
                            if (active) GenesisPalette.CrystalMint.copy(alpha = 0.16f) else Color.Transparent,
                            RoundedCornerShape(11.dp),
                        )
                        .border(
                            1.dp,
                            if (active) GenesisPalette.CrystalMint.copy(alpha = 0.6f) else GenesisPalette.Hairline,
                            RoundedCornerShape(11.dp),
                        )
                        .clickable { onSelect(option) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.toString(),
                        style = GenesisText.Label,
                        color = if (active) GenesisPalette.CrystalMint else GenesisPalette.TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRow(title: String, subtitle: String, action: String, onAction: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onAction)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(text = title, style = GenesisText.BodyStrong)
                Spacer(Modifier.height(3.dp))
                Text(text = subtitle, style = GenesisText.Caption)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = action,
                style = GenesisText.Label,
                color = GenesisPalette.AuroraBlue,
            )
        }
        Divider()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(text = label, style = GenesisText.Body, modifier = Modifier.weight(1f))
            Text(
                text = value,
                style = GenesisText.Caption,
                color = GenesisPalette.TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.2f),
            )
        }
        Divider()
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(GenesisPalette.HairlineSoft),
    )
}
