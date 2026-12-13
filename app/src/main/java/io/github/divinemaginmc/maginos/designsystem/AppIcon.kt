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
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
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
 *  • Decoding is cached by (app key, pixel size) in a small, bounded LRU keyed by
 *    bitmap byte size. Without it every recomposition re-decoded the drawable on a
 *    background worker, so scrolling the drawer re-decoded icons it had just made.
 *  • The cache is deliberately tiny: it is a scrolling aid, not a store. It is
 *    bounded by bytes (not entry count) so memory stays predictable on 4 GB
 *    devices, and it is cleared under memory pressure.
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
    // Decode off the main thread, memoized per (app, pixel size). The cache turns a
    // scroll from "decode every icon it passes" into "decode each icon once".
    val bitmapState = androidx.compose.runtime.produceState<ImageBitmap?>(
        initialValue = IconCache.peek(app.key.serialized, px),
        app.key.serialized,
        px,
        app.icon,
    ) {
        val cached = IconCache.peek(app.key.serialized, px)
        if (cached != null) {
            value = cached
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                app.icon?.toBitmap(width = px, height = px)?.let { bmp ->
                    IconCache.put(app.key.serialized, px, bmp)
                    bmp.asImageBitmap()
                }
            }.getOrNull()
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

/**
 * Bounded icon-decode cache.
 *
 * Sized in bytes, not entries, because icon bitmap size varies wildly (adaptive
 * icons, work-profile badges, apps that ship oversized artwork). The cap is a
 * fraction of the app's available heap so it can never be the reason a low-RAM
 * device feels pressure.
 */
internal object IconCache {

    /** Hard ceiling: ~1/16 of available heap, clamped to 4–12 MB. */
    private val maxBytes: Int = run {
        val heap = Runtime.getRuntime().maxMemory()
        (heap / 16).coerceIn(4L * 1024 * 1024, 12L * 1024 * 1024).toInt()
    }

    private val lru = object : LruCache<String, Bitmap>(maxBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
        override fun entryRemoved(evicted: Boolean, key: String, oldValue: Bitmap, newValue: Bitmap?) {
            // Notionally recyclable, but never recycle: a Compose frame may still be
            // drawing this bitmap. Letting GC reclaim it is the safe choice.
        }
    }

    private fun key(appKey: String, px: Int) = "$appKey@$px"

    fun peek(appKey: String, px: Int): ImageBitmap? =
        lru.get(key(appKey, px))?.let { runCatching { it.asImageBitmap() }.getOrNull() }

    fun put(appKey: String, px: Int, bitmap: Bitmap) {
        lru.put(key(appKey, px), bitmap)
    }

    /** Called when the platform reports memory pressure. */
    fun trim() = lru.evictAll()
}
