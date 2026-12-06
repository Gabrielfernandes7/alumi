package com.project.alumi.core.theme

import com.project.alumi.core.designsystem.AlumiThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingPreferenceTypesTest {
    @Test
    fun systemThemeFollowsTheDevice() {
        assertEquals(AlumiThemeMode.Dark, ThemePreference.System.resolve(systemInDarkTheme = true))
        assertEquals(AlumiThemeMode.Light, ThemePreference.System.resolve(systemInDarkTheme = false))
        assertEquals(AlumiThemeMode.Sepia, ThemePreference.Sepia.resolve(systemInDarkTheme = true))
    }

    @Test
    fun unknownOrLegacyStoredValuesFallBackToDefaults() {
        assertEquals(ThemePreference.Dark, ThemePreference.fromStorage("DARK"))
        assertEquals(ThemePreference.System, ThemePreference.fromStorage(null))
        assertEquals(ThemePreference.System, ThemePreference.fromStorage("neon"))
        // Earlier builds stored "serif"; it maps to the default reading font.
        assertEquals(ReadingFont.Literata, ReadingFont.fromStorage("serif"))
        assertEquals(ReadingFont.Lora, ReadingFont.fromStorage("lora"))
    }

    @Test
    fun storedMarginsSnapToTheNearestChoice() {
        assertEquals(ReadingMargin.Normal, ReadingMargin.fromMultiplier(1f))
        assertEquals(ReadingMargin.Wide, ReadingMargin.fromMultiplier(1.4f))
        assertEquals(ReadingMargin.Narrow, ReadingMargin.fromMultiplier(0.5f))
    }
}

class ReadingModeAndMarkerTest {
    @Test
    fun legacyContinuousModeMeansScroll() {
        assertEquals(ReadingMode.Scroll, ReadingMode.fromStorage("continuous"))
        assertEquals(ReadingMode.Pages, ReadingMode.fromStorage(null))
        assertEquals(HighlightStyle.Underline, HighlightStyle.fromStorage("underline"))
        assertEquals(HighlightStyle.Yellow, HighlightStyle.fromStorage("purple"))
    }
}
