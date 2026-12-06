package com.project.alumi.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import com.project.alumi.core.theme.ReadingFont
import com.project.alumi.core.theme.HighlightStyle
import com.project.alumi.core.theme.ReadingMargin
import com.project.alumi.core.theme.ReadingMode
import com.project.alumi.core.theme.ReadingTextSize
import com.project.alumi.core.theme.ThemePreference
import com.project.alumi.data.epub.ReadingPosition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.alumiDataStore by preferencesDataStore(name = "alumi_preferences")

data class ReadingPreferences(
    val theme: ThemePreference = ThemePreference.Default,
    val fontSize: Float = ReadingTextSize.Default,
    val fontFamily: ReadingFont = ReadingFont.Default,
    val brightness: Float = 1f,
    val margins: ReadingMargin = ReadingMargin.Default,
    val readingMode: ReadingMode = ReadingMode.Default,
    val lastHighlightStyle: HighlightStyle = HighlightStyle.Default,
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
        val lastHighlightStyle = stringPreferencesKey("last_highlight_style")
    }

    val readingPreferences: Flow<ReadingPreferences> = context.alumiDataStore.data.map { preferences ->
        ReadingPreferences(
            theme = ThemePreference.fromStorage(preferences[Keys.theme]),
            fontSize = (preferences[Keys.fontSize] ?: ReadingTextSize.Default)
                .coerceIn(ReadingTextSize.Min, ReadingTextSize.Max),
            fontFamily = ReadingFont.fromStorage(preferences[Keys.fontFamily]),
            brightness = preferences[Keys.brightness] ?: 1f,
            margins = ReadingMargin.fromMultiplier(preferences[Keys.margins] ?: ReadingMargin.Default.multiplier),
            readingMode = ReadingMode.fromStorage(preferences[Keys.readingMode]),
            lastHighlightStyle = HighlightStyle.fromStorage(preferences[Keys.lastHighlightStyle]),
            lastOpenedBook = preferences[Keys.lastOpenedBook]
        )
    }

    suspend fun setTheme(theme: ThemePreference) =
        context.alumiDataStore.edit { it[Keys.theme] = theme.storageKey }
    suspend fun setFontSize(size: Float) = context.alumiDataStore.edit {
        it[Keys.fontSize] = size.coerceIn(ReadingTextSize.Min, ReadingTextSize.Max)
    }
    suspend fun setFontFamily(family: ReadingFont) =
        context.alumiDataStore.edit { it[Keys.fontFamily] = family.storageKey }
    suspend fun setBrightness(value: Float) = context.alumiDataStore.edit { it[Keys.brightness] = value }
    suspend fun setMargins(value: ReadingMargin) =
        context.alumiDataStore.edit { it[Keys.margins] = value.multiplier }

    /** Restores the reading appearance; keeps the library and reading positions. */
    suspend fun resetReadingAppearance() = context.alumiDataStore.edit {
        it.remove(Keys.theme)
        it.remove(Keys.fontSize)
        it.remove(Keys.fontFamily)
        it.remove(Keys.margins)
        it.remove(Keys.readingMode)
    }
    suspend fun setReadingMode(mode: ReadingMode) =
        context.alumiDataStore.edit { it[Keys.readingMode] = mode.storageKey }
    suspend fun setLastHighlightStyle(style: HighlightStyle) =
        context.alumiDataStore.edit { it[Keys.lastHighlightStyle] = style.storageKey }
    suspend fun setLastOpenedBook(bookId: String?) = context.alumiDataStore.edit {
        if (bookId == null) it.remove(Keys.lastOpenedBook) else it[Keys.lastOpenedBook] = bookId
    }

    fun readingPosition(bookId: String): Flow<ReadingPosition?> =
        context.alumiDataStore.data.map { preferences ->
            preferences[positionKey(bookId)]?.let { encoded ->
                runCatching {
                    val json = JSONObject(encoded)
                    ReadingPosition(
                        chapterPath = json.getString("chapterPath"),
                        scrollFraction = json.optDouble("scrollFraction", 0.0).toFloat(),
                        fragment = json.optString("fragment").takeIf { it.isNotBlank() }
                    )
                }.getOrNull()
            }
        }

    suspend fun setReadingPosition(bookId: String, position: ReadingPosition) {
        context.alumiDataStore.edit { preferences ->
            preferences[positionKey(bookId)] = JSONObject().apply {
                put("chapterPath", position.chapterPath)
                put("scrollFraction", position.scrollFraction.coerceIn(0f, 1f))
                position.fragment?.let { put("fragment", it) }
            }.toString()
        }
    }

    private fun positionKey(bookId: String) = stringPreferencesKey("reading_position_$bookId")
}
