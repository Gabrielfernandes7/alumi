package com.project.alumi.data.epub

import android.webkit.WebView
import kotlin.math.roundToInt

data class RenderedEpubChapter(
    val baseUrl: String,
    val contentType: String,
    val html: String
)

@Suppress("DEPRECATION")
object EpubRenderer {
    fun render(bookId: String, chapter: EpubChapter, theme: EpubHtmlTheme): RenderedEpubChapter =
        RenderedEpubChapter(
            baseUrl = EpubWebViewClient.baseUrl(bookId, chapter.resourcePath),
            contentType = EpubWebViewClient.webViewMimeType(chapter.mediaType),
            html = EpubHtmlThemeInjector.inject(chapter.html, theme)
        )

    fun scrollFraction(webView: WebView): Float {
        val maxScroll = (webView.contentHeight * webView.scale - webView.height)
            .coerceAtLeast(0f)
        if (maxScroll == 0f) return 0f
        return (webView.scrollY / maxScroll).coerceIn(0f, 1f)
    }

    fun restoreScrollFraction(webView: WebView, fraction: Float) {
        val safeFraction = fraction.coerceIn(0f, 1f)
        webView.postDelayed({
            val maxScroll = (webView.contentHeight * webView.scale - webView.height)
                .coerceAtLeast(0f)
            webView.scrollTo(0, (maxScroll * safeFraction).roundToInt())
        }, 150L)
    }

}
