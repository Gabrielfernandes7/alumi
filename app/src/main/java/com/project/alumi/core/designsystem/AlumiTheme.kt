package com.project.alumi.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

enum class AlumiThemeMode { Light, Dark, Sepia }

val LocalAlumiThemeMode = staticCompositionLocalOf { AlumiThemeMode.Light }

val LocalAlumiFonts = staticCompositionLocalOf<AlumiFontFamilies> {
    error("AlumiTheme is missing: wrap the content in AlumiTheme.")
}

object AlumiThemeTokens {
    val mode: AlumiThemeMode
        @Composable get() = LocalAlumiThemeMode.current

    val fonts: AlumiFontFamilies
        @Composable get() = LocalAlumiFonts.current

    val readingPalette: AlumiReadingPalette
        @Composable get() = LocalAlumiThemeMode.current.readingPalette()
}

@Composable
fun AlumiTheme(
    mode: AlumiThemeMode = if (isSystemInDarkTheme()) AlumiThemeMode.Dark else AlumiThemeMode.Light,
    content: @Composable () -> Unit
) {
    val colors = when (mode) {
        AlumiThemeMode.Light -> AlumiLightColorScheme
        AlumiThemeMode.Dark -> AlumiDarkColorScheme
        AlumiThemeMode.Sepia -> AlumiSepiaColorScheme
    }
    val assets = LocalContext.current.assets
    val fonts = remember(assets) { alumiFontFamilies(assets) }
    val typography = remember(fonts) { alumiTypography(fonts) }

    CompositionLocalProvider(
        LocalAlumiThemeMode provides mode,
        LocalAlumiFonts provides fonts
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            content = content
        )
    }
}
