package io.github.divinemaginmc.maginos.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.R
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.MaginRegistry
import io.github.divinemaginmc.maginos.data.repo.EcosystemSlot
import io.github.divinemaginmc.maginos.data.repo.LauncherState
import io.github.divinemaginmc.maginos.designsystem.AppIcon
import io.github.divinemaginmc.maginos.designsystem.AppActionSheet
import io.github.divinemaginmc.maginos.designsystem.GenesisCoreMark
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.GenesisText
import io.github.divinemaginmc.maginos.designsystem.Gutter
import io.github.divinemaginmc.maginos.designsystem.MaginIcon
import io.github.divinemaginmc.maginos.designsystem.SectionLabel
import io.github.divinemaginmc.maginos.designsystem.glassPanel
import io.github.divinemaginmc.maginos.designsystem.RadiusLarge
import io.github.divinemaginmc.maginos.drawer.AppDrawer
import io.github.divinemaginmc.maginos.settings.SettingsOverlay

/**
 * The Home surface.
 *
 * Composition order (bottom → top):
 *   1. Original Genesis wallpaper, cover-cropped, fixed to the viewport.
 *   2. Aurora wash + vignette for legibility (static, no animated rendering).
 *   3. Clock / date / greeting with the Genesis Core.
 *   4. Home favorites grid.
 *   5. Ecosystem rail (optional).
 *   6. Dock (smoked glass capsule) + search pill.
 *   7. Drawer (swipe-up) and search overlay as full-height layers.
 */
