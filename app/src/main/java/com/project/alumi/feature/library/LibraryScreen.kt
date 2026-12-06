package com.project.alumi.feature.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.project.alumi.R
import com.project.alumi.core.designsystem.AlumiBookCard
import com.project.alumi.core.designsystem.AlumiDialog
import com.project.alumi.core.designsystem.AlumiEmptyState
import com.project.alumi.core.designsystem.AlumiFab
import com.project.alumi.core.designsystem.AlumiIconButton
import com.project.alumi.core.designsystem.AlumiScaffold
import com.project.alumi.core.ui.AlumiLayout
import com.project.alumi.core.ui.AlumiSpacing
import com.project.alumi.data.database.Book

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onImportClick: () -> Unit,
    onBookClick: (Book) -> Unit,
    onRemoveBook: (Book) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    var pendingRemovalId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingRemoval = state.books.firstOrNull { it.id == pendingRemovalId }

    AlumiScaffold(
        title = stringResource(R.string.library_title),
        actions = {
            AlumiIconButton(
                icon = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.action_settings),
                onClick = onOpenSettings
            )
            AlumiIconButton(
                icon = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.action_about),
                onClick = onOpenAbout
            )
        },
        floatingActionButton = {
            if (!state.isLoading) {
                AlumiFab(
                    text = stringResource(R.string.action_import_epub),
                    icon = Icons.Outlined.Add,
                    onClick = onImportClick,
                    // With an empty shelf the action needs its words; with books, the icon is enough.
                    expanded = state.isEmpty
                )
            }
        }
    ) { padding ->
        when {
            // Local data arrives within a frame; an empty screen avoids a loading flash.
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding))
            state.isEmpty -> AlumiEmptyState(
                title = stringResource(R.string.library_empty_title),
                message = stringResource(R.string.library_empty_message),
                modifier = Modifier.padding(padding)
            )
            else -> Shelf(
                books = state.books,
                contentPadding = padding,
                onBookClick = onBookClick,
                onRemoveRequest = { pendingRemovalId = it.id }
            )
        }
    }

    pendingRemoval?.let { book ->
        AlumiDialog(
            title = stringResource(R.string.remove_dialog_title, book.title),
            confirmText = stringResource(R.string.remove_dialog_confirm),
            destructive = true,
            onConfirm = {
                pendingRemovalId = null
                onRemoveBook(book)
            },
            onDismiss = { pendingRemovalId = null }
        ) {
            Text(
                text = stringResource(R.string.remove_dialog_message),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun Shelf(
    books: List<Book>,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    onRemoveRequest: (Book) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding()),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = AlumiLayout.MinCoverWidth),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = AlumiLayout.MaxShelfWidth),
            contentPadding = PaddingValues(
                start = AlumiSpacing.Large,
                end = AlumiSpacing.Large,
                top = AlumiSpacing.Small,
                bottom = contentPadding.calculateBottomPadding() + AlumiLayout.FabClearance
            ),
            horizontalArrangement = Arrangement.spacedBy(AlumiSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(AlumiSpacing.Large)
        ) {
            items(books, key = { it.id }) { book ->
                AlumiBookCard(
                    title = book.title,
                    author = book.author,
                    coverPath = book.coverPath,
                    onOpen = { onBookClick(book) },
                    onRemove = { onRemoveRequest(book) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}
