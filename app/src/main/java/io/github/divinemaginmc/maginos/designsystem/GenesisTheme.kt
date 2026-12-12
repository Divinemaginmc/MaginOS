package io.github.divinemaginmc.maginos.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.divinemaginmc.maginos.R

/**
 * GENESIS palette.
 *
 * Every color used by the product must come from this object so the visual
 * direction stays coherent. See docs/DESIGN_SYSTEM.md.
 */
object GenesisPalette {
    /** Deep space that sits under every surface. */
    val Background = Color(0xFF07090E)

    /** Smoked optic glass. */
    val Surface = Color(0xFF11151D)

    /** Raised smoked glass for floating elements. */
    val SurfaceRaised = Color(0xFF1B222D)

    val TextPrimary = Color(0xFFF4F7FC)
    val TextSecondary = Color(0xFFB8C7DB)

    /** Restrained aurora spectrum. */
    val AuroraBlue = Color(0xFF7DAAFF)
    val CrystalMint = Color(0xFF72E5D0)
    val AtmosphericViolet = Color(0xFFA18BFF)

    /** Pearl white used sparingly for the brightest typographic moments. */
    val Pearl = Color(0xFFF7F5F0)

    /** Ink used for content on light artwork. */
    val Ink = Color(0xFF05070B)

    val Hairline = Color(0x1FFFFFFF)
    val HairlineSoft = Color(0x0DFFFFFF)
    val Scrim = Color(0xCC05070B)
}

/**
 * Manrope carries the humanist geometry of the brand; JetBrains Mono is used
 * only for micro-labels (section indexes, codename, status).
 */
val GenesisSans: FontFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
)

val GenesisMono: FontFamily = FontFamily(
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
)

/**
 * Typographic scale. Kept explicit (rather than only relying on Material
 * defaults) because the launcher is type-led.
 */
object GenesisText {
    val Clock = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Normal,
        fontSize = 68.sp,
        lineHeight = 72.sp,
        letterSpacing = (-2.5).sp,
        color = GenesisPalette.TextPrimary,
    )

    val ClockCompact = Clock.copy(fontSize = 46.sp, lineHeight = 50.sp, letterSpacing = (-1.5).sp)

    val AmtPm = TextStyle(
        fontFamily = GenesisMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        color = GenesisPalette.TextSecondary,
    )

    val Date = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
        color = GenesisPalette.TextSecondary,
    )

    val Title = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
        color = GenesisPalette.TextPrimary,
    )

    val Heading = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        color = GenesisPalette.TextPrimary,
    )

    val Body = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = GenesisPalette.TextSecondary,
    )

    val BodyStrong = Body.copy(fontWeight = FontWeight.Medium, color = GenesisPalette.TextPrimary)

    val Caption = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = GenesisPalette.TextSecondary,
    )

    val AppLabel = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.1.sp,
        color = GenesisPalette.TextPrimary,
    )

    val Label = TextStyle(
        fontFamily = GenesisMono,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.6.sp,
        color = GenesisPalette.TextSecondary,
    )

    val LabelSmall = Label.copy(fontSize = 9.sp, letterSpacing = 1.2.sp)

    val Input = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        color = GenesisPalette.TextPrimary,
    )

    val Tagline = TextStyle(
        fontFamily = GenesisSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        color = GenesisPalette.TextSecondary,
    )
}

private val GenesisColorScheme = darkColorScheme(
    primary = GenesisPalette.AuroraBlue,
    onPrimary = GenesisPalette.Ink,
    secondary = GenesisPalette.CrystalMint,
    onSecondary = GenesisPalette.Ink,
    tertiary = GenesisPalette.AtmosphericViolet,
    onTertiary = GenesisPalette.Ink,
    background = GenesisPalette.Background,
    onBackground = GenesisPalette.TextPrimary,
    surface = GenesisPalette.Surface,
    onSurface = GenesisPalette.TextPrimary,
    surfaceVariant = GenesisPalette.SurfaceRaised,
    onSurfaceVariant = GenesisPalette.TextSecondary,
    outline = GenesisPalette.Hairline,
    error = Color(0xFFFF9A9A),
)

private val GenesisTypography = Typography(
    bodyLarge = GenesisText.Body.copy(color = GenesisPalette.TextPrimary),
    bodyMedium = GenesisText.Body,
    bodySmall = GenesisText.Caption,
    labelSmall = GenesisText.Label,
    titleLarge = GenesisText.Title,
    headlineMedium = GenesisText.Heading,
)

/**
 * The single theme entry point for Magin OS. Dark by design: GENESIS is a
 * smoked-glass, night-lit material language.
 */
@Composable
fun MaginTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GenesisColorScheme,
        typography = GenesisTypography,
        content = content,
    )
}
