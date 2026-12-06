package com.project.alumi.data.epub

import com.project.alumi.core.designsystem.AlumiThemeMode
import java.util.UUID

data class EpubHtmlTheme(
    val mode: AlumiThemeMode,
    val background: String,
    val foreground: String,
    val secondaryText: String,
    val link: String,
    val heading: String,
    val quoteBackground: String,
    val quoteBorder: String,
    val fontSizeSp: Float = 17f,
    val marginRem: Float = 1.5f,
    /** Bundled reading font file name under [EpubFonts.ORIGIN], or null for the system serif. */
    val fontFile: String? = null,
    val fontItalicFile: String? = null,
    /** Pages laid out as screen-wide CSS columns: no line is ever cut between two pages. */
    val paged: Boolean = false,
    /** Marker CSS colors by HighlightStyle storage key. */
    val highlightColors: Map<String, String> = emptyMap()
) {
    /**
     * Widest text column: about 66 characters per line (an average character is roughly half
     * the font size), the middle of the 45-75 range readability research recommends.
     */
    fun maxLinePx(): Int = (fontSizeSp * 33f).toInt()

    private fun fontFace(): String {
        val upright = fontFile ?: return ""
        val italic = fontItalicFile?.let {
            """
            @font-face {
                font-family: 'AlumiReading';
                src: url('${EpubFonts.ORIGIN}$it');
                font-weight: 100 900;
                font-style: italic;
            }
            """
        }.orEmpty()
        return """
            @font-face {
                font-family: 'AlumiReading';
                src: url('${EpubFonts.ORIGIN}$upright');
                font-weight: 100 900;
                font-style: normal;
            }
            $italic
        """
    }

    private fun highlightCss(): String = highlightColors.entries.joinToString("\n") { (key, color) ->
        if (key == "underline") {
            """
            mark.alumi-hl.alumi-underline {
                background: transparent;
                text-decoration: underline;
                text-decoration-color: $color;
                text-decoration-thickness: 2px;
                text-underline-offset: 3px;
            }
            """
        } else {
            "mark.alumi-hl.alumi-$key { background: $color; }"
        }
    }

    /**
     * Paged layout: the body is one screen tall and flows into columns exactly one screen wide
     * (column + gap = 100vw), so each scroll step of the view width shows one whole page.
     */
    private fun pagedCss(): String = if (!paged) "" else """
        html { height: 100%; min-height: 0; overflow: visible; }
        body {
            height: 100%;
            min-height: 0;
            overflow: visible;
            padding: 1.5rem var(--alumi-margin) 1.75rem;
            column-width: calc(100vw - 2 * var(--alumi-margin));
            column-gap: calc(2 * var(--alumi-margin));
            column-fill: auto;
        }
        img, svg, video, canvas {
            max-height: calc(100vh - 3.5rem);
            object-fit: contain;
        }
        img, svg, figure, table, pre, blockquote { break-inside: avoid; }
        h1, h2, h3, h4, h5, h6 { break-after: avoid; }
        p { orphans: 2; widows: 2; }
    """

    fun css(): String = fontFace() + """
        :root {
            color-scheme: ${if (mode == AlumiThemeMode.Dark) "dark" else "light"};
            --alumi-background: $background;
            --alumi-foreground: $foreground;
            --alumi-secondary: $secondaryText;
            --alumi-link: $link;
            --alumi-heading: $heading;
            --alumi-quote-background: $quoteBackground;
            --alumi-quote-border: $quoteBorder;
            --alumi-margin: max(${marginRem}rem, calc((100vw - ${maxLinePx()}px) / 2));
        }

        html {
            background: var(--alumi-background);
            color: var(--alumi-foreground);
            min-height: 100%;
        }

        body {
            background: var(--alumi-background);
            color: var(--alumi-foreground);
            -webkit-text-size-adjust: 100%;
            box-sizing: border-box;
            width: auto;
            min-height: 100%;
            margin: 0;
            padding: 1.5rem var(--alumi-margin) 2rem;
            font-family: ${if (fontFile != null) "'AlumiReading', " else ""}serif;
            font-size: ${fontSizeSp / 16f}rem;
            line-height: 1.6;
            text-align: start;
            overflow-x: hidden;
            overflow-wrap: normal;
            word-break: normal;
            hyphens: manual;
        }

        *, *::before, *::after {
            box-sizing: border-box;
        }

        h1, h2, h3, h4, h5, h6 {
            color: var(--alumi-heading);
            line-height: 1.25;
            margin: 1.35em 0 0.55em;
        }

        p { margin: 0 0 0.9em; }
        a, a:link, a:visited {
            color: var(--alumi-link);
            text-decoration-color: var(--alumi-link);
        }
        ul, ol { padding-inline-start: 1.45em; }
        li { margin: 0.3em 0; }
        blockquote {
            margin: 1.2em 0;
            padding: 0.7em 1em;
            border-inline-start: 0.25rem solid var(--alumi-quote-border);
            background: var(--alumi-quote-background);
            color: var(--alumi-secondary);
        }
        pre, code {
            white-space: pre-wrap;
            overflow-wrap: break-word;
            font-family: monospace;
        }
        table {
            max-width: 100%;
            border-collapse: collapse;
            margin: 1em 0;
        }
        th, td {
            min-width: 4rem;
            padding: 0.45em 0.65em;
            border: 1px solid var(--alumi-quote-border);
            vertical-align: top;
        }
        th { color: var(--alumi-heading); }
        img, svg, video, canvas {
            max-width: 100%;
        }
        img { height: auto; }
        figure { margin: 1.25em 0; }
        figcaption { color: var(--alumi-secondary); text-align: center; }
        hr { border: 0; border-top: 1px solid var(--alumi-quote-border); }
        mark.alumi-hl { color: inherit; border-radius: 2px; }
        ::selection { background: ${highlightColors["yellow"] ?: "rgba(229, 166, 35, 0.35)"}; }
    """.trimIndent() + pagedCss() + highlightCss()
}

