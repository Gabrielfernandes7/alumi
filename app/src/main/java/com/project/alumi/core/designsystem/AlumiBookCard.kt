package com.project.alumi.core.designsystem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.project.alumi.R
import com.project.alumi.core.ui.AlumiSpacing

private val CoverShape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 6.dp, bottomEnd = 6.dp)

/**
 * A book on the shelf: cover, title, author and a menu with secondary actions.
 * Long-press opens the same menu; TalkBack gets it as a custom action.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlumiBookCard(
    title: String,
    author: String?,
    coverPath: String?,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val authorText = author?.takeIf { it.isNotBlank() } ?: stringResource(R.string.book_unknown_author)
    val openLabel = stringResource(R.string.book_open)
    val removeLabel = stringResource(R.string.book_remove)
    val moreLabel = stringResource(R.string.book_more_actions, title)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = onOpen,
                    onClickLabel = openLabel,
                    onLongClick = { menuOpen = true },
                    onLongClickLabel = moreLabel,
                    role = Role.Button
                )
                .clearAndSetSemantics {
                    contentDescription = "$title, $authorText"
                    role = Role.Button
                    onClick(label = openLabel) { onOpen(); true }
                    customActions = listOf(
                        CustomAccessibilityAction(removeLabel) { onRemove(); true }
                    )
                }
                .padding(AlumiSpacing.ExtraSmall)
        ) {
            BookCover(title = title, author = authorText, coverPath = coverPath)
        }
        Spacer(Modifier.height(AlumiSpacing.Small))
        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = AlumiSpacing.ExtraSmall, top = AlumiSpacing.ExtraSmall)
                    .clearAndSetSemantics { }
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AlumiThemeTokens.fonts.literata,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = authorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                AlumiIconButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = moreLabel,
                    onClick = { menuOpen = true },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.offset(x = 12.dp, y = (-4).dp)
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    DropdownMenuItem(
                        text = { Text(removeLabel, style = MaterialTheme.typography.bodyLarge) },
                        onClick = {
                            menuOpen = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookCover(title: String, author: String, coverPath: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .shadow(elevation = 3.dp, shape = CoverShape, clip = false)
            .clip(CoverShape)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, CoverShape)
    ) {
        if (coverPath.isNullOrBlank()) {
            TypographicCover(title, author)
        } else {
            SubcomposeAsyncImage(
                model = coverPath,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { TypographicCover(title, author) },
                error = { TypographicCover(title, author) }
            )
        }
        // Spine shading: a thin darker band on the binding edge, like a real cover.
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(5.dp)
                .background(Color.Black.copy(alpha = 0.08f))
        )
    }
}

private data class CoverTone(val background: Color, val ink: Color, val rule: Color)

private val CoverTones = listOf(
    CoverTone(Color(0xFF5C4328), Color(0xFFFFF4DC), Color(0xFFE5A623)),
    CoverTone(Color(0xFF7A5230), Color(0xFFFFF8EE), Color(0xFFF4D58D)),
    CoverTone(Color(0xFF3E4A3D), Color(0xFFF3EAD3), Color(0xFFD7B66C)),
    CoverTone(Color(0xFF6B2E2A), Color(0xFFFBEBDD), Color(0xFFE5A623)),
    CoverTone(Color(0xFF34404F), Color(0xFFF1E9DA), Color(0xFFF2BE4D)),
    CoverTone(Color(0xFFE8D1A5), Color(0xFF3F2D18), Color(0xFF9B6917))
)

/** A generated cover for books that ship without one: the tone is stable per title. */
@Composable
private fun TypographicCover(title: String, author: String) {
    val tone = CoverTones[Math.floorMod(title.hashCode(), CoverTones.size)]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tone.background)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.6f))
        Text(
            text = title,
            color = tone.ink,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AlumiThemeTokens.fonts.literata,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 19.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .width(24.dp)
                .height(1.5.dp)
                .background(tone.rule)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = author,
            color = tone.ink.copy(alpha = 0.8f),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f))
    }
}
