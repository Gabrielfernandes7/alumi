package com.project.alumi.feature.importbook

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ImportBookUiState(
    val title: String = "Import your first EPUB",
    val message: String = "EPUB file selection will be added in the next slice. Your books will stay on this device."
)

@HiltViewModel
class ImportBookViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ImportBookUiState())
    val uiState: StateFlow<ImportBookUiState> = _uiState.asStateFlow()
}
