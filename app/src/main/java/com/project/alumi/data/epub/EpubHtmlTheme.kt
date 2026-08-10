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
    val fontSizeSp: Float = 17f,
    val marginRem: Float = 1.5f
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
            padding: 1.5rem max(${marginRem}rem, calc((100vw - 44rem) / 2)) 2rem;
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
