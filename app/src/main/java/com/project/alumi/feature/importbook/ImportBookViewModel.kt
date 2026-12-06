package com.project.alumi.feature.importbook

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.alumi.data.epub.EpubParser
import com.project.alumi.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

enum class ImportError { CouldNotOpen, NotAnEpub }

data class ImportBookUiState(
    val isImporting: Boolean = false,
    val error: ImportError? = null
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
        if (_uiState.value.isImporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, error = null) }
            val copy = withContext(Dispatchers.IO) { runCatching { copyToLibrary(uri) } }.getOrElse {
                _uiState.value = ImportBookUiState(error = ImportError.CouldNotOpen)
                return@launch
            }
            val added = runCatching {
                val book = parser.parse(copy.absolutePath).getOrThrow()
                repository.addBook(book)
            }
            if (added.isSuccess) {
                _uiState.value = ImportBookUiState()
                onSuccess()
            } else {
                // Do not keep a copy of a file that never made it into the library.
                withContext(Dispatchers.IO) { copy.delete() }
                _uiState.value = ImportBookUiState(error = ImportError.NotAnEpub)
            }
        }
    }

    private fun copyToLibrary(uri: Uri): File {
        val target = File(context.filesDir, "books/${UUID.randomUUID()}.epub")
        target.parentFile?.mkdirs()
        val input = context.contentResolver.openInputStream(uri)
            ?: error("The selected file could not be opened.")
        runCatching {
            input.use { source -> target.outputStream().use(source::copyTo) }
        }.onFailure {
            target.delete()
            throw it
        }
        return target
    }
}
