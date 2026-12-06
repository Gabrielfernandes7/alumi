package com.project.alumi.feature.importbook

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.project.alumi.R
import com.project.alumi.core.designsystem.AlumiButton
import com.project.alumi.core.designsystem.AlumiProgress
import com.project.alumi.core.designsystem.AlumiScaffold
import com.project.alumi.core.designsystem.AlumiSurface
import com.project.alumi.core.ui.AlumiSpacing

/** Some providers label EPUBs as generic binaries; the parser decides what is readable. */
private val EpubMimeTypes = arrayOf("application/epub+zip", "application/zip", "application/octet-stream")

@Composable
fun ImportBookScreen(
    state: ImportBookUiState,
    onNavigateBack: () -> Unit,
    onUriSelected: (Uri) -> Unit
) {
    // The FAB means "pick a file", so the picker opens right away. If that first pick is
    // cancelled, the person changed their mind: go back instead of leaving an extra screen.
    var autoLaunched by rememberSaveable { mutableStateOf(false) }
    var firstPickPending by rememberSaveable { mutableStateOf(true) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val wasFirstPick = firstPickPending
        firstPickPending = false
        when {
            uri != null -> onUriSelected(uri)
            wasFirstPick -> onNavigateBack()
        }
    }
    LaunchedEffect(Unit) {
        if (!autoLaunched) {
            autoLaunched = true
            launcher.launch(EpubMimeTypes)
        }
    }

    AlumiScaffold(
        title = stringResource(R.string.import_title),
        onNavigateBack = onNavigateBack
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .padding(AlumiSpacing.ExtraLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (state.isImporting) {
                    AlumiProgress(label = stringResource(R.string.import_in_progress))
                } else {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.height(AlumiSpacing.Large))
                    Text(
                        text = stringResource(R.string.import_heading),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.height(AlumiSpacing.Small))
                    Text(
                        text = stringResource(R.string.import_message),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    state.error?.let { error ->
                        Spacer(Modifier.height(AlumiSpacing.Large))
                        ImportErrorNotice(error)
                    }
                    Spacer(Modifier.height(AlumiSpacing.Large))
                    AlumiButton(
                        text = stringResource(
                            if (state.error == null) R.string.import_choose else R.string.import_choose_another
                        ),
                        icon = Icons.Outlined.FileOpen,
                        onClick = { launcher.launch(EpubMimeTypes) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportErrorNotice(error: ImportError) {
    val message = stringResource(
        when (error) {
            ImportError.CouldNotOpen -> R.string.import_error_open
            ImportError.NotAnEpub -> R.string.import_error_invalid
        }
    )
    AlumiSurface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(AlumiSpacing.Medium),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.size(AlumiSpacing.Medium))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
