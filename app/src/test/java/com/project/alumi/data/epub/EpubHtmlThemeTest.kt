package com.project.alumi.data.epub

import com.project.alumi.core.designsystem.AlumiThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubHtmlThemeTest {
    @Test
    fun readerBaseAvoidsArtificialWordBreaking() {
        val css = lightTheme().css()

        assertTrue(css.contains("overflow-wrap: normal"))
        assertTrue(css.contains("word-break: normal"))
        assertTrue(css.contains("hyphens: manual"))
        assertTrue(css.contains("text-align: start"))
        assertFalse(css.contains("overflow-wrap: anywhere"))
        assertFalse(css.contains("hyphens: auto"))
    }

    @Test
    fun readerBaseDoesNotUseGlobalImportantOverrides() {
        assertFalse(lightTheme().css().contains("!important"))
    }

    @Test
    fun bundledReadingFontIsDeclaredAndUsedWithSerifFallback() {
        val css = lightTheme().copy(fontFile = "lora.ttf", fontItalicFile = "lora_italic.ttf").css()

        assertTrue(css.contains("url('${EpubFonts.ORIGIN}lora.ttf')"))
        assertTrue(css.contains("url('${EpubFonts.ORIGIN}lora_italic.ttf')"))
        assertTrue(css.contains("font-family: 'AlumiReading', serif;"))
    }

    @Test
    fun withoutBundledFontTheSystemSerifIsUsed() {
        val css = lightTheme().css()

        assertFalse(css.contains("@font-face"))
        assertTrue(css.contains("font-family: serif;"))
    }

    private fun lightTheme() = EpubHtmlTheme(
        mode = AlumiThemeMode.Light,
        background = "#FFF8EE",
        foreground = "#2F2F2F",
        secondaryText = "#6F6256",
        link = "#8A5A00",
        heading = "#3F2A16",
        quoteBackground = "#F3E8D6",
        quoteBorder = "#C49A59"
    )
}
