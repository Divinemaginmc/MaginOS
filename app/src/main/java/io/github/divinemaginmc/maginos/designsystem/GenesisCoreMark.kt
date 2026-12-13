package io.github.divinemaginmc.maginos.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.divinemaginmc.maginos.R

/**
 * The Genesis Core.
 *
 * The signature brand object is rendered dimensional artwork (not emoji, not a
 * vector primitive). This composable frames it with a restrained aurora halo and
 * respects reduced-motion users.
 *
 * Performance: the artwork is a pre-rendered bitmap; the halo is two small
 * Canvases. The halo animation is a slow alpha breath, and it is *not* started at
 * all when [halo] is false or the user asked for reduced motion — an idle
 * InfiniteTransition still schedules a frame every vsync, which on a 4 GB device
 * is a permanent, pointless cost on a screen the user stares at.
 */
@Composable
fun GenesisCoreMark(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    halo: Boolean = true,
    reducedMotion: Boolean = false,
    contentDescription: String? = null,
) {
    // Halo animation only when it can actually be seen and the user allows motion.
    val animateHalo = halo && !reducedMotion
    val animatedAlpha = if (animateHalo) {
        val transition = rememberInfiniteTransition(label = "core-halo")
        val a by transition.animateFloat(
            initialValue = 0.42f,
            targetValue = 0.66f,
            animationSpec = infiniteRepeatable(
                animation = tween(5200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "core-halo-alpha",
        )
        a
    } else {
        0f
    }
    val haloAlpha = when {
        !halo -> 0f
        reducedMotion -> 0.55f
        else -> animatedAlpha
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        if (halo) {
            Canvas(Modifier.size(size * 1.9f)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GenesisPalette.AtmosphericViolet.copy(alpha = 0.32f * haloAlpha),
                            GenesisPalette.AuroraBlue.copy(alpha = 0.18f * haloAlpha),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = this.size.minDimension / 2f,
                    ),
                )
            }
            // A very soft aurora rim; blurred once, static, cheap.
            Canvas(Modifier.size(size * 1.25f).alpha(haloAlpha * 0.7f)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        0f to GenesisPalette.CrystalMint.copy(alpha = 0.30f),
                        0.33f to GenesisPalette.AuroraBlue.copy(alpha = 0.36f),
                        0.66f to GenesisPalette.AtmosphericViolet.copy(alpha = 0.26f),
                        1f to GenesisPalette.CrystalMint.copy(alpha = 0.30f),
                    ),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.genesis_core),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size),
        )
    }
}


