package com.project.alumi.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val filePath: String,
    val coverPath: String? = null,
    val addedAt: Long = 0L
)

/** A marked page: a place inside a chapter, with a few words to recognise it by. */
@Entity(tableName = "bookmarks", indices = [Index("bookId")])
data class Bookmark(
    @PrimaryKey val id: String,
    val bookId: String,
    val chapterPath: String,
    /** Position inside the chapter, 0 (start) to 1 (end). */
    val position: Float,
    val excerpt: String = "",
    val createdAt: Long = 0L
)

/**
 * A marked passage. Offsets count characters of the chapter's body text, so the passage is found
 * again after re-rendering with another font, size or theme.
 */
@Entity(tableName = "highlights", indices = [Index("bookId")])
data class Highlight(
    @PrimaryKey val id: String,
    val bookId: String,
    val chapterPath: String,
    val startOffset: Int,
    val endOffset: Int,
    val selectedText: String,
    /** Storage key of a HighlightStyle (yellow, green, blue, pink, underline). */
    val color: String,
    val note: String? = null,
    val createdAt: Long = 0L
)

@Entity(tableName = "annotations")
data class Annotation(
    @PrimaryKey val id: String,
    val bookId: String,
    val location: String,
    val text: String,
    val createdAt: Long = 0L
)

@Entity(tableName = "reading_progress")
data class ReadingProgress(
    @PrimaryKey val bookId: String,
    val location: String,
    val updatedAt: Long = 0L
)