object EpubFonts {
    /** Served by [EpubResourceResolver] from the app's assets/fonts folder. */
    const val ORIGIN = "https://alumi.invalid/fonts/"
}

object EpubHtmlThemeInjector {
    /**
     * Adds the theme and Alumi's reader script. A Content-Security-Policy placed first in <head>
     * admits only the script carrying this render's nonce: the book's own scripts, inline event
     * handlers, frames and network requests stay blocked.
     */
    fun inject(html: String, theme: EpubHtmlTheme, nonce: String = UUID.randomUUID().toString()): String {
        val origin = "https://alumi.invalid"
        val mode = if (theme.paged) "paged" else "scroll"
        val policy = "default-src $origin data:; script-src 'nonce-$nonce'; " +
            "style-src $origin 'unsafe-inline'; img-src $origin data:; font-src $origin data:; " +
            "media-src $origin; frame-src 'none'; object-src 'none'; connect-src 'none'; form-action 'none'"
        val head = "<meta http-equiv=\"Content-Security-Policy\" content=\"$policy\">" +
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1, minimum-scale=1, maximum-scale=1, user-scalable=no\">"
        val tail = "<meta name=\"alumi-mode\" content=\"$mode\">" +
            "<style>${theme.css()}</style><script nonce=\"$nonce\">${EpubReaderScript.source}</script>"

        val headOpen = Regex("(?i)<head(\\s[^>]*)?>")
        val headClose = Regex("(?i)</head>")
        val opening = headOpen.find(html)
        var result = if (opening != null) {
            html.substring(0, opening.range.last + 1) + head + html.substring(opening.range.last + 1)
        } else {
            "<head>$head</head>$html"
        }
        result = if (headClose.containsMatchIn(result)) {
            result.replaceFirst(headClose, Regex.escapeReplacement(tail) + "</head>")
        } else {
            tail + result
        }
        return result
    }
}
