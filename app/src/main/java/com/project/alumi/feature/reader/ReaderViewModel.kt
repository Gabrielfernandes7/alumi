package com.project.alumi.feature.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.data.epub.EpubChapter
import com.project.alumi.data.epub.EpubNavigation
import com.project.alumi.data.epub.EpubParser
import com.project.alumi.data.epub.ReadingPosition
import com.project.alumi.data.repository.BookRepository
import com.project.alumi.data.preferences.UserPreferencesRepository
import com.project.alumi.core.designsystem.AlumiThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class ReaderUiState(
    val title: String = "Reader",
    val author: String = "",
    val bookId: String = "",
    val bookPath: String = "",
    val chapters: List<EpubChapter> = emptyList(),
    val resourceMimeTypes: Map<String, String> = emptyMap(),
    val navigation: EpubNavigation = EpubNavigation(),
    val currentChapterIndex: Int = 0,
    val readingPosition: ReadingPosition? = null,
    val controlsVisible: Boolean = false,
    val theme: AlumiThemeMode = AlumiThemeMode.Light,
    val fontSizeSp: Float = 17f,
    val marginRem: Float = 1.5f,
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
    private var positionSaveJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.readingPreferences.collect { preferences ->
                _uiState.value = _uiState.value.copy(
                    theme = preferences.theme.toThemeMode(),
                    fontSizeSp = preferences.fontSize,
                    marginRem = (preferences.margins * 1.5f).coerceIn(1.25f, 2.5f)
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
                val document = parser.read(book).getOrThrow()
                document to preferencesRepository.readingPosition(bookId).first()
            }
            result.onSuccess { (document, savedPosition) ->
                val currentState = _uiState.value
                val currentChapterIndex = savedPosition?.let { position ->
                    document.chapters.indexOfFirst { it.resourcePath == position.chapterPath }
                }?.takeIf { it >= 0 } ?: 0
                _uiState.value = currentState.copy(
                    title = document.book.title,
                    author = document.book.author,
                    bookId = document.book.id,
                    bookPath = document.book.filePath,
                    chapters = document.chapters,
                    resourceMimeTypes = document.resourceMimeTypes,
                    navigation = document.navigation,
                    currentChapterIndex = currentChapterIndex,
                    readingPosition = savedPosition,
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

    fun toggleControls() {
        _uiState.update { it.copy(controlsVisible = !it.controlsVisible) }
    }

    fun selectChapter(index: Int) {
        _uiState.update { state ->
            if (index !in state.chapters.indices) state else state.copy(
                currentChapterIndex = index,
                controlsVisible = false,
                readingPosition = ReadingPosition(state.chapters[index].resourcePath)
            )
        }
        val state = _uiState.value
        val bookId = state.bookId
        val position = state.readingPosition
        if (bookId.isNotBlank() && position != null) {
            positionSaveJob?.cancel()
            positionSaveJob = viewModelScope.launch {
                preferencesRepository.setReadingPosition(bookId, position)
            }
        }
    }

    fun onPositionChanged(position: ReadingPosition) {
        val state = _uiState.value
        val chapterIndex = state.chapters.indexOfFirst { it.resourcePath == position.chapterPath }
        _uiState.update {
            it.copy(
                currentChapterIndex = chapterIndex.takeIf { index -> index >= 0 } ?: it.currentChapterIndex,
                readingPosition = position
            )
        }
        if (state.bookId.isBlank()) return
        positionSaveJob?.cancel()
        positionSaveJob = viewModelScope.launch {
            delay(250L)
            preferencesRepository.setReadingPosition(state.bookId, position)
        }
    }
}
