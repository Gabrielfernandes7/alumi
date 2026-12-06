package com.project.alumi.data.epub

import android.webkit.JavascriptInterface

/**
 * Messages from [EpubReaderScript] to the app. Calls arrive on a WebView background thread,
 * so each one is posted to the main thread; values are checked before use.
 */
class EpubReaderBridge(
    private val post: (Runnable) -> Unit,
    private val tapHandler: (xFraction: Float) -> Unit,
    private val highlightHandler: (id: String) -> Unit,
    private val linkHandler: (href: String) -> Unit
) {
    @JavascriptInterface
    fun onTap(xFraction: Double) {
        if (xFraction.isNaN()) return
        val x = xFraction.toFloat().coerceIn(0f, 1f)
        post(Runnable { tapHandler(x) })
    }

    @JavascriptInterface
    fun onHighlightTap(id: String?) {
        val safe = id?.takeIf { it.length in 1..64 } ?: return
        post(Runnable { highlightHandler(safe) })
    }

    @JavascriptInterface
    fun onLink(href: String?) {
        val safe = href?.takeIf { it.length <= 2048 } ?: return
        post(Runnable { linkHandler(safe) })
    }

    companion object {
        const val NAME = EpubReaderScript.BRIDGE
    }
}
