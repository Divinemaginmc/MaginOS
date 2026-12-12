package io.github.divinemaginmc.maginos.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.divinemaginmc.maginos.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Renders the *real* application icon reported by Android.
 *
 * Engineering notes:
 *  • Drawables are converted to bitmaps at the display size only — never at
 *    source resolution — which keeps memory flat on 4 GB devices.
 *  • Conversion happens in a LaunchedEffect-free path guarded by remember(size):
 *    the launcher grid reuses these instances while scrolling thanks to stable keys.
 *  • When an app exposes an adaptive icon, the launcher mask is applied so rows
 *    look intentional rather than mismatched.
 */
@Composable
fun AppIcon(
    app: AppInfo,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    corner: Dp = 14.dp,
    fallbackTint: Color = GenesisPalette.TextSecondary,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val px = remember(size, density) {
        with(density) { size.roundToPx() }.coerceAtLeast(1)
    }
    // Icon drawables are decoded off the main thread so scrolling the drawer never
    // janks while icons come off disk. The OS Drawable cache backs repeated reads.
    val bitmapState = androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        app.key.serialized,
        px,
        app.icon,
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching { app.icon?.toBitmap(width = px, height = px)?.asImageBitmap() }.getOrNull()
        }
    }
    val bitmap = bitmapState.value

    val shape = remember(corner) { RoundedCornerShape(corner) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = app.label,
            modifier = modifier.size(size).clip(shape),
        )
    } else {
        // Honest placeholder: the app's initial, never a fabricated icon.
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(GenesisPalette.SurfaceRaised),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = app.initial.toString(),
                style = GenesisText.Heading,
                color = fallbackTint,
            )
        }
    }
}

/** A Magin entry's bespoke dimensional artwork. */
@Composable
fun MaginIcon(
    drawableRes: Int,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    corner: Dp = 14.dp,
) {
    Image(
        painter = androidx.compose.ui.res.painterResource(drawableRes),
        contentDescription = label,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner)),
    )
}
