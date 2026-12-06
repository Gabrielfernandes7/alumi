package com.project.alumi.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Local database. Books still live in DataStore (LocalBookRepository); the Book, Annotation and
 * ReadingProgress tables are kept ready for when they move here.
 */
@Database(
    entities = [Book::class, Bookmark::class, Highlight::class, Annotation::class, ReadingProgress::class],
    version = 1,
    exportSchema = false
)
abstract class AlumiDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun highlightDao(): HighlightDao
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY chapterPath, position")
    fun observe(bookId: String): Flow<List<Bookmark>>

    @Upsert
    suspend fun upsert(bookmark: Bookmark)

    @Delete
    suspend fun delete(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: String)
}

@Dao
interface HighlightDao {
    @Query("SELECT * FROM highlights WHERE bookId = :bookId ORDER BY chapterPath, startOffset")
    fun observe(bookId: String): Flow<List<Highlight>>

    @Upsert
    suspend fun upsert(highlight: Highlight)

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM highlights WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: String)
}
