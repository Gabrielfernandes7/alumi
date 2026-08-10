package com.project.alumi.data.epub

import android.content.Context
import android.util.Xml
import com.project.alumi.data.database.Book
import dagger.hilt.android.qualifiers.ApplicationContext
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.zip.ZipFile
import javax.inject.Inject

class ZipEpubParser @Inject constructor(
    @param:ApplicationContext private val context: Context
) : EpubParser {
    override suspend fun parse(filePath: String): Result<Book> = runCatching {
        ZipFile(filePath).use { zip ->
            val packagePath = findPackagePath(zip)
            val opf = parsePackage(zip, packagePath)
            val id = File(filePath).nameWithoutExtension
            val coverPath = extractCover(zip, opf.coverPath, id)
            Book(
                id = id,
                title = opf.title.ifBlank { File(filePath).nameWithoutExtension },
                author = opf.author.ifBlank { "Unknown author" },
                filePath = filePath,
                coverPath = coverPath,
                addedAt = System.currentTimeMillis()
            )
        }
    }

    override suspend fun read(book: Book): Result<EpubDocument> = runCatching {
        ZipFile(book.filePath).use { zip ->
            val packagePath = findPackagePath(zip)
            val opf = parsePackage(zip, packagePath)
            val chapters = opf.spinePaths.mapNotNull { path ->
                val entry = zip.getEntry(path) ?: return@mapNotNull null
                val html = zip.getInputStream(entry).bufferedReader().use { it.readText() }
                EpubChapter(
                    resourcePath = path,
                    html = html,
                    mediaType = opf.resourceMimeTypes[path] ?: "application/xhtml+xml"
                )
            }

            EpubDocument(
                book = book,
                chapters = chapters,
                resourceMimeTypes = opf.resourceMimeTypes,
                navigation = parseNavigation(zip, opf)
            )
        }
    }

    private fun parseNavigation(zip: ZipFile, packageInfo: ParsedPackage): EpubNavigation {
        val navEntries = packageInfo.navPath?.let { path ->
            runCatching { parseNavDocument(zip, path) }.getOrDefault(emptyList())
        }.orEmpty()
        if (navEntries.isNotEmpty()) return EpubNavigation(navEntries)

        val ncxEntries = packageInfo.ncxPath?.let { path ->
            runCatching { parseNcxDocument(zip, path) }.getOrDefault(emptyList())
        }.orEmpty()
        return EpubNavigation(ncxEntries)
    }

    private fun findPackagePath(zip: ZipFile): String {
        val container = zip.getEntry("META-INF/container.xml")
            ?: error("EPUB container.xml is missing")
        val parser = Xml.newPullParser().apply {
            setInput(zip.getInputStream(container), null)
        }
        var packagePath: String? = null
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "rootfile") {
                packagePath = parser.getAttributeValue(null, "full-path")
                break
            }
        }
        return packagePath?.let { EpubPathResolver.resolve("", it) }
            ?: error("EPUB package path is missing")
    }

    private fun parsePackage(zip: ZipFile, packagePath: String): ParsedPackage {
        val entry = zip.getEntry(packagePath) ?: error("EPUB package is missing")
        val parser = Xml.newPullParser().apply {
            setInput(zip.getInputStream(entry), null)
        }
        val manifest = mutableMapOf<String, ManifestItem>()
        val spine = mutableListOf<SpineItem>()
        var title = ""
        var author = ""
        var coverId: String? = null
        var tocId: String? = null
        var text = StringBuilder()

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "item" -> {
                            val id = parser.getAttributeValue(null, "id")
                            val href = parser.getAttributeValue(null, "href")
                            if (id != null && href != null) {
                                manifest[id] = ManifestItem(
                                    path = EpubPathResolver.resolve(packagePath, href),
                                    mediaType = parser.getAttributeValue(null, "media-type")
                                        ?: mimeTypeFor(EpubPathResolver.resolve("", href)),
                                    properties = parser.getAttributeValue(null, "properties").orEmpty()
                                )
                            }
                            if (parser.getAttributeValue(null, "properties")?.contains("cover-image") == true) {
                                coverId = id
                            }
                        }
                        "itemref" -> parser.getAttributeValue(null, "idref")?.let { idref ->
                            spine += SpineItem(
                                idref = idref,
                                linear = parser.getAttributeValue(null, "linear") != "no"
                            )
                        }
                        "spine" -> tocId = parser.getAttributeValue(null, "toc")
                        "meta" -> if (parser.getAttributeValue(null, "name") == "cover") {
                            coverId = parser.getAttributeValue(null, "content")
                        }
                    }
                    text = StringBuilder()
                }
                XmlPullParser.TEXT -> text.append(parser.text)
                XmlPullParser.END_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "title" -> title = text.toString().trim()
                        "creator" -> author = text.toString().trim()
                    }
                }
            }
        }

        return ParsedPackage(
            title = title,
            author = author,
            coverPath = coverId?.let(manifest::get)?.path,
            spinePaths = spine.filter { it.linear }.mapNotNull { manifest[it.idref]?.path },
            resourceMimeTypes = manifest.values.associate { it.path to it.mediaType },
            navPath = manifest.values.firstOrNull { item ->
                item.properties.split(' ').contains("nav")
            }?.path,
            ncxPath = tocId?.let(manifest::get)?.path
                ?: manifest.values.firstOrNull { it.mediaType == "application/x-dtbncx+xml" }?.path
        )
    }

    private fun parseNavDocument(zip: ZipFile, path: String): List<EpubTocEntry> {
        val entry = zip.getEntry(path) ?: return emptyList()
        val parser = Xml.newPullParser().apply {
            setInput(zip.getInputStream(entry), null)
        }
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name.substringAfterLast(':') == "nav" &&
                (
                    parser.getAttributeValue(null, "epub:type")
                        ?: parser.getAttributeValue("http://www.idpf.org/2007/ops", "type")
                )?.split(' ')?.contains("toc") == true
            ) {
                return parseNavContainer(parser, path)
            }
        }
        return emptyList()
    }

    private fun parseNavContainer(parser: XmlPullParser, basePath: String): List<EpubTocEntry> {
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name.substringAfterLast(':') == "ol") {
                return parseNavList(parser, basePath)
            }
            if (parser.eventType == XmlPullParser.END_TAG && parser.name.substringAfterLast(':') == "nav") {
                return emptyList()
            }
        }
        return emptyList()
    }

    private fun parseNavList(parser: XmlPullParser, basePath: String): List<EpubTocEntry> {
        val entries = mutableListOf<EpubTocEntry>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when {
                parser.eventType == XmlPullParser.START_TAG && parser.name.substringAfterLast(':') == "li" ->
                    entries += parseNavItem(parser, basePath)
                parser.eventType == XmlPullParser.END_TAG && parser.name.substringAfterLast(':') == "ol" ->
                    return entries
            }
        }
        return entries
    }

    private fun parseNavItem(parser: XmlPullParser, basePath: String): EpubTocEntry {
        var title = ""
        var reference = ""
        var children = emptyList<EpubTocEntry>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when {
                parser.eventType == XmlPullParser.START_TAG &&
                    parser.name.substringAfterLast(':') in setOf("a", "span") -> {
                    if (reference.isBlank()) reference = parser.getAttributeValue(null, "href").orEmpty()
                    val text = readElementText(parser).trim()
                    if (title.isBlank()) title = text
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name.substringAfterLast(':') == "ol" ->
                    children = parseNavList(parser, basePath)
                parser.eventType == XmlPullParser.END_TAG && parser.name.substringAfterLast(':') == "li" ->
                    return createTocEntry(title, reference, basePath, children)
            }
        }
        return createTocEntry(title, reference, basePath, children)
    }

    private fun parseNcxDocument(zip: ZipFile, path: String): List<EpubTocEntry> {
        val entry = zip.getEntry(path) ?: return emptyList()
        val parser = Xml.newPullParser().apply {
            setInput(zip.getInputStream(entry), null)
        }
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "navMap") {
                return parseNcxList(parser, path)
            }
        }
        return emptyList()
    }

    private fun parseNcxList(parser: XmlPullParser, basePath: String): List<EpubTocEntry> {
        val entries = mutableListOf<EpubTocEntry>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when {
                parser.eventType == XmlPullParser.START_TAG && parser.name == "navPoint" ->
                    entries += parseNcxPoint(parser, basePath)
                parser.eventType == XmlPullParser.END_TAG && parser.name == "navMap" ->
                    return entries
            }
        }
        return entries
    }

    private fun parseNcxPoint(parser: XmlPullParser, basePath: String): EpubTocEntry {
        var title = ""
        var reference = ""
        val children = mutableListOf<EpubTocEntry>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when {
                parser.eventType == XmlPullParser.START_TAG && parser.name == "text" ->
                    title = readElementText(parser).trim()
                parser.eventType == XmlPullParser.START_TAG && parser.name == "content" ->
                    reference = parser.getAttributeValue(null, "src").orEmpty()
                parser.eventType == XmlPullParser.START_TAG && parser.name == "navPoint" ->
                    children += parseNcxPoint(parser, basePath)
                parser.eventType == XmlPullParser.END_TAG && parser.name == "navPoint" ->
                    return createTocEntry(title, reference, basePath, children)
            }
        }
        return createTocEntry(title, reference, basePath, children)
    }

    private fun readElementText(parser: XmlPullParser): String {
        val elementName = parser.name
        val text = StringBuilder()
        var depth = 1
        while (depth > 0 && parser.next() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> text.append(parser.text)
                XmlPullParser.END_TAG -> {
                    depth--
                    if (depth == 0 && parser.name != elementName) break
                }
            }
        }
        return text.toString()
    }

    private fun createTocEntry(
        title: String,
        reference: String,
        basePath: String,
        children: List<EpubTocEntry>
    ): EpubTocEntry {
        val pathReference = reference.substringBefore('#').substringBefore('?')
        val targetPath = if (pathReference.isBlank()) {
            basePath
        } else {
            EpubPathResolver.resolve(basePath, pathReference)
        }
        val fragment = reference.substringAfter('#', "").takeIf { it.isNotBlank() }
        return EpubTocEntry(
            title = title.ifBlank { targetPath.substringAfterLast('/') },
            targetPath = targetPath,
            fragment = fragment,
            children = children
        )
    }

    private fun extractCover(
        zip: ZipFile,
        coverPath: String?,
        bookId: String
    ): String? {
        if (coverPath == null) return null
        val entry = zip.getEntry(coverPath) ?: return null
        val target = File(context.filesDir, "covers/$bookId-${File(entry.name).name}")
        target.parentFile?.mkdirs()
        zip.getInputStream(entry).use { input -> target.outputStream().use(input::copyTo) }
        return target.absolutePath
    }

    private data class ParsedPackage(
        val title: String,
        val author: String,
        val coverPath: String?,
        val spinePaths: List<String>,
        val resourceMimeTypes: Map<String, String>,
        val navPath: String?,
        val ncxPath: String?
    )

    private data class ManifestItem(
        val path: String,
        val mediaType: String,
        val properties: String = ""
    )

    private data class SpineItem(
        val idref: String,
        val linear: Boolean
    )

    private fun mimeTypeFor(href: String): String = when (
        href.substringBefore('#').substringBefore('?').substringAfterLast('.', "").lowercase()
    ) {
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
}
