package com.project.alumi.data.epub

import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient

@Suppress("DEPRECATION")
class EpubWebViewClient(
    private val resourceResolver: EpubResourceResolver,
    private val onPageFinished: (WebView) -> Unit = {}
) : WebViewClient() {
    @Suppress("OVERRIDE_DEPRECATION")
    override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest
    ): WebResourceResponse? = resourceResolver.responseFor(request.url)

    @Deprecated("Required by the WebViewClient callback API")
    override fun shouldInterceptRequest(view: WebView?, url: String): WebResourceResponse? =
        resourceResolver.responseFor(Uri.parse(url))

    @Deprecated("Required by the WebViewClient callback API")
    override fun onPageFinished(view: WebView, url: String) {
        onPageFinished(view)
    }

    companion object {
        /**
         * WebView's XML renderer is intentionally strict. EPUB reading systems
         * should be resilient to otherwise readable XHTML with mismatched tags,
         * so content documents are parsed in the browser's tolerant HTML mode.
         */
        fun webViewMimeType(mimeType: String): String = when (mimeType.lowercase()) {
            "application/xhtml+xml", "application/xml", "text/xml" -> "text/html"
            else -> mimeType
        }

        fun baseUrl(bookId: String, resourcePath: String): String =
            "https://alumi.invalid/epub/$bookId/" + resourcePath
                .split('/')
                .joinToString("/") { Uri.encode(it) }
    }
}
