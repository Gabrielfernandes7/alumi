package com.project.alumi.data.epub

import com.project.alumi.core.designsystem.AlumiThemeMode

data class EpubHtmlTheme(
    val mode: AlumiThemeMode,
    val background: String,
    val foreground: String,
    val secondaryText: String,
    val link: String,
    val heading: String,
    val quoteBackground: String,
    val quoteBorder: String,
    val fontSizeSp: Float = 18f,
    val marginRem: Float = 1.25f
) {
    fun css(): String = """
        :root {
            color-scheme: ${if (mode == AlumiThemeMode.Dark) "dark" else "light"};
            --alumi-background: $background;
            --alumi-foreground: $foreground;
            --alumi-secondary: $secondaryText;
            --alumi-link: $link;
            --alumi-heading: $heading;
            --alumi-quote-background: $quoteBackground;
            --alumi-quote-border: $quoteBorder;
        }

        html, body {
            background: var(--alumi-background) !important;
            color: var(--alumi-foreground) !important;
            -webkit-text-size-adjust: 100%;
            margin: 0 !important;
            padding: 0 !important;
        }

        body {
            box-sizing: border-box;
            width: auto;
            min-height: 100%;
            padding: 1rem max(${marginRem}rem, calc((100vw - 48rem) / 2)) 1.5rem !important;
            font-size: ${fontSizeSp / 16f}rem !important;
            line-height: 1.6 !important;
            overflow-wrap: anywhere;
            hyphens: auto;
        }

        body, p, div, section, article, main, header, footer, nav,
        ul, ol, dl, li, dt, dd, figure, figcaption, address,
        h1, h2, h3, h4, h5, h6, table, thead, tbody, tfoot, tr, td, th,
        blockquote, pre, code {
            color: var(--alumi-foreground) !important;
            background-color: transparent !important;
        }

        h1, h2, h3, h4, h5, h6 {
            color: var(--alumi-heading) !important;
            line-height: 1.25 !important;
            margin: 1.35em 0 0.55em !important;
        }

        p { margin: 0 0 0.9em !important; }
        a, a:link, a:visited {
            color: var(--alumi-link) !important;
            text-decoration-color: var(--alumi-link) !important;
        }
        strong, b { color: inherit !important; font-weight: 700 !important; }
        em, i { font-style: italic !important; }
        ul, ol { padding-inline-start: 1.45em !important; }
        li { margin: 0.3em 0 !important; }
        blockquote {
            margin: 1.2em 0 !important;
            padding: 0.7em 1em !important;
            border-inline-start: 0.25rem solid var(--alumi-quote-border) !important;
            background: var(--alumi-quote-background) !important;
            color: var(--alumi-secondary) !important;
        }
        pre, code {
            white-space: pre-wrap !important;
            overflow-wrap: anywhere !important;
            font-family: monospace;
        }
        table {
            display: block !important;
            max-width: 100% !important;
            overflow-x: auto !important;
            border-collapse: collapse !important;
            margin: 1em 0 !important;
        }
        th, td {
            min-width: 4rem;
            padding: 0.45em 0.65em !important;
            border: 1px solid var(--alumi-quote-border) !important;
            vertical-align: top;
        }
        th { color: var(--alumi-heading) !important; }
        img, svg, video, canvas {
            display: block;
            max-width: 100% !important;
            height: auto !important;
        }
        figure { margin: 1.25em 0 !important; }
        figcaption { color: var(--alumi-secondary) !important; text-align: center; }
        hr { border: 0; border-top: 1px solid var(--alumi-quote-border); }
    """.trimIndent()
}

object EpubHtmlThemeInjector {
    fun inject(html: String, theme: EpubHtmlTheme): String {
        val style = "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"><style>${theme.css()}</style>"
        val headPattern = Regex("(?i)</head>")
        return if (headPattern.containsMatchIn(html)) {
            html.replaceFirst(headPattern, "$style</head>")
        } else {
            "<head>$style</head>$html"
        }
    }
}
