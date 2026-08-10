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
    onPrimary = Color.White,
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
    outline = Color(0xFFB6A991)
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
    outline = Color(0xFF9E8A70)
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
    onSurfaceVariant = Color(0xFF705A3E),
    outline = Color(0xFFA68D63)
)
