package com.project.alumi.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.data.database.Book
import com.project.alumi.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && books.isEmpty()
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: BookRepository
) : ViewModel() {
    val uiState: StateFlow<LibraryUiState> = repository.observeBooks()
        .map { books -> LibraryUiState(books = books, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState()
        )

    fun removeBook(book: Book, deleteLocalFile: Boolean) {
        viewModelScope.launch {
            repository.removeBook(book.id, deleteLocalFile)
        }
    }
}
