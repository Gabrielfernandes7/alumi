package com.project.alumi.data.epub

import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.util.zip.ZipFile

@Suppress("DEPRECATION")
class EpubWebViewClient(
    private val bookPath: String,
    private val bookId: String,
    private val resourceMimeTypes: Map<String, String>
) : WebViewClient() {
    private val originPrefix = "https://alumi.invalid/epub/$bookId/"

    @Suppress("OVERRIDE_DEPRECATION")
    override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest
    ): WebResourceResponse? = responseFor(request.url)

    @Suppress("DEPRECATION")
    override fun shouldInterceptRequest(view: WebView?, url: String): WebResourceResponse? =
        responseFor(Uri.parse(url))

    private fun responseFor(uri: Uri): WebResourceResponse? {
        val url = uri.toString()
        if (!url.startsWith(originPrefix)) {
            return if (url.startsWith("data:") || url.startsWith("about:")) null else emptyResponse()
        }

        val encodedPath = uri.encodedPath ?: return emptyResponse()
        val encodedResource = encodedPath.removePrefix("/epub/$bookId/")
        val resourcePath = EpubPathResolver.resolve(basePath = "", reference = encodedResource)
        if (resourcePath.isBlank()) return emptyResponse()

        val zip = runCatching { ZipFile(bookPath) }.getOrNull() ?: return emptyResponse()
        val zipEntry = zip.getEntry(resourcePath)
        if (zipEntry == null) {
            zip.close()
            return emptyResponse()
        }
        val stream = runCatching { zip.getInputStream(zipEntry) }.getOrElse {
            zip.close()
            return emptyResponse()
        }
        val responseStream = ZipClosingInputStream(stream, zip)
        val mimeType = webViewMimeType(resourceMimeTypes[resourcePath] ?: mimeTypeFor(resourcePath))
        return WebResourceResponse(mimeType, charsetFor(mimeType), responseStream)
    }

    private fun mimeTypeFor(path: String): String = when (path.substringAfterLast('.', "").lowercase()) {
        "xhtml", "html", "htm" -> "application/xhtml+xml"
        "css" -> "text/css"
        "svg" -> "image/svg+xml"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "woff" -> "font/woff"
        "woff2" -> "font/woff2"
        "ttf" -> "font/ttf"
        "otf" -> "font/otf"
        else -> "application/octet-stream"
    }

    private fun charsetFor(mimeType: String): String? =
        if (mimeType.startsWith("text/") || mimeType == "application/xhtml+xml") "UTF-8" else null

    private fun emptyResponse() = WebResourceResponse(
        "text/plain",
        "UTF-8",
        ByteArrayInputStream(ByteArray(0))
    )

    private class ZipClosingInputStream(
        input: InputStream,
        private val zip: ZipFile
    ) : FilterInputStream(input) {
        override fun close() {
            runCatching { super.close() }
            zip.close()
        }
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
