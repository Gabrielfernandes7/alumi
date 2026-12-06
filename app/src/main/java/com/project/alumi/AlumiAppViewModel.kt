package com.project.alumi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.core.theme.ThemePreference
import com.project.alumi.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** App-wide state: the theme the person chose. `null` until the first read from DataStore. */
@HiltViewModel
class AlumiAppViewModel @Inject constructor(
    preferences: UserPreferencesRepository
) : ViewModel() {
    val themePreference: StateFlow<ThemePreference?> = preferences.readingPreferences
        .map { it.theme }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
