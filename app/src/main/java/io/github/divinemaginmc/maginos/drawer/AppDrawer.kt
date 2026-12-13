package io.github.divinemaginmc.maginos.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import io.github.divinemaginmc.maginos.search.SearchSections
import io.github.divinemaginmc.maginos.search.sections
import io.github.divinemaginmc.maginos.data.repo.LauncherState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.R
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.designsystem.AppIcon
import io.github.divinemaginmc.maginos.designsystem.GenesisAurora
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.GenesisText
import io.github.divinemaginmc.maginos.designsystem.Gutter
import io.github.divinemaginmc.maginos.designsystem.MaginIcon
import io.github.divinemaginmc.maginos.designsystem.SectionLabel
import io.github.divinemaginmc.maginos.designsystem.glassPanel
import io.github.divinemaginmc.maginos.search.SearchEngine

/**
 * The app drawer.
 *
 * • A single LazyColumn, stable keys by app identity, so scrolling stays fluid
 *   with several hundred apps on a 4 GB device.
 * • Search is local and instant; the field lives here so there is one input
 *   surface and predictable Back handling.
 * • Apps already present in the Magin ecosystem get their bespoke dimensional
 *   icon (when the option is enabled) so the drawer never shows the same product
 *   with two different visual languages.
 */
@Composable
fun AppDrawer(
    state: LauncherState,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
    onClose: () -> Unit,
    maginIcons: Boolean,
) {
    BackHandler(enabled = true) {
        if (query.isNotEmpty()) onQueryChange("") else onClose()
    }

    val listState = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current

    // Escape hatch: drag the header down to dismiss the drawer.
    var dragTotal by remember { mutableStateOf(0f) }

    val maginIconByPackage = remember(state.ecosystem) {
        state.ecosystem.mapNotNull { slot -> slot.app?.let { it.packageName to slot.entry.iconRes } }.toMap()
    }

    val results = remember(query, state.apps) {
        if (query.isBlank()) null else sections(
            apps = state.apps,
            query = query,
            maginPackages = state.ecosystem.mapNotNull { slot ->
                slot.app?.let { it.packageName to slot.entry.id }
            }.toMap(),
        )
    }

    val alphabetical = state.alphabetical
    val maginSlots = remember(state.ecosystem) { state.ecosystem.filter { it.installed } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to GenesisPalette.Background.copy(alpha = 0.985f),
                    1f to GenesisPalette.Surface.copy(alpha = 0.97f),
                ),
            )
            .testTag("app_drawer"),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
        ) {
            // Grabber + close affordance
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { dragTotal = 0f },
                            onVerticalDrag = { _, delta -> dragTotal += delta },
                            onDragEnd = { if (dragTotal > 40f) onClose() },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GenesisPalette.Hairline),
                )
            }

            Spacer(Modifier.height(6.dp))

            // Header: title + search field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Gutter),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel(stringResource(R.string.drawer_all_apps))
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${alphabetical.size}",
                    style = GenesisText.Label,
                    color = GenesisPalette.CrystalMint.copy(alpha = 0.8f),
                )
            }

            Spacer(Modifier.height(10.dp))

            val activeResults = results
            DrawerSearchField(
                query = query,
                onQueryChange = {
                    onQueryChange(it)
                },
                onClear = { onQueryChange("") },
                onSubmit = {
                    val first = activeResults?.let { s -> (s.magin + s.apps).firstOrNull() }
                    if (first != null) {
                        keyboard?.hide()
                        onLaunch(first)
                    }
                },
            )

            Spacer(Modifier.height(10.dp))

            if (activeResults != null) {
                SearchResults(
                    sections = activeResults,
                    maginIconByPackage = maginIconByPackage,
                    maginIcons = maginIcons,
                    onLaunch = onLaunch,
                    onLongPress = onLongPress,
                    modifier = Modifier.weight(1f),
                )
            } else {
                val listStateForScroll = listState
                LazyColumn(
                    state = listStateForScroll,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drawer_list"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = Gutter, end = Gutter, top = 4.dp, bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (maginSlots.isNotEmpty()) {
                        item(key = "magin_header") {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SectionLabel(stringResource(R.string.search_section_magin))
                                Spacer(Modifier.weight(1f))
                                Box(
                                    Modifier
                                        .width(28.dp)
                                        .height(2.dp)
                                        .background(GenesisAurora, RoundedCornerShape(50)),
                                )
                            }
                        }
                        items(maginSlots, key = { "magin_${it.entry.id}" }) { slot ->
                            val app = slot.app ?: return@items
                            AppRow(
                                app = app,
                                maginIcon = if (maginIcons) slot.entry.iconRes else null,
                                onClick = { onLaunch(app) },
                                onLongPress = { onLongPress(app) },
                                trailing = slot.entry.displayName,
                            )
                        }
                        item(key = "magin_spacer") { Spacer(Modifier.height(18.dp)) }
                    }

                    item(key = "all_header") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel("A–Z")
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "LOCAL",
                                style = GenesisText.LabelSmall,
                                color = GenesisPalette.TextSecondary.copy(alpha = 0.5f),
                            )
                        }
                    }

                    itemsIndexed(
                        items = alphabetical,
                        key = { _, app -> app.key.serialized },
                    ) { index, app ->
                        val initial = app.label.firstOrNull()?.uppercaseChar()
                        val showLetter = index == 0 ||
                            alphabetical.getOrNull(index - 1)?.label?.firstOrNull()?.uppercaseChar() != initial
                        Column {
                            if (showLetter && initial != null && initial.isLetter()) {
                                Text(
                                    text = initial.toString(),
                                    style = GenesisText.Label,
                                    color = GenesisPalette.AuroraBlue.copy(alpha = 0.75f),
                                    modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
                                )
                            }
                            AppRow(
                                app = app,
                                maginIcon = if (maginIcons) maginIconByPackage[app.packageName] else null,
                                onClick = { onLaunch(app) },
                                onLongPress = { onLongPress(app) },
                            )
                        }
                    }
                    if (alphabetical.isEmpty() && !state.syncing) {
                        item(key = "empty") { EmptyDrawer() }
                    }
                }
            }

            // The final 12dp absorbs the gesture area without covering rows.
            Spacer(Modifier.height(0.dp))
            Box(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun DrawerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .clip(RoundedCornerShape(18.dp))
            .background(GenesisPalette.SurfaceRaised.copy(alpha = 0.9f))
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag("drawer_search"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchGlyph()
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus)
                .semantics { contentDescription = "Search applications" },
            singleLine = true,
            textStyle = GenesisText.Input,
            cursorBrush = SolidColor(GenesisPalette.CrystalMint),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = GenesisText.Input,
                            color = GenesisPalette.TextSecondary.copy(alpha = 0.55f),
                        )
                    }
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            Text(
                text = "CLEAR",
                style = GenesisText.LabelSmall,
                color = GenesisPalette.TextSecondary,
                modifier = Modifier
                    .clickable(onClick = onClear)
                    .padding(start = 10.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun SearchGlyph(tint: Color = GenesisPalette.TextSecondary) {
    androidx.compose.foundation.Canvas(Modifier.size(15.dp)) {
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.32f,
            center = Offset(size.width * 0.42f, size.height * 0.42f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()),
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.66f, size.height * 0.66f),
            end = Offset(size.width * 0.94f, size.height * 0.94f),
            strokeWidth = 1.5.dp.toPx(),
        )
    }
}

