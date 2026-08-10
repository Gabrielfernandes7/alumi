package com.project.alumi.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.project.alumi.data.database.Book
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onImportClick: () -> Unit,
    bottomBar: @Composable () -> Unit,
    onBookClick: (Book) -> Unit = {},
    onRemoveBook: (Book, Boolean) -> Unit = { _, _ -> }
) {
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    AlumiScaffold(
        title = "Alumi",
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onImportClick,
                modifier = Modifier.semantics { contentDescription = "Import EPUB" }
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
            }
        }
    ) { paddingValues: PaddingValues ->
        when {
            state.isLoading ->
            AlumiPlaceholder(
                title = "Library",
                message = "Loading your books…",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
            state.isEmpty -> EmptyLibrary(modifier = Modifier.padding(paddingValues))
            else -> BookGrid(
                books = state.books,
                modifier = Modifier.padding(paddingValues),
                onBookClick = onBookClick,
                onBookLongClick = { book -> selectedBook = book }
            )
        }
    }

    selectedBook?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBook = null },
            title = { Text("Remover livro?") },
            text = { Text("Deseja também apagar este livro do seu celular?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveBook(book, true)
                        selectedBook = null
                    }
                ) { Text("Apagar também") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onRemoveBook(book, false)
                        selectedBook = null
                    }
                ) { Text("Só da biblioteca") }
            }
        )
    }
}

@Composable
private fun EmptyLibrary(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No books yet",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Import your first EPUB\nto begin reading.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BookGrid(
    books: List<Book>,
    modifier: Modifier = Modifier,
    onBookClick: (Book) -> Unit,
    onBookLongClick: (Book) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth < 480.dp -> 2
            maxWidth < 600.dp -> 3
            maxWidth < 840.dp -> 5
            else -> 7
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            items(books, key = { it.id }) { book ->
                BookShelfItem(
                    book = book,
                    onClick = { onBookClick(book) },
                    onLongClick = { onBookLongClick(book) }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun BookShelfItem(
    book: Book,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics {
                contentDescription = "${book.title}, ${book.author}"
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (book.coverPath.isNullOrBlank()) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            } else {
                AsyncImage(
                    model = book.coverPath,
                    contentDescription = "Capa de ${book.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = MaterialTheme.typography.titleLarge.fontSize * 0.72f,
                lineHeight = MaterialTheme.typography.titleLarge.lineHeight * 0.72f
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = book.author,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
