package com.project.alumi.feature.about

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun AboutScreen(state: AboutUiState, bottomBar: @Composable () -> Unit) {
    AlumiScaffold(title = "About", bottomBar = bottomBar) { paddingValues ->
        AlumiPlaceholder(
            title = state.title,
            message = state.message,
            modifier = androidx.compose.ui.Modifier.padding(paddingValues)
        )
    }
}
