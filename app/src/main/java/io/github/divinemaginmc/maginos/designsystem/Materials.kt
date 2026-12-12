package io.github.divinemaginmc.maginos.designsystem

import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * GENESIS materials, implemented once so every panel in the product feels like
 * it was machined from the same billet.
 *
 *  - [glassPanel]  smoked optical glass that floats above the wallpaper.
 *  - [Gutter]      the single page gutter used everywhere.
 *  - [SectionLabel] tracked mono micro-label for section headers.
 *  - [GenesisAurora] the one aurora gradient, used rarely and intentionally.
 */

val RadiusLarge = 28.dp

/** Consistent page gutter on Home, drawer, sheets and Settings. */
val Gutter: Dp = 22.dp

/**
 * Soft smoked glass: a top-lit gradient, a hairline bevel, and a tight ambient
 * shadow in Ink (never a grey glow). Elevation is currently two steps — resting
 * and floating — which is all the product needs.
 */
fun Modifier.glassPanel(
    shape: Shape,
    elevated: Boolean = false,
    intensity: Float = 1f,
): Modifier = this
    .shadow(
        elevation = if (elevated) 24.dp else 8.dp,
        shape = shape,
        ambientColor = GenesisPalette.Ink,
        spotColor = GenesisPalette.Ink,
    )
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(
                GenesisPalette.SurfaceRaised.copy(alpha = (if (elevated) 0.92f else 0.78f) * intensity),
                GenesisPalette.Surface.copy(alpha = 0.86f * intensity),
            ),
        ),
    )
    .background(
        Brush.verticalGradient(
            colors = listOf(GenesisPalette.Hairline, Color.Transparent),
            endY = 140f,
        ),
    )

/** The aurora gradient. At most one per surface. */
val GenesisAurora: Brush
    @Composable get() = Brush.linearGradient(
        colors = listOf(
            GenesisPalette.AuroraBlue.copy(alpha = 0.95f),
            GenesisPalette.AtmosphericViolet.copy(alpha = 0.85f),
            GenesisPalette.CrystalMint.copy(alpha = 0.95f),
        ),
    )

/** Micro-label with tracking, used for section headers and status. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = GenesisPalette.TextSecondary,
) {
    Text(
        text = text.uppercase(),
        style = GenesisText.Label,
        color = color,
        modifier = modifier,
    )
}
