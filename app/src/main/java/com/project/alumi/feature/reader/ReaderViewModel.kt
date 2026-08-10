package com.project.alumi.feature.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.data.epub.EpubChapter
import com.project.alumi.data.epub.EpubParser
import com.project.alumi.data.repository.BookRepository
import com.project.alumi.data.preferences.UserPreferencesRepository
import com.project.alumi.core.designsystem.AlumiThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderUiState(
    val title: String = "Reader",
    val author: String = "",
    val bookId: String = "",
    val bookPath: String = "",
    val chapters: List<EpubChapter> = emptyList(),
    val resourceMimeTypes: Map<String, String> = emptyMap(),
    val theme: AlumiThemeMode = AlumiThemeMode.Light,
    val fontSizeSp: Float = 18f,
    val marginRem: Float = 1.25f,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
    private val parser: EpubParser,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.readingPreferences.collect { preferences ->
                _uiState.value = _uiState.value.copy(
                    theme = preferences.theme.toThemeMode(),
                    fontSizeSp = preferences.fontSize,
                    marginRem = (preferences.margins * 1.25f).coerceIn(0.75f, 2f)
                )
            }
        }
        val bookId = savedStateHandle.get<String>("bookId")
        if (bookId == null) {
            _uiState.value = ReaderUiState(isLoading = false, error = "Book not found.")
        } else {
            load(bookId)
        }
    }

    private fun String.toThemeMode(): AlumiThemeMode = when (lowercase()) {
        "dark" -> AlumiThemeMode.Dark
        "sepia" -> AlumiThemeMode.Sepia
        else -> AlumiThemeMode.Light
    }

    private fun load(bookId: String) {
        viewModelScope.launch {
            val result = runCatching {
                val book = repository.findBook(bookId) ?: error("Book not found.")
                parser.read(book).getOrThrow()
            }
            result.onSuccess { document ->
                val currentState = _uiState.value
                _uiState.value = currentState.copy(
                    title = document.book.title,
                    author = document.book.author,
                    bookId = document.book.id,
                    bookPath = document.book.filePath,
                    chapters = document.chapters,
                    resourceMimeTypes = document.resourceMimeTypes,
                    isLoading = false,
                    error = null
                )
            }.onFailure { error ->
                _uiState.value = ReaderUiState(
                    isLoading = false,
                    error = error.message ?: "Could not open this EPUB."
                )
            }
        }
    }
}
