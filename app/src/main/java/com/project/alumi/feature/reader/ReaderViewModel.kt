package com.project.alumi.feature.reader

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.core.theme.HighlightStyle
import com.project.alumi.core.theme.ReadingFont
import com.project.alumi.core.theme.ReadingMode
import com.project.alumi.core.theme.ReadingTextSize
import com.project.alumi.data.database.Bookmark
import com.project.alumi.data.database.Highlight
import com.project.alumi.data.epub.EpubChapter
import com.project.alumi.data.epub.EpubNavigation
import com.project.alumi.data.epub.EpubParser
import com.project.alumi.data.epub.EpubPathResolver
import com.project.alumi.data.epub.ReadingPosition
import com.project.alumi.data.preferences.UserPreferencesRepository
import com.project.alumi.data.repository.AnnotationRepository
import com.project.alumi.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.max

enum class ReaderError { NotFound, Unreadable, NoChapters }

/** Where to go once a chapter is on screen: a highlight, an anchor or a position. */
data class ReaderJump(
    val chapterIndex: Int,
    val fraction: Float? = null,
    val highlightId: String? = null,
    val fragment: String? = null,
    val id: Long = System.nanoTime()
)

/** The page colors come from the app theme (LocalAlumiThemeMode), not from this state. */
data class ReaderUiState(
    val title: String = "",
    val author: String = "",
    val bookId: String = "",
    val bookPath: String = "",
    val chapters: List<EpubChapter> = emptyList(),
    val resourceMimeTypes: Map<String, String> = emptyMap(),
    val navigation: EpubNavigation = EpubNavigation(),
    val currentChapterIndex: Int = 0,
    val readingPosition: ReadingPosition? = null,
    val pageInChapter: Int = 0,
    val pagesInChapter: Int = 1,
    val controlsVisible: Boolean = false,
    val font: ReadingFont = ReadingFont.Default,
    val fontSizeSp: Float = ReadingTextSize.Default,
    val marginRem: Float = 1.5f,
    val readingMode: ReadingMode = ReadingMode.Default,
    val bookmarks: List<Bookmark> = emptyList(),
    val highlights: List<Highlight> = emptyList(),
    val lastHighlightStyle: HighlightStyle = HighlightStyle.Default,
    val activeHighlightId: String? = null,
    val pendingJump: ReaderJump? = null,
    val isLoading: Boolean = true,
    val error: ReaderError? = null
) {
    val currentChapterPath: String? get() = chapters.getOrNull(currentChapterIndex)?.resourcePath

    val activeHighlight: Highlight? get() = highlights.firstOrNull { it.id == activeHighlightId }

    /** The bookmark on the page being read, if any: within half a page of the current position. */
    val currentBookmark: Bookmark?
        get() {
            val path = currentChapterPath ?: return null
            val position = readingPosition?.takeIf { it.chapterPath == path }?.scrollFraction ?: 0f
            val tolerance = 0.5f / max(1, pagesInChapter - 1)
            return bookmarks.firstOrNull { it.chapterPath == path && abs(it.position - position) <= tolerance }
        }
}

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
    private val parser: EpubParser,
    private val preferencesRepository: UserPreferencesRepository,
    private val annotations: AnnotationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()
    private var positionSaveJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.readingPreferences.collect { preferences ->
                _uiState.update {
                    it.copy(
                        font = preferences.fontFamily,
                        fontSizeSp = preferences.fontSize,
                        marginRem = 1.5f * preferences.margins.multiplier,
                        readingMode = preferences.readingMode,
                        lastHighlightStyle = preferences.lastHighlightStyle
                    )
                }
            }
        }
        val bookId = savedStateHandle.get<String>("bookId")
        if (bookId == null) {
            _uiState.update { it.copy(isLoading = false, error = ReaderError.NotFound) }
        } else {
            load(bookId)
            viewModelScope.launch {
                annotations.observeBookmarks(bookId).collect { list -> _uiState.update { it.copy(bookmarks = list) } }
            }
            viewModelScope.launch {
                annotations.observeHighlights(bookId).collect { list -> _uiState.update { it.copy(highlights = list) } }
            }
        }
    }

    private fun load(bookId: String) {
        viewModelScope.launch {
            val book = repository.findBook(bookId)
            if (book == null) {
                _uiState.update { it.copy(isLoading = false, error = ReaderError.NotFound) }
                return@launch
            }
            val result = runCatching {
                val document = parser.read(book).getOrThrow()
                document to preferencesRepository.readingPosition(bookId).first()
            }
            result.onSuccess { (document, savedPosition) ->
                val currentChapterIndex = savedPosition?.let { position ->
                    document.chapters.indexOfFirst { it.resourcePath == position.chapterPath }
                }?.takeIf { it >= 0 } ?: 0
                _uiState.update {
                    it.copy(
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
                        error = if (document.chapters.isEmpty()) ReaderError.NoChapters else null
                    )
                }
                preferencesRepository.setLastOpenedBook(document.book.id)
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, error = ReaderError.Unreadable) }
            }
        }
    }

    fun toggleControls() {
        _uiState.update { it.copy(controlsVisible = !it.controlsVisible) }
    }

    fun hideControls() {
        _uiState.update { it.copy(controlsVisible = false) }
    }

    /** [atEnd] opens the chapter on its last page, for turning back across a chapter boundary. */
    fun selectChapter(index: Int, atEnd: Boolean = false) {
        val chapter = _uiState.value.chapters.getOrNull(index) ?: return
        val position = ReadingPosition(chapter.resourcePath, if (atEnd) 1f else 0f)
        _uiState.update {
            it.copy(
                currentChapterIndex = index,
                controlsVisible = false,
                readingPosition = position,
                pendingJump = ReaderJump(index, fraction = position.scrollFraction)
            )
        }
        savePosition(position, debounce = false)
    }

    fun onPositionChanged(position: ReadingPosition, page: Int, pageCount: Int) {
        val state = _uiState.value
        val chapterIndex = state.chapters.indexOfFirst { it.resourcePath == position.chapterPath }
        _uiState.update {
            it.copy(
                currentChapterIndex = chapterIndex.takeIf { index -> index >= 0 } ?: it.currentChapterIndex,
                readingPosition = position,
                pageInChapter = page,
                pagesInChapter = pageCount
            )
        }
        savePosition(position, debounce = true)
    }

    private fun savePosition(position: ReadingPosition, debounce: Boolean) {
        val bookId = _uiState.value.bookId
        if (bookId.isBlank()) return
        positionSaveJob?.cancel()
        positionSaveJob = viewModelScope.launch {
            if (debounce) delay(250L)
            preferencesRepository.setReadingPosition(bookId, position)
        }
    }

    fun consumeJump(jump: ReaderJump) {
        _uiState.update { if (it.pendingJump?.id == jump.id) it.copy(pendingJump = null) else it }
    }

    fun openTocEntry(path: String, fragment: String?) {
        val index = _uiState.value.chapters.indexOfFirst { it.resourcePath == path }
        if (index < 0) return
        jumpTo(ReaderJump(index, fraction = if (fragment == null) 0f else null, fragment = fragment))
    }

    /** Links inside the book: other chapters and anchors open in place; web links are ignored. */
    fun openLink(href: String) {
        val state = _uiState.value
        val prefix = "https://alumi.invalid/epub/${state.bookId}/"
        if (!href.startsWith(prefix)) return
        val uri = Uri.parse(href)
        val path = EpubPathResolver.resolve("", uri.encodedPath.orEmpty().removePrefix("/epub/${state.bookId}/"))
        openTocEntry(path, uri.fragment?.takeIf { it.isNotBlank() })
    }

    fun openBookmark(bookmark: Bookmark) {
        val index = _uiState.value.chapters.indexOfFirst { it.resourcePath == bookmark.chapterPath }
        if (index >= 0) jumpTo(ReaderJump(index, fraction = bookmark.position))
    }

    fun openHighlightInText(highlight: Highlight) {
        val index = _uiState.value.chapters.indexOfFirst { it.resourcePath == highlight.chapterPath }
        if (index >= 0) jumpTo(ReaderJump(index, highlightId = highlight.id))
    }

    private fun jumpTo(jump: ReaderJump) {
        val chapter = _uiState.value.chapters.getOrNull(jump.chapterIndex) ?: return
        _uiState.update {
            it.copy(
                currentChapterIndex = jump.chapterIndex,
                controlsVisible = false,
                readingPosition = ReadingPosition(chapter.resourcePath, jump.fraction ?: 0f),
                pendingJump = jump
            )
        }
    }

    fun toggleBookmark(excerpt: String) {
        val state = _uiState.value
        val existing = state.currentBookmark
        val path = state.currentChapterPath ?: return
        viewModelScope.launch {
            if (existing != null) {
                annotations.removeBookmark(existing)
            } else {
                val position = state.readingPosition?.takeIf { it.chapterPath == path }?.scrollFraction ?: 0f
                annotations.addBookmark(state.bookId, path, position, excerpt)
            }
        }
    }

    fun removeBookmark(bookmark: Bookmark) {
        viewModelScope.launch { annotations.removeBookmark(bookmark) }
    }

    /** Saves a selected passage with the last marker used, then opens it for color and note. */
    fun addHighlight(chapterPath: String, start: Int, end: Int, text: String) {
        val state = _uiState.value
        if (state.bookId.isBlank() || end <= start || text.isBlank()) return
        viewModelScope.launch {
            val highlight = annotations.addHighlight(
                bookId = state.bookId,
                chapterPath = chapterPath,
                startOffset = start,
                endOffset = end,
                text = text.trim(),
                color = state.lastHighlightStyle.storageKey
            )
            _uiState.update { it.copy(activeHighlightId = highlight.id, controlsVisible = false) }
        }
    }

    fun openHighlight(id: String) {
        _uiState.update { it.copy(activeHighlightId = id, controlsVisible = false) }
    }

    fun closeHighlight() {
        _uiState.update { it.copy(activeHighlightId = null) }
    }

    fun setHighlightStyle(highlight: Highlight, style: HighlightStyle) {
        viewModelScope.launch {
            annotations.updateHighlight(highlight.copy(color = style.storageKey))
            preferencesRepository.setLastHighlightStyle(style)
        }
    }

    fun setHighlightNote(highlight: Highlight, note: String) {
        viewModelScope.launch {
            annotations.updateHighlight(highlight.copy(note = note.trim().takeIf { it.isNotEmpty() }))
        }
    }

    fun deleteHighlight(highlight: Highlight) {
        _uiState.update { it.copy(activeHighlightId = null) }
        viewModelScope.launch { annotations.removeHighlight(highlight.id) }
    }
}