@Composable
private fun SearchResults(
    sections: io.github.divinemaginmc.maginos.search.SearchSections,
    maginIconByPackage: Map<String, Int>,
    maginIcons: Boolean,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val all = sections.magin + sections.apps
    if (all.isEmpty()) {
        Box(modifier.fillMaxSize().padding(Gutter)) {
            Column {
                Text(
                    text = stringResource(R.string.search_no_results_short),
                    style = GenesisText.Body,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.search_local_note),
                    style = GenesisText.Caption,
                )
            }
        }
        return
    }
    LazyColumn(
        modifier = modifier.testTag("search_results"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = Gutter, end = Gutter, top = 4.dp, bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (sections.magin.isNotEmpty()) {
            item(key = "sec_magin") {
                SectionLabel(
                    stringResource(R.string.search_section_magin),
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                )
            }
            items(sections.magin, key = { "m_" + it.key.serialized }) { app ->
                AppRow(
                    app = app,
                    maginIcon = if (maginIcons) maginIconByPackage[app.packageName] else null,
                    onClick = { onLaunch(app) },
                    onLongPress = { onLongPress(app) },
                )
            }
            item(key = "sec_spacer") { Spacer(Modifier.height(14.dp)) }
        }
        if (sections.apps.isNotEmpty()) {
            item(key = "sec_apps") {
                SectionLabel(
                    stringResource(R.string.search_section_apps),
                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                )
            }
            items(sections.apps, key = { it.key.serialized }) { app ->
                AppRow(
                    app = app,
                    maginIcon = if (maginIcons) maginIconByPackage[app.packageName] else null,
                    onClick = { onLaunch(app) },
                    onLongPress = { onLongPress(app) },
                )
            }
        }
    }
}

@Composable
private fun AppRow(
    app: AppInfo,
    maginIcon: Int?,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    trailing: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .pointerInput(app.key.serialized) {
                detectTapGestures(onLongPress = { onLongPress() })
            }
            .padding(vertical = 7.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (maginIcon != null) {
            MaginIcon(drawableRes = maginIcon, label = app.label, size = 44.dp, corner = 12.dp)
        } else {
            AppIcon(app = app, size = 44.dp, corner = 12.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = GenesisText.BodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (app.isWorkProfile || trailing != null) {
                Text(
                    text = trailing ?: "Work profile",
                    style = GenesisText.LabelSmall.copy(letterSpacing = 0.6.sp),
                    color = GenesisPalette.TextSecondary.copy(alpha = 0.6f),
                    maxLines = 1,
                )
            }
        }
        if (app.isWorkProfile) {
            Text(
                text = "WORK",
                style = GenesisText.LabelSmall,
                color = GenesisPalette.AtmosphericViolet.copy(alpha = 0.9f),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GenesisPalette.AtmosphericViolet.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun EmptyDrawer() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, bottom = 24.dp)
            .glassPanel(RoundedCornerShape(24.dp))
            .padding(20.dp),
    ) {
        SectionLabel(stringResource(R.string.drawer_empty_title))
        Spacer(Modifier.height(6.dp))
        Text(text = stringResource(R.string.drawer_empty_body), style = GenesisText.Body)
    }
}
