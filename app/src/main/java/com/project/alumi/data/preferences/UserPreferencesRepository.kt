package com.project.alumi.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.alumiDataStore by preferencesDataStore(name = "alumi_preferences")

data class ReadingPreferences(
    val theme: String = "light",
    val fontSize: Float = 18f,
    val fontFamily: String = "serif",
    val brightness: Float = 1f,
    val margins: Float = 1f,
    val readingMode: String = "continuous",
    val lastOpenedBook: String? = null
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val fontSize = floatPreferencesKey("font_size")
        val fontFamily = stringPreferencesKey("font_family")
        val brightness = floatPreferencesKey("brightness")
        val margins = floatPreferencesKey("margins")
        val readingMode = stringPreferencesKey("reading_mode")
        val lastOpenedBook = stringPreferencesKey("last_opened_book")
        val motionEnabled = booleanPreferencesKey("motion_enabled")
    }

    val readingPreferences: Flow<ReadingPreferences> = context.alumiDataStore.data.map { preferences ->
        ReadingPreferences(
            theme = preferences[Keys.theme] ?: "light",
            fontSize = preferences[Keys.fontSize] ?: 18f,
            fontFamily = preferences[Keys.fontFamily] ?: "serif",
            brightness = preferences[Keys.brightness] ?: 1f,
            margins = preferences[Keys.margins] ?: 1f,
            readingMode = preferences[Keys.readingMode] ?: "continuous",
            lastOpenedBook = preferences[Keys.lastOpenedBook]
        )
    }

    suspend fun setTheme(theme: String) = context.alumiDataStore.edit { it[Keys.theme] = theme }
    suspend fun setFontSize(size: Float) = context.alumiDataStore.edit { it[Keys.fontSize] = size }
    suspend fun setFontFamily(family: String) = context.alumiDataStore.edit { it[Keys.fontFamily] = family }
    suspend fun setBrightness(value: Float) = context.alumiDataStore.edit { it[Keys.brightness] = value }
    suspend fun setMargins(value: Float) = context.alumiDataStore.edit { it[Keys.margins] = value }
    suspend fun setReadingMode(mode: String) = context.alumiDataStore.edit { it[Keys.readingMode] = mode }
    suspend fun setLastOpenedBook(bookId: String?) = context.alumiDataStore.edit {
        if (bookId == null) it.remove(Keys.lastOpenedBook) else it[Keys.lastOpenedBook] = bookId
    }
}
