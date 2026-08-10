package com.project.alumi.feature.importbook

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.data.epub.EpubParser
import com.project.alumi.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import javax.inject.Inject

data class ImportBookUiState(
    val title: String = "Import an EPUB",
    val message: String = "Choose an EPUB stored on this device.",
    val isImporting: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ImportBookViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val parser: EpubParser,
    private val repository: BookRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ImportBookUiState())
    val uiState: StateFlow<ImportBookUiState> = _uiState.asStateFlow()

    fun importUri(uri: Uri, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isImporting = true, error = null)
            val result = runCatching {
                val file = copyToLibrary(uri)
                val book = parser.parse(file.absolutePath).getOrThrow()
                repository.addBook(book)
            }
            result.onSuccess {
                _uiState.value = ImportBookUiState()
                onSuccess()
            }.onFailure { error ->
                _uiState.value = ImportBookUiState(
                    error = error.message ?: "Could not import this EPUB."
                )
            }
        }
    }

    private fun copyToLibrary(uri: Uri): File {
        val target = File(context.filesDir, "books/${UUID.randomUUID()}.epub")
        target.parentFile?.mkdirs()
        val input = context.contentResolver.openInputStream(uri)
            ?: error("The selected file could not be opened.")
        input.use { source -> target.outputStream().use(source::copyTo) }
        return target
    }
}
