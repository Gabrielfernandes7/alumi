package com.project.alumi.data.repository

import com.project.alumi.data.database.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/** Temporary local source until the Room DAO and EPUB importer are implemented. */
class LocalBookRepository @Inject constructor() : BookRepository {
    override fun observeBooks(): Flow<List<Book>> = flowOf(emptyList())
}
