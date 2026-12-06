package com.project.alumi.data.repository

import com.project.alumi.data.database.Bookmark
import com.project.alumi.data.database.BookmarkDao
import com.project.alumi.data.database.Highlight
import com.project.alumi.data.database.HighlightDao
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Bookmarks and highlights of a book, stored locally in Room. */
@Singleton
class AnnotationRepository @Inject constructor(
    private val bookmarks: BookmarkDao,
    private val highlights: HighlightDao
) {
    fun observeBookmarks(bookId: String): Flow<List<Bookmark>> = bookmarks.observe(bookId)

    fun observeHighlights(bookId: String): Flow<List<Highlight>> = highlights.observe(bookId)

    suspend fun addBookmark(bookId: String, chapterPath: String, position: Float, excerpt: String) =
        bookmarks.upsert(
            Bookmark(
                id = UUID.randomUUID().toString(),
                bookId = bookId,
                chapterPath = chapterPath,
                position = position.coerceIn(0f, 1f),
                excerpt = excerpt.take(MaxExcerpt),
                createdAt = System.currentTimeMillis()
            )
        )

    suspend fun removeBookmark(bookmark: Bookmark) = bookmarks.delete(bookmark)

    suspend fun addHighlight(
        bookId: String,
        chapterPath: String,
        startOffset: Int,
        endOffset: Int,
        text: String,
        color: String
    ): Highlight {
        val highlight = Highlight(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            chapterPath = chapterPath,
            startOffset = startOffset,
            endOffset = endOffset,
            selectedText = text,
            color = color,
            createdAt = System.currentTimeMillis()
        )
        highlights.upsert(highlight)
        return highlight
    }

    suspend fun updateHighlight(highlight: Highlight) = highlights.upsert(highlight)

    suspend fun removeHighlight(id: String) = highlights.delete(id)

    suspend fun removeAllFor(bookId: String) {
        bookmarks.deleteForBook(bookId)
        highlights.deleteForBook(bookId)
    }

    private companion object {
        const val MaxExcerpt = 160
    }
}
