package com.project.alumi.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.core.theme.ReadingFont
import com.project.alumi.core.theme.ReadingMargin
import com.project.alumi.core.theme.ReadingMode
import com.project.alumi.core.theme.ReadingTextSize
import com.project.alumi.core.theme.ThemePreference
import com.project.alumi.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

data class SettingsUiState(
    val theme: ThemePreference = ThemePreference.Default,
    val font: ReadingFont = ReadingFont.Default,
    val textSize: Float = ReadingTextSize.Default,
    val margin: ReadingMargin = ReadingMargin.Default,
    val readingMode: ReadingMode = ReadingMode.Default,
    val isLoaded: Boolean = false
) {
    val isDefault: Boolean
        get() = theme == ThemePreference.Default &&
            font == ReadingFont.Default &&
            textSize == ReadingTextSize.Default &&
            margin == ReadingMargin.Default &&
            readingMode == ReadingMode.Default
}

/** Every change is saved at once; there is no "Save" button to forget. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = preferences.readingPreferences
        .map { prefs ->
            SettingsUiState(
                theme = prefs.theme,
                font = prefs.fontFamily,
                textSize = prefs.fontSize,
                margin = prefs.margins,
                readingMode = prefs.readingMode,
                isLoaded = true
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { preferences.setTheme(theme) }
    }

    fun setFont(font: ReadingFont) {
        viewModelScope.launch { preferences.setFontFamily(font) }
    }

    fun setTextSize(size: Float) {
        viewModelScope.launch { preferences.setFontSize(size.roundToInt().toFloat()) }
    }

    fun setMargin(margin: ReadingMargin) {
        viewModelScope.launch { preferences.setMargins(margin) }
    }

    fun setReadingMode(mode: ReadingMode) {
        viewModelScope.launch { preferences.setReadingMode(mode) }
    }

    fun resetDefaults() {
        viewModelScope.launch { preferences.resetReadingAppearance() }
    }
}
