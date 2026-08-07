package com.project.alumi.feature.library

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.project.alumi.core.designsystem.AlumiEmptyState
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onImportClick: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    AlumiScaffold(
        title = "Library",
        bottomBar = bottomBar
    ) { paddingValues: PaddingValues ->
        if (state.isEmpty) {
            AlumiEmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                onImportClick = onImportClick
            )
        } else if (state.isLoading) {
            AlumiPlaceholder(
                title = "Library",
                message = "Loading your books…",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            // Book grid/list belongs here once the EPUB importer and Room DAO exist.
            AlumiPlaceholder(
                title = "Your books",
                message = "Book collection UI is ready for the local source.",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        }
    }
}
