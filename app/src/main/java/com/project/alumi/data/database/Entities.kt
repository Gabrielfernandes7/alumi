package com.project.alumi.data.database

import androidx.room.Entity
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

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey val id: String,
    val bookId: String,
    val location: String,
    val createdAt: Long = 0L
)

@Entity(tableName = "highlights")
data class Highlight(
    @PrimaryKey val id: String,
    val bookId: String,
    val location: String,
    val selectedText: String,
    val color: String,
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
