package com.project.alumi.data.epub

import com.project.alumi.core.designsystem.AlumiThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubHtmlThemeInjectorTest {
    private val theme = EpubHtmlTheme(
        mode = AlumiThemeMode.Light,
        background = "#FFF8EE",
        foreground = "#2F2F2F",
        secondaryText = "#6F6256",
        link = "#8A5A00",
        heading = "#3F2A16",
        quoteBackground = "#F3E8D6",
        quoteBorder = "#C49A59"
    )

    @Test
    fun policyComesBeforeTheBooksOwnScriptsAndAdmitsOnlyTheNonce() {
        val html = "<html><head><script>steal()</script></head><body><p>Hi</p></body></html>"
        val out = EpubHtmlThemeInjector.inject(html, theme, nonce = "abc123")

        val policyAt = out.indexOf("Content-Security-Policy")
        assertTrue(policyAt in 0 until out.indexOf("steal()"))
        assertTrue(out.contains("script-src 'nonce-abc123'"))
        assertTrue(out.contains("<script nonce=\"abc123\">"))
        assertTrue(out.contains("frame-src 'none'"))
        assertFalse(out.contains("unsafe-inline'; script") || out.contains("script-src 'unsafe-inline'"))
    }

    @Test
    fun headIsCreatedWhenTheChapterHasNone() {
        val out = EpubHtmlThemeInjector.inject("<p>Hi</p>", theme, nonce = "n")
        assertTrue(out.startsWith("<head><meta http-equiv=\"Content-Security-Policy\""))
        assertTrue(out.contains("<p>Hi</p>"))
    }

    @Test
    fun headerElementIsNotMistakenForHead() {
        val out = EpubHtmlThemeInjector.inject("<body><header>T</header></body>", theme, nonce = "n")
        assertTrue(out.contains("<header>T</header>"))
        assertTrue(out.startsWith("<head>"))
    }

    @Test
    fun pagedModeLaysOutScreenWideColumns() {
        val css = theme.copy(paged = true).css()
        assertTrue(css.contains("column-width: calc(100vw - 2 * var(--alumi-margin))"))
        assertTrue(css.contains("column-gap: calc(2 * var(--alumi-margin))"))
        assertFalse(theme.css().contains("column-width"))
    }

    @Test
    fun markerStylesAreWritten() {
        val css = theme.copy(highlightColors = mapOf("green" to "rgba(1, 2, 3, 0.50)", "underline" to "#C0392B")).css()
        assertTrue(css.contains("mark.alumi-hl.alumi-green { background: rgba(1, 2, 3, 0.50); }"))
        assertTrue(css.contains("text-decoration-color: #C0392B"))
    }
}
