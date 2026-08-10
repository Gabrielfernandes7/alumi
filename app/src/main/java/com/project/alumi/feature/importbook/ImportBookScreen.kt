package com.project.alumi.feature.importbook

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun ImportBookScreen(
    state: ImportBookUiState,
    onNavigateBack: () -> Unit,
    onUriSelected: (Uri) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onUriSelected) }

    AlumiScaffold(title = "Import EPUB", onNavigateBack = onNavigateBack) { paddingValues ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            if (state.isImporting) {
                CircularProgressIndicator()
            } else {
                Text(state.title)
                Text(state.message)
                Button(onClick = {
                    launcher.launch(arrayOf("application/epub+zip", "application/zip", "*/*"))
                }) {
                    Text("Choose EPUB")
                }
                state.error?.let { error -> Text(error) }
            }
        }
    }
}
