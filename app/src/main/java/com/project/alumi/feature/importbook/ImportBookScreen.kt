package com.project.alumi.feature.importbook

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun ImportBookScreen(state: ImportBookUiState, onNavigateBack: () -> Unit) {
    AlumiScaffold(title = "Import EPUB", onNavigateBack = onNavigateBack) { paddingValues ->
        AlumiPlaceholder(
            title = state.title,
            message = state.message,
            modifier = androidx.compose.ui.Modifier.padding(paddingValues)
        )
    }
}
