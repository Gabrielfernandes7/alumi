package com.project.alumi.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

enum class AlumiThemeMode { Light, Dark, Sepia }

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

    MaterialTheme(
        colorScheme = colors,
        typography = AlumiTypography,
        content = content
    )
}
