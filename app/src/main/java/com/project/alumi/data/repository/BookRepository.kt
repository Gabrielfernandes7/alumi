package com.project.alumi.data.repository

import com.project.alumi.data.database.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
    suspend fun addBook(book: Book)
    suspend fun findBook(id: String): Book?
    suspend fun removeBook(id: String, deleteLocalFile: Boolean)
}
