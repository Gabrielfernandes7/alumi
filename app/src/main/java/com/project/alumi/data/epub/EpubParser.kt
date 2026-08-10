package com.project.alumi.data.epub

import com.project.alumi.data.database.Book

data class EpubDocument(
    val book: Book,
    val chapters: List<EpubChapter>,
    val resourceMimeTypes: Map<String, String>,
    val navigation: EpubNavigation = EpubNavigation()
)

data class EpubChapter(
    val resourcePath: String,
    val html: String,
    val mediaType: String
)

interface EpubParser {
    suspend fun parse(filePath: String): Result<Book>
    suspend fun read(book: Book): Result<EpubDocument>
}
