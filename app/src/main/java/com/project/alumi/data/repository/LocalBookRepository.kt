package com.project.alumi.data.repository

import android.content.Context
import java.io.File
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.project.alumi.data.database.Book
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.libraryDataStore by preferencesDataStore(name = "alumi_library")

@Singleton
class LocalBookRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : BookRepository {
    private val booksKey = stringPreferencesKey("books")

    override fun observeBooks(): Flow<List<Book>> = context.libraryDataStore.data
        .map { preferences -> decode(preferences[booksKey].orEmpty()) }

    override suspend fun addBook(book: Book) {
        context.libraryDataStore.edit { preferences ->
            val books = decode(preferences[booksKey].orEmpty())
                .filterNot { it.id == book.id }
                .plus(book)
            preferences[booksKey] = encode(books)
        }
    }

    override suspend fun findBook(id: String): Book? = observeBooks().first().find { it.id == id }

    override suspend fun removeBook(id: String, deleteLocalFile: Boolean) {
        val currentBooks = observeBooks().first()
        val book = currentBooks.find { it.id == id } ?: return
        context.libraryDataStore.edit { preferences ->
            preferences[booksKey] = encode(currentBooks.filterNot { it.id == id })
        }
        if (deleteLocalFile) {
            deleteIfOwned(book.filePath)
            book.coverPath?.let { coverPath ->
                if (coverPath != book.filePath) deleteIfOwned(coverPath)
            }
        }
    }

    /** Only files Alumi created in its own storage are deleted; anything else is left alone. */
    private fun deleteIfOwned(path: String) {
        val file = File(path).canonicalFile
        val ownRoot = context.filesDir.canonicalPath + File.separator
        if (file.path.startsWith(ownRoot)) file.delete()
    }

    private fun encode(books: List<Book>): String = JSONArray().apply {
        books.forEach { book ->
            put(JSONObject().apply {
                put("id", book.id)
                put("title", book.title)
                put("author", book.author)
                put("filePath", book.filePath)
                put("coverPath", book.coverPath)
                put("addedAt", book.addedAt)
            })
        }
    }.toString()

    private fun decode(value: String): List<Book> = runCatching {
        val json = JSONArray(value)
        List(json.length()) { index ->
            val item = json.getJSONObject(index)
            Book(
                id = item.getString("id"),
                title = item.getString("title"),
                author = item.getString("author"),
                filePath = item.getString("filePath"),
                coverPath = item.optString("coverPath").takeIf { it.isNotBlank() && it != "null" },
                addedAt = item.optLong("addedAt")
            )
        }
    }.getOrDefault(emptyList())
}
