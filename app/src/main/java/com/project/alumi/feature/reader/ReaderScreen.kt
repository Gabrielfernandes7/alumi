package com.project.alumi.feature.reader

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun ReaderScreen(state: ReaderUiState) {
    AlumiScaffold(title = "Reader") { paddingValues ->
        AlumiPlaceholder(
            title = state.title,
            message = state.message,
            modifier = androidx.compose.ui.Modifier.padding(paddingValues)
        )
    }
}