@Composable
fun HomeRoute(
    viewModel: MaginViewModel,
    state: LauncherState,
    isDefaultHome: Boolean,
    onRequestHomeRole: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onOpenAppInfoForSelf: () -> Unit,
) {
    val prefs = state.prefs
    var selectedApp by remember { mutableStateOf<AppInfo?>(null) }
    var showEcosystemSheet by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var assignForEntry by remember { mutableStateOf<EcosystemSlot?>(null) }

    val message by viewModel.message.collectAsStateSafe()
    val drawerOpen by viewModel.drawerOpen.collectAsStateSafe()
    val query by viewModel.query.collectAsStateSafe()
    val recentApps by viewModel.recentApps.collectAsStateSafe()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GenesisPalette.Background)
            .testTag("home_root"),
    ) {
        GenesisWallpaper(reduced = prefs.reducedMotion)
        AuroraWash()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            HomeHeader(
                isDefaultHome = isDefaultHome,
                reducedMotion = prefs.reducedMotion,
                onOpenSettings = { showSettings = true },
            )

            Spacer(Modifier.weight(1f))

            HeroClock(state = state)

            if (recentApps.isNotEmpty()) {
                RecentRail(apps = recentApps, onLaunch = { viewModel.launch(it) }, onLongPress = { selectedApp = it })
            }

            Spacer(Modifier.height(26.dp))

            // Favorites grid — the visual heart of Home.
            FavoritesArea(
                state = state,
                onLaunch = { viewModel.launch(it) },
                onLongPress = { selectedApp = it },
                onOpenDrawer = { viewModel.openDrawer() },
            )

            if (prefs.showEcosystem) {
                EcosystemRail(
                    slots = state.ecosystem,
                    showMaginIcons = prefs.maginIcons,
                    onOpenEntry = { slot -> slot.app?.let { viewModel.launch(it) } ?: run { showEcosystemSheet = true } },
                    onOpenAll = { showEcosystemSheet = true },
                )
            }

            Spacer(Modifier.height(14.dp))

            SearchPill(
                onOpenSearch = {
                    viewModel.openDrawer()
                },
            )

            Spacer(Modifier.height(10.dp))

            Dock(
                apps = state.dockApps,
                onLaunch = { viewModel.launch(it) },
                onLongPress = { selectedApp = it },
                onOpenDrawer = { viewModel.openDrawer() },
                reducedMotion = prefs.reducedMotion,
            )

            Spacer(Modifier.height(12.dp))
        }

        // Swipe-up affordance on the lower third of Home. Uses a drag detector, not
        // continuous rendering; gesture ends in a single spring to the drawer.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.28f)
                .align(Alignment.BottomCenter)
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onVerticalDrag = { _, delta ->
                            total += delta
                        },
                        onDragEnd = {
                            if (total < -48f) viewModel.openDrawer()
                        },
                    )
                },
        )

        // Drawer layer
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        ) {
            AppDrawer(
                state = state,
                query = query,
                onQueryChange = { viewModel.setQuery(it) },
                onLaunch = { viewModel.launch(it) },
                onLongPress = { selectedApp = it },
                onClose = { viewModel.closeDrawer() },
                maginIcons = prefs.maginIcons,
            )
        }


        // Message toast (honest, transient, no fake success)
        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 150.dp),
        ) {
            message?.let { msg ->
                ToastCard(text = msg.text) { viewModel.clearMessage() }
            }
        }

        // Long-press sheet
        selectedApp?.let { app ->
            val key = app.key
            AppActionSheet(
                app = app,
                isPinned = prefs.dock.contains(key.serialized),
                isFavorite = prefs.favorites.contains(key.serialized),
                ecosystemEntry = state.ecosystem.firstOrNull { it.app?.key == key }?.match
                    ?: MaginRegistry.Matcher.entryForPackage(MaginRegistry.entries, app.packageName)
                        ?.let { MaginRegistry.Matcher.Match.Registry(it, app) },
                onOpen = { viewModel.launch(app); selectedApp = null },
                onAppInfo = { viewModel.openAppInfo(app); selectedApp = null },
                onTogglePin = { viewModel.toggleDock(key); selectedApp = null },
                onToggleFavorite = { viewModel.toggleFavorite(key); selectedApp = null },
                onLinkEcosystem = if (state.ecosystem.any { it.app?.key == key }) null else ({
                    assignForEntry = state.ecosystem.firstOrNull { !it.installed && !it.isFuture }
                        ?: state.ecosystem.firstOrNull()
                    selectedApp = null
                }),
                onDismiss = { selectedApp = null },
            )
        }

        if (showEcosystemSheet) {
            EcosystemSheet(
                slots = state.ecosystem,
                showMaginIcons = prefs.maginIcons,
                onOpen = { slot -> slot.app?.let { viewModel.launch(it) }; showEcosystemSheet = false },
                onAssign = { slot -> assignForEntry = slot },
                onDismiss = { showEcosystemSheet = false },
            )
        }

        assignForEntry?.let { slot ->
            AssignEcosystemSheet(
                slot = slot,
                apps = state.alphabetical,
                onAssign = { app ->
                    viewModel.assignEcosystem(slot.entry.id, app.key)
                    assignForEntry = null
                },
                onClear = {
                    viewModel.assignEcosystem(slot.entry.id, null)
                    assignForEntry = null
                },
                onDismiss = { assignForEntry = null },
            )
        }

        if (showSettings) {
            SettingsOverlay(
                state = state,
                isDefaultHome = isDefaultHome,
                onRequestHomeRole = onRequestHomeRole,
                onOpenSystemHomeSettings = onOpenSystemHomeSettings,
                onOpenAppInfoForSelf = onOpenAppInfoForSelf,
                viewModel = viewModel,
                onDismiss = { showSettings = false },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Hero
// ---------------------------------------------------------------------------

/**
 * Clock, greeting, and (when present) a truthful row of apps recently opened
 * from Magin OS. Recents come from the local Room history written by this
 * launcher only — never from system usage statistics.
 */
@Composable
private fun HeroClock(state: LauncherState) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(bottom = 4.dp),
    ) {
        Greeting()
        Spacer(Modifier.height(2.dp))
        GenesisClock(
            showSeconds = state.prefs.clockSeconds,
            large = true,
        )
    }
}

@Composable
private fun RecentRail(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
) {
    Column(Modifier.padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel("Recently opened from Home")
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .width(26.dp)
                    .height(1.dp)
                    .background(GenesisPalette.Hairline),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            apps.take(5).forEach { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onLaunch(app) }
                        .pointerInput(app.key.serialized) {
                            androidx.compose.foundation.gestures.detectTapGestures(onLongPress = { onLongPress(app) })
                        }
                        .padding(2.dp),
                ) {
                    AppIcon(app = app, size = 42.dp, corner = 12.dp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = app.label,
                        style = GenesisText.LabelSmall.copy(letterSpacing = 0.2.sp, fontSize = 8.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = GenesisPalette.TextSecondary.copy(alpha = 0.75f),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Layers
// ---------------------------------------------------------------------------

@Composable
private fun GenesisWallpaper(reduced: Boolean) {
    Image(
        painter = painterResource(R.drawable.wallpaper_genesis),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
    // Static legibility veil — no blur cost, no per-frame work.
    Box(
        Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0f to Color(0xB307090E),
                    0.35f to Color(0x6607090E),
                    0.7f to Color(0x9907090E),
                    1f to Color(0xE607090E),
                ),
            ),
    )
}

@Composable
private fun AuroraWash() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(
                        GenesisPalette.AtmosphericViolet.copy(alpha = 0.10f),
                        GenesisPalette.AuroraBlue.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    radius = 900f,
                ),
            ),
    )
}

