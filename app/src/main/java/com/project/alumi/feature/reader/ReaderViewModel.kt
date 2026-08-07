package com.project.alumi.feature.reader

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ReaderUiState(
    val title: String = "Reader",
    val message: String = "EPUB rendering will be added here. The architecture is prepared for pagination, themes, typography and annotations."
)

@HiltViewModel
class ReaderViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()
}
