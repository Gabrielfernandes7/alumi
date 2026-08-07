package com.project.alumi.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun SettingsScreen(state: SettingsUiState, bottomBar: @Composable () -> Unit) {
    AlumiScaffold(title = "Settings", bottomBar = bottomBar) { paddingValues ->
        AlumiPlaceholder(
            title = state.title,
            message = state.message,
            modifier = androidx.compose.ui.Modifier.padding(paddingValues)
        )
    }
}
