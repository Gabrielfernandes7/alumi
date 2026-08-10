package com.project.alumi.data.epub

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.util.zip.ZipFile

class EpubResourceResolver(
    private val bookPath: String,
    private val bookId: String,
    private val resourceMimeTypes: Map<String, String>
) {
    private val originPrefix = "https://alumi.invalid/epub/$bookId/"

    fun responseFor(uri: Uri): WebResourceResponse? {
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
        val mimeType = EpubWebViewClient.webViewMimeType(
            resourceMimeTypes[resourcePath] ?: mimeTypeFor(resourcePath)
        )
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
}
