package com.project.alumi.data.epub

import com.project.alumi.data.database.Book

/** Contract for the offline EPUB parser; rendering is intentionally outside this first slice. */
interface EpubParser {
    suspend fun parse(filePath: String): Result<Book>
}
