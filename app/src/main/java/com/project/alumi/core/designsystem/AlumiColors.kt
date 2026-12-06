package com.project.alumi.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object AlumiColors {
    val Background = Color(0xFFFFF8EE)
    val Surface = Color(0xFFFFF4DC)
    val Primary = Color(0xFFE5A623)
    val Secondary = Color(0xFFF4D58D)
    val Accent = Color(0xFF5C4328)
    val Text = Color(0xFF2F2F2F)
    val MutedText = Color(0xFF766C60)
    val DarkBackground = Color(0xFF221E1A)
    val DarkSurface = Color(0xFF2A241E)
    val DarkText = Color(0xFFF8EBD8)
    val SepiaBackground = Color(0xFFF2E2C2)
    val SepiaSurface = Color(0xFFE8D1A5)
    val SepiaText = Color(0xFF4B3822)
}

val AlumiLightColorScheme = lightColorScheme(
    primary = AlumiColors.Primary,
    // White on #E5A623 is about 2:1; the dark text reaches about 8:1.
    onPrimary = AlumiColors.Text,
    primaryContainer = AlumiColors.Secondary,
    onPrimaryContainer = AlumiColors.Accent,
    secondary = AlumiColors.Secondary,
    onSecondary = AlumiColors.Accent,
    secondaryContainer = AlumiColors.Surface,
    onSecondaryContainer = AlumiColors.Accent,
    tertiary = AlumiColors.Accent,
    onTertiary = Color.White,
    background = AlumiColors.Background,
    onBackground = AlumiColors.Text,
    surface = AlumiColors.Surface,
    onSurface = AlumiColors.Text,
    surfaceVariant = Color(0xFFEDE0CC),
    onSurfaceVariant = AlumiColors.MutedText,
    surfaceContainerLowest = AlumiColors.Background,
    surfaceContainerLow = Color(0xFFFFF6E6),
    surfaceContainer = AlumiColors.Surface,
    surfaceContainerHigh = Color(0xFFF9EDD2),
    surfaceContainerHighest = Color(0xFFF3E6C9),
    outline = Color(0xFFB6A991),
    outlineVariant = Color(0xFFE3D5BD)
)

val AlumiDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF2BE4D),
    onPrimary = AlumiColors.Accent,
    primaryContainer = Color(0xFF6B4B13),
    onPrimaryContainer = Color(0xFFFFE5AE),
    secondary = Color(0xFFD7B66C),
    onSecondary = AlumiColors.Accent,
    background = AlumiColors.DarkBackground,
    onBackground = AlumiColors.DarkText,
    surface = AlumiColors.DarkSurface,
    onSurface = AlumiColors.DarkText,
    surfaceVariant = Color(0xFF4A3A2C),
    onSurfaceVariant = Color(0xFFD8C6AD),
    surfaceContainerLowest = Color(0xFF1C1915),
    surfaceContainerLow = Color(0xFF26211C),
    surfaceContainer = AlumiColors.DarkSurface,
    surfaceContainerHigh = Color(0xFF332C25),
    surfaceContainerHighest = Color(0xFF3D342C),
    outline = Color(0xFF9E8A70),
    outlineVariant = Color(0xFF4A3F34)
)

val AlumiSepiaColorScheme = lightColorScheme(
    primary = Color(0xFF9B6917),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDAB879),
    onPrimaryContainer = AlumiColors.SepiaText,
    secondary = Color(0xFFC7A66B),
    onSecondary = AlumiColors.SepiaText,
    background = AlumiColors.SepiaBackground,
    onBackground = AlumiColors.SepiaText,
    surface = AlumiColors.SepiaSurface,
    onSurface = AlumiColors.SepiaText,
    surfaceVariant = Color(0xFFD9C49A),
    onSurfaceVariant = Color(0xFF66513A),
    surfaceContainerLowest = AlumiColors.SepiaBackground,
    surfaceContainerLow = Color(0xFFEEDCB8),
    surfaceContainer = AlumiColors.SepiaSurface,
    surfaceContainerHigh = Color(0xFFE3CA9B),
    surfaceContainerHighest = Color(0xFFDDC292),
    outline = Color(0xFFA68D63),
    outlineVariant = Color(0xFFD6BF93)
)

/** Colors for the book page itself. Kept beside the app palette so both change together. */
data class AlumiReadingPalette(
    val background: Color,
    val foreground: Color,
    val secondary: Color,
    val link: Color,
    val heading: Color,
    val quoteBackground: Color,
    val quoteBorder: Color
)

fun AlumiThemeMode.readingPalette(): AlumiReadingPalette = when (this) {
    AlumiThemeMode.Light -> AlumiReadingPalette(
        background = AlumiColors.Background,
        foreground = AlumiColors.Text,
        secondary = Color(0xFF6F6256),
        link = Color(0xFF8A5A00),
        heading = Color(0xFF3F2A16),
        quoteBackground = Color(0xFFF3E8D6),
        quoteBorder = Color(0xFFC49A59)
    )
    AlumiThemeMode.Dark -> AlumiReadingPalette(
        background = AlumiColors.DarkBackground,
        foreground = AlumiColors.DarkText,
        secondary = Color(0xFFD8C6AD),
        link = Color(0xFFF2BE4D),
        heading = Color(0xFFFFE5AE),
        quoteBackground = AlumiColors.DarkSurface,
        quoteBorder = Color(0xFF9E8A70)
    )
    AlumiThemeMode.Sepia -> AlumiReadingPalette(
        background = AlumiColors.SepiaBackground,
        foreground = AlumiColors.SepiaText,
        secondary = Color(0xFF66513A),
        link = Color(0xFF7F5410),
        heading = Color(0xFF3F2D18),
        quoteBackground = AlumiColors.SepiaSurface,
        quoteBorder = Color(0xFFA68D63)
    )
}

/** Marker colors, tuned per theme so text under them keeps its contrast. */
fun AlumiThemeMode.highlightColor(style: com.project.alumi.core.theme.HighlightStyle): Color {
    val dark = this == AlumiThemeMode.Dark
    return when (style) {
        com.project.alumi.core.theme.HighlightStyle.Yellow -> if (dark) Color(0x66C9A227) else Color(0x80F6D56A)
        com.project.alumi.core.theme.HighlightStyle.Green -> if (dark) Color(0x664E8B4A) else Color(0x80B8DDA0)
        com.project.alumi.core.theme.HighlightStyle.Blue -> if (dark) Color(0x664A6FA5) else Color(0x80AFCDEB)
        com.project.alumi.core.theme.HighlightStyle.Pink -> if (dark) Color(0x66A8506E) else Color(0x80F2B5C8)
        com.project.alumi.core.theme.HighlightStyle.Underline -> if (dark) Color(0xFFF2BE4D) else Color(0xFFC0392B)
    }
}
