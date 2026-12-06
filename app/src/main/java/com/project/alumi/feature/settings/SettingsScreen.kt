package com.project.alumi.feature.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.project.alumi.R
import com.project.alumi.core.designsystem.AlumiIconButton
import com.project.alumi.core.designsystem.AlumiOptionRow
import com.project.alumi.core.designsystem.AlumiScaffold
import com.project.alumi.core.designsystem.AlumiSectionHeader
import com.project.alumi.core.designsystem.AlumiSlider
import com.project.alumi.core.designsystem.AlumiTextButton
import com.project.alumi.core.designsystem.AlumiThemeMode
import com.project.alumi.core.designsystem.AlumiThemeTokens
import com.project.alumi.core.designsystem.alumiReadingTextStyle
import com.project.alumi.core.designsystem.readingPalette
import com.project.alumi.core.theme.ReadingFont
import com.project.alumi.core.theme.ReadingMargin
import com.project.alumi.core.theme.ReadingMode
import com.project.alumi.core.theme.ReadingTextSize
import com.project.alumi.core.theme.ThemePreference
import com.project.alumi.core.ui.AlumiLayout
import com.project.alumi.core.ui.AlumiSpacing
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onNavigateBack: () -> Unit,
    onThemeSelected: (ThemePreference) -> Unit,
    onFontSelected: (ReadingFont) -> Unit,
    onTextSizeChanged: (Float) -> Unit,
    onMarginSelected: (ReadingMargin) -> Unit,
    onReadingModeSelected: (ReadingMode) -> Unit,
    onResetDefaults: () -> Unit
) {
    AlumiScaffold(
        title = stringResource(R.string.settings_title),
        onNavigateBack = onNavigateBack
    ) { padding ->
        if (!state.isLoaded) return@AlumiScaffold
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = AlumiLayout.MaxContentWidth),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + AlumiSpacing.ExtraLarge
                )
            ) {
                item { ReadingPreview(state) }

                item { AlumiSectionHeader(stringResource(R.string.settings_section_appearance)) }
                item {
                    Column(Modifier.selectableGroup()) {
                        ThemePreference.entries.forEach { theme ->
                            AlumiOptionRow(
                                title = stringResource(theme.labelRes()),
                                supportingText = if (theme == ThemePreference.System) {
                                    stringResource(R.string.settings_theme_system_detail)
                                } else null,
                                selected = state.theme == theme,
                                onClick = { onThemeSelected(theme) },
                                leading = { ThemeSwatch(theme) }
                            )
                        }
                    }
                }

                item { AlumiSectionHeader(stringResource(R.string.settings_section_reading)) }
                item { SettingLabel(stringResource(R.string.settings_page_turning)) }
                item {
                    Column(Modifier.selectableGroup()) {
                        ReadingMode.entries.forEach { mode ->
                            AlumiOptionRow(
                                title = stringResource(
                                    if (mode == ReadingMode.Pages) R.string.settings_mode_pages else R.string.settings_mode_scroll
                                ),
                                supportingText = stringResource(
                                    if (mode == ReadingMode.Pages) {
                                        R.string.settings_mode_pages_detail
                                    } else {
                                        R.string.settings_mode_scroll_detail
                                    }
                                ),
                                selected = state.readingMode == mode,
                                onClick = { onReadingModeSelected(mode) }
                            )
                        }
                    }
                }
                item { SettingLabel(stringResource(R.string.settings_font)) }
                item {
                    Column(Modifier.selectableGroup()) {
                        ReadingFont.entries.forEach { font ->
                            AlumiOptionRow(
                                title = font.name,
                                titleStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AlumiThemeTokens.fonts.reading(font)
                                ),
                                selected = state.font == font,
                                onClick = { onFontSelected(font) }
                            )
                        }
                    }
                }
                item { TextSizeSetting(state.textSize, onTextSizeChanged) }
                item { SettingLabel(stringResource(R.string.settings_margins)) }
                item {
                    Column(Modifier.selectableGroup()) {
                        ReadingMargin.entries.forEach { margin ->
                            AlumiOptionRow(
                                title = stringResource(margin.labelRes()),
                                selected = state.margin == margin,
                                onClick = { onMarginSelected(margin) }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AlumiSpacing.Medium, vertical = AlumiSpacing.Medium)
                    ) {
                        if (!state.isDefault) {
                            AlumiTextButton(
                                text = stringResource(R.string.settings_reset),
                                onClick = onResetDefaults
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A small page that shows the current choices, so every change is visible at once. */
@Composable
private fun ReadingPreview(state: SettingsUiState) {
    val palette = AlumiThemeTokens.mode.readingPalette()
    val family = AlumiThemeTokens.fonts.reading(state.font)
    val horizontal = (20 * state.margin.multiplier).dp
    Column(
        modifier = Modifier
            .padding(horizontal = AlumiSpacing.Large, vertical = AlumiSpacing.Small)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = horizontal, vertical = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_preview),
            style = MaterialTheme.typography.labelMedium,
            color = palette.secondary
        )
        Spacer(Modifier.height(AlumiSpacing.Small))
        Text(
            text = stringResource(R.string.settings_preview_text),
            style = alumiReadingTextStyle(family, state.textSize),
            color = palette.foreground
        )
    }
}

@Composable
private fun TextSizeSetting(value: Float, onChange: (Float) -> Unit) {
    // Follows the finger locally; the stored value updates as it moves.
    var dragging by remember(value) { mutableFloatStateOf(value) }
    val sizeLabel = stringResource(R.string.settings_text_size)
    val steps = (ReadingTextSize.Max - ReadingTextSize.Min).toInt() - 1
    Column(Modifier.padding(top = AlumiSpacing.Small)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AlumiSpacing.Large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sizeLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = dragging.roundToInt().toString(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = AlumiSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlumiIconButton(
                icon = Icons.Outlined.TextDecrease,
                contentDescription = stringResource(R.string.settings_text_smaller),
                enabled = dragging > ReadingTextSize.Min,
                onClick = { onChange((dragging - 1).coerceAtLeast(ReadingTextSize.Min)) }
            )
            AlumiSlider(
                value = dragging,
                onValueChange = {
                    // Snap steps are whole sizes; only store when the size actually changes.
                    val changed = it.roundToInt() != dragging.roundToInt()
                    dragging = it
                    if (changed) onChange(it)
                },
                valueRange = ReadingTextSize.Min..ReadingTextSize.Max,
                steps = steps,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = sizeLabel
                        stateDescription = dragging.roundToInt().toString()
                    }
            )
            AlumiIconButton(
                icon = Icons.Outlined.TextIncrease,
                contentDescription = stringResource(R.string.settings_text_larger),
                enabled = dragging < ReadingTextSize.Max,
                onClick = { onChange((dragging + 1).coerceAtMost(ReadingTextSize.Max)) }
            )
        }
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = AlumiSpacing.Large,
            end = AlumiSpacing.Large,
            top = AlumiSpacing.Small
        )
    )
}

@Composable
private fun ThemeSwatch(theme: ThemePreference) {
    val outline = MaterialTheme.colorScheme.outline
    val modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .border(1.dp, outline, CircleShape)
    if (theme == ThemePreference.System) {
        // Half light, half dark.
        Row(modifier) {
            Box(Modifier.weight(1f).fillMaxSize().background(AlumiThemeMode.Light.readingPalette().background))
            Box(Modifier.weight(1f).fillMaxSize().background(AlumiThemeMode.Dark.readingPalette().background))
        }
    } else {
        val palette = theme.resolve(systemInDarkTheme = false).readingPalette()
        Box(modifier.background(palette.background), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(palette.foreground)
            )
        }
    }
}

private fun ThemePreference.labelRes(): Int = when (this) {
    ThemePreference.System -> R.string.settings_theme_system
    ThemePreference.Light -> R.string.settings_theme_light
    ThemePreference.Dark -> R.string.settings_theme_dark
    ThemePreference.Sepia -> R.string.settings_theme_sepia
}

private fun ReadingMargin.labelRes(): Int = when (this) {
    ReadingMargin.Narrow -> R.string.settings_margin_narrow
    ReadingMargin.Normal -> R.string.settings_margin_normal
    ReadingMargin.Wide -> R.string.settings_margin_wide
}
