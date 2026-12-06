package com.project.alumi.feature.about

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.project.alumi.R
import com.project.alumi.core.designsystem.AlumiLogo
import com.project.alumi.core.designsystem.AlumiScaffold
import com.project.alumi.core.ui.AlumiLayout
import com.project.alumi.core.ui.AlumiSpacing

@Composable
fun AboutScreen(state: AboutUiState, onNavigateBack: () -> Unit) {
    AlumiScaffold(
        title = stringResource(R.string.about_title),
        onNavigateBack = onNavigateBack
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = AlumiLayout.MaxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = AlumiSpacing.Large, vertical = AlumiSpacing.ExtraLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AlumiLogo()
                Spacer(Modifier.height(AlumiSpacing.Large))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(AlumiSpacing.Small))
                Text(
                    text = stringResource(R.string.about_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.about_meaning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (state.versionName.isNotBlank()) {
                    Spacer(Modifier.height(AlumiSpacing.Small))
                    Text(
                        text = stringResource(R.string.about_version, state.versionName),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(AlumiSpacing.ExtraLarge))
                AboutSection(
                    title = stringResource(R.string.about_privacy_title),
                    body = stringResource(R.string.about_privacy_body)
                )
                Spacer(Modifier.height(AlumiSpacing.Large))
                AboutSection(
                    title = stringResource(R.string.about_fonts_title),
                    body = stringResource(R.string.about_fonts_body)
                )
            }
        }
    }
}

@Composable
private fun AboutSection(title: String, body: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(AlumiSpacing.ExtraSmall))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