@Composable
private fun HomeHeader(
    isDefaultHome: Boolean,
    reducedMotion: Boolean,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GenesisCoreMark(
            size = 26.dp,
            halo = false,
            reducedMotion = reducedMotion,
            contentDescription = stringResource(R.string.a11y_core),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "MAGIN OS",
                style = GenesisText.Label.copy(letterSpacing = 3.sp),
                color = GenesisPalette.TextPrimary,
            )
            Text(
                text = stringResource(R.string.tagline),
                style = GenesisText.Tagline,
            )
        }
        if (!isDefaultHome) {
            SetupChip(onClick = onOpenSettings)
            Spacer(Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(GenesisPalette.HairlineSoft)
                .clickable(onClick = onOpenSettings)
                .testTag("home_settings"),
            contentAlignment = Alignment.Center,
        ) {
            // Minimal bespoke glyph — three titanium slats, not a stock Material icon.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(3) {
                    Box(
                        Modifier
                            .width(14.dp)
                            .height(1.5.dp)
                            .background(GenesisPalette.TextSecondary, RoundedCornerShape(1.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupChip(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GenesisPalette.CrystalMint.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(GenesisPalette.CrystalMint, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Setup",
            style = GenesisText.Caption.copy(fontSize = 11.sp),
            color = GenesisPalette.CrystalMint,
        )
    }
}

@Composable
private fun FavoritesArea(
    state: LauncherState,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val favorites = state.favoriteApps
    val columns = state.prefs.columns.coerceIn(3, 5)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(bottom = 6.dp),
    ) {
        if (favorites.isEmpty()) {
            EmptyFavoritesHint(
                onOpenDrawer = onOpenDrawer,
                onLongPressHint = stringResource(R.string.favorites_empty_body),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("home_favorites"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                userScrollEnabled = false,
            ) {
                items(favorites, key = { it.key.serialized }) { app ->
                    HomeAppTile(
                        app = app,
                        onClick = { onLaunch(app) },
                        onLongPress = { onLongPress(app) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesHint(onOpenDrawer: () -> Unit, onLongPressHint: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(RoundedCornerShape(RadiusLarge))
            .clickable(onClick = onOpenDrawer)
            .padding(18.dp),
    ) {
        SectionLabel(stringResource(R.string.favorites_empty_title))
        Spacer(Modifier.height(4.dp))
        Text(text = onLongPressHint, style = GenesisText.Body)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "BROWSE ALL APPS",
            style = GenesisText.Label,
            color = GenesisPalette.AuroraBlue,
        )
    }
}

@Composable
private fun HomeAppTile(
    app: AppInfo,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    AppTileContent(app = app, onClick = onClick, onLongPress = onLongPress, iconSize = 54.dp)
}

@Composable
internal fun AppTileContent(
    app: AppInfo,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    iconSize: androidx.compose.ui.unit.Dp,
    maginIcon: Int? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .pointerInput(app.key.serialized) {
                androidx.compose.foundation.gestures.detectTapGestures(
                    onLongPress = { onLongPress() },
                )
            }
            .padding(vertical = 4.dp),
    ) {
        if (maginIcon != null) {
            MaginIcon(drawableRes = maginIcon, label = app.label, size = iconSize, corner = 15.dp)
        } else {
            AppIcon(app = app, size = iconSize, corner = 15.dp)
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = app.label,
            style = GenesisText.AppLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EcosystemRail(
    slots: List<EcosystemSlot>,
    showMaginIcons: Boolean,
    onOpenEntry: (EcosystemSlot) -> Unit,
    onOpenAll: () -> Unit,
) {
    val installed = slots.filter { it.installed }
    val preview = if (installed.isEmpty()) slots.take(5) else installed.take(6)
    Column(Modifier.padding(top = 4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(R.string.ecosystem_title))
            Spacer(Modifier.weight(1f))
            Text(
                text = "${installed.size}/${slots.size}",
                style = GenesisText.LabelSmall,
                color = GenesisPalette.CrystalMint.copy(alpha = 0.8f),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenAll)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            preview.forEach { slot ->
                EcosystemMini(slot = slot, showMaginIcons = showMaginIcons, onClick = { onOpenEntry(slot) })
            }
        }
    }
}

@Composable
private fun EcosystemMini(slot: EcosystemSlot, showMaginIcons: Boolean, onClick: () -> Unit) {
    val alpha = if (slot.installed) 1f else 0.42f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Box {
            if (showMaginIcons) {
                MaginIcon(
                    drawableRes = slot.entry.iconRes,
                    label = slot.entry.displayName,
                    size = 46.dp,
                    corner = 13.dp,
                    modifier = Modifier.then(
                        if (slot.installed) Modifier else Modifier.alphaCompat(alpha),
                    ),
                )
            } else if (slot.app != null) {
                AppIcon(app = slot.app, size = 46.dp, corner = 13.dp)
            } else {
                MaginIcon(
                    drawableRes = slot.entry.iconRes,
                    label = slot.entry.displayName,
                    size = 46.dp,
                    corner = 13.dp,
                    modifier = Modifier.alphaCompat(alpha),
                )
            }
            if (slot.installed) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(GenesisPalette.Surface)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(GenesisPalette.CrystalMint),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = slot.entry.displayName,
            style = GenesisText.LabelSmall.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (slot.installed) GenesisPalette.TextSecondary else GenesisPalette.TextSecondary.copy(alpha = 0.5f),
        )
    }
}

private fun Modifier.alphaCompat(value: Float): Modifier =
    this.then(androidx.compose.ui.draw.alpha(value))

@Composable
private fun SearchPill(onOpenSearch: () -> Unit) {
    val searchContentDescription = stringResource(R.string.home_search_content_description)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .clip(RoundedCornerShape(50))
            .background(GenesisPalette.Surface.copy(alpha = 0.66f))
            .clickable(onClick = onOpenSearch)
            .testTag("home_search")
            .semantics { contentDescription = searchContentDescription }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(13.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
        ) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    color = GenesisPalette.TextSecondary,
                    radius = size.minDimension * 0.32f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx()),
                )
                drawLine(
                    color = GenesisPalette.TextSecondary,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.68f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.96f, size.height * 0.96f),
                    strokeWidth = 1.4.dp.toPx(),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.home_search_hint),
            style = GenesisText.Body,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "ALL APPS",
            style = GenesisText.LabelSmall,
            color = GenesisPalette.TextSecondary.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun Dock(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    reducedMotion: Boolean,
) {
    val dockDescription = stringResource(R.string.a11y_dock)
    val drawerDescription = stringResource(R.string.drawer_open)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .glassPanel(RoundedCornerShape(30.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("home_dock")
            .semantics { contentDescription = dockDescription },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.take(5).forEach { app ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onLaunch(app) }
                    .pointerInput(app.key.serialized) {
                        androidx.compose.foundation.gestures.detectTapGestures(
                            onLongPress = { onLongPress(app) },
                        )
                    }
                    .padding(2.dp),
            ) {
                AppIcon(app = app, size = 48.dp, corner = 14.dp)
            }
        }
        // Drawer affordance integrated into the dock's right edge.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenDrawer)
                .testTag("dock_drawer")
                .semantics { contentDescription = drawerDescription }
                .padding(8.dp),
        ) {
            androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
                val gap = size.width / 4.2f
                val r = 1.7.dp.toPx()
                for (i in 0 until 3) {
                    for (j in 0 until 3) {
                        drawCircle(
                            color = GenesisPalette.TextSecondary.copy(alpha = 0.85f - (i * 0.18f)),
                            radius = r,
                            center = androidx.compose.ui.geometry.Offset(
                                x = gap + j * gap,
                                y = gap + i * gap,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToastCard(text: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 28.dp)
            .glassPanel(RoundedCornerShape(18.dp), elevated = true)
            .clickable(onClick = onDismiss)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(GenesisPalette.AuroraBlue, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(text = text, style = GenesisText.Body, color = GenesisPalette.TextPrimary)
    }
}

// Small helper so the file reads cleanly: `by viewModel.x.collectAsState()`.
@Composable
private fun <T> kotlinx.coroutines.flow.StateFlow<T>.collectAsStateSafe() =
    androidx.lifecycle.compose.collectAsStateWithLifecycle(this)
