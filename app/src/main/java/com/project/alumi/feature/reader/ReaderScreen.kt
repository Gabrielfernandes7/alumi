package com.project.alumi.feature.reader

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.project.alumi.R
import com.project.alumi.core.designsystem.AlumiBottomSheet
import com.project.alumi.core.designsystem.AlumiButton
import com.project.alumi.core.designsystem.AlumiFontFiles
import com.project.alumi.core.designsystem.AlumiIconButton
import com.project.alumi.core.designsystem.AlumiMessage
import com.project.alumi.core.designsystem.AlumiModalDrawer
import com.project.alumi.core.designsystem.AlumiProgress
import com.project.alumi.core.designsystem.AlumiReadingPalette
import com.project.alumi.core.designsystem.AlumiSurface
import com.project.alumi.core.designsystem.AlumiTabRow
import com.project.alumi.core.designsystem.AlumiTextButton
import com.project.alumi.core.designsystem.AlumiTextField
import com.project.alumi.core.designsystem.AlumiThemeMode
import com.project.alumi.core.designsystem.AlumiThemeTokens
import com.project.alumi.core.designsystem.alumiReadingTextStyle
import com.project.alumi.core.designsystem.highlightColor
import com.project.alumi.core.theme.HighlightStyle
import com.project.alumi.core.theme.ReadingFont
import com.project.alumi.core.theme.ReadingMode
import com.project.alumi.core.ui.AlumiMotion
import com.project.alumi.core.ui.AlumiSpacing
import com.project.alumi.data.database.Bookmark
import com.project.alumi.data.database.Highlight
import com.project.alumi.data.epub.EpubHtmlTheme
import com.project.alumi.data.epub.EpubReaderBridge
import com.project.alumi.data.epub.EpubRenderer
import com.project.alumi.data.epub.EpubResourceResolver
import com.project.alumi.data.epub.EpubWebViewClient
import com.project.alumi.data.epub.ReadingPosition
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.util.Locale

/** Everything the reader can ask its ViewModel to do. */
class ReaderActions(
    val onNavigateBack: () -> Unit,
    val onToggleControls: () -> Unit,
    val onHideControls: () -> Unit,
    val onSelectChapter: (index: Int, atEnd: Boolean) -> Unit,
    val onPositionChanged: (ReadingPosition, page: Int, pageCount: Int) -> Unit,
    val onConsumeJump: (ReaderJump) -> Unit,
    val onOpenTocEntry: (path: String, fragment: String?) -> Unit,
    val onOpenLink: (String) -> Unit,
    val onToggleBookmark: (excerpt: String) -> Unit,
    val onOpenBookmark: (Bookmark) -> Unit,
    val onRemoveBookmark: (Bookmark) -> Unit,
    val onAddHighlight: (chapterPath: String, start: Int, end: Int, text: String) -> Unit,
    val onOpenHighlight: (String) -> Unit,
    val onOpenHighlightInText: (Highlight) -> Unit,
    val onCloseHighlight: () -> Unit,
    val onHighlightStyle: (Highlight, HighlightStyle) -> Unit,
    val onHighlightNote: (Highlight, String) -> Unit,
    val onDeleteHighlight: (Highlight) -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(state: ReaderUiState, actions: ReaderActions) {
    val mode = AlumiThemeTokens.mode
    val palette = AlumiThemeTokens.readingPalette
    val theme = remember(mode, state.font, state.fontSizeSp, state.marginRem, state.readingMode) {
        epubTheme(mode, palette, state)
    }
    var drawerVisible by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        when {
            drawerVisible -> drawerVisible = false
            state.controlsVisible -> actions.onToggleControls()
            else -> actions.onNavigateBack()
        }
    }
    ReaderWindowEffects(immersive = !state.controlsVisible && !drawerVisible && state.activeHighlightId == null)

    // Stable padding: does not change when the bars hide, so pages never reflow on a tap.
    val pageInsets = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout)
    val pageModifier = Modifier
        .fillMaxSize()
        .background(palette.background)
        .windowInsetsPadding(pageInsets)

    when {
        state.isLoading -> Box(pageModifier, contentAlignment = Alignment.Center) {
            AlumiProgress(label = stringResource(R.string.reader_loading))
        }
        state.error != null -> Box(pageModifier) {
            AlumiMessage(
                title = stringResource(R.string.reader_error_title),
                message = stringResource(state.error.messageRes()),
                icon = Icons.Outlined.ErrorOutline,
                action = {
                    AlumiButton(text = stringResource(R.string.reader_back), onClick = actions.onNavigateBack)
                }
            )
        }
        else -> ReaderContent(
            state = state,
            theme = theme,
            palette = palette,
            pageInsets = pageInsets,
            drawerVisible = drawerVisible,
            onDrawerVisibleChange = { drawerVisible = it },
            actions = actions
        )
    }
}

/** Keeps the screen awake while reading and hides the system bars while the page is alone. */
@Composable
private fun ReaderWindowEffects(immersive: Boolean) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    val window = remember(view) { view.context.findActivity()?.window }
    DisposableEffect(window, immersive) {
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersive) {
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

@Composable
private fun ReaderContent(
    state: ReaderUiState,
    theme: EpubHtmlTheme,
    palette: AlumiReadingPalette,
    pageInsets: WindowInsets,
    drawerVisible: Boolean,
    onDrawerVisibleChange: (Boolean) -> Unit,
    actions: ReaderActions
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(
        initialPage = state.currentChapterIndex.coerceIn(0, state.chapters.lastIndex),
        pageCount = { state.chapters.size }
    )
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val webViews = remember { mutableMapOf<Int, ReaderWebView>() }
    val latestState by rememberUpdatedState(state)
    var focusNoteOnOpen by remember { mutableStateOf(false) }
    val highlightLabel = stringResource(R.string.reader_select_highlight)
    val noteLabel = stringResource(R.string.reader_select_note)

    fun reportPosition(view: ReaderWebView, page: Int) {
        if (pagerState.currentPage != page || view.loadedTag == null) return
        val path = latestState.chapters.getOrNull(page)?.resourcePath ?: return
        val (pageIndex, pageCount) = view.pageInfo()
        actions.onPositionChanged(ReadingPosition(path, view.fraction()), pageIndex, pageCount)
    }

    fun applyHighlights(view: ReaderWebView, chapterPath: String) {
        val list = JSONArray()
        latestState.highlights.filter { it.chapterPath == chapterPath }.forEach {
            list.put(
                JSONObject()
                    .put("id", it.id)
                    .put("start", it.startOffset)
                    .put("end", it.endOffset)
                    .put("color", it.color)
            )
        }
        view.evaluateJavascript("window.alumi && alumi.setHighlights($list)", null)
    }

    fun applyJump(view: ReaderWebView, jump: ReaderJump, page: Int) {
        val afterScript = { _: String? -> view.postDelayed({ reportPosition(view, page) }, 50); Unit }
        when {
            jump.highlightId != null ->
                view.evaluateJavascript("alumi.goToHighlight(${JSONObject.quote(jump.highlightId)})", afterScript)
            jump.fragment != null ->
                view.evaluateJavascript("alumi.goToFragment(${JSONObject.quote(jump.fragment)})", afterScript)
            else -> {
                view.goToFraction(jump.fraction ?: 0f)
                reportPosition(view, page)
            }
        }
        actions.onConsumeJump(jump)
    }

    fun captureSelection(view: ReaderWebView, page: Int, withNote: Boolean) {
        val path = latestState.chapters.getOrNull(page)?.resourcePath ?: return
        view.evaluateJavascript("alumi.captureSelection()") { raw ->
            val json = runCatching { JSONTokener(raw).nextValue() as? JSONObject }.getOrNull()
                ?: return@evaluateJavascript
            focusNoteOnOpen = withNote
            actions.onAddHighlight(path, json.optInt("start"), json.optInt("end"), json.optString("text"))
        }
    }

    fun handleTap(xFraction: Float, view: ReaderWebView) {
        val rtl = view.layoutDirection == View.LAYOUT_DIRECTION_RTL
        when {
            latestState.controlsVisible -> actions.onHideControls()
            xFraction < 0.25f -> view.turnPage(forward = rtl)
            xFraction > 0.75f -> view.turnPage(forward = !rtl)
            else -> actions.onToggleControls()
        }
    }

    LaunchedEffect(drawerVisible) {
        if (drawerVisible) drawerState.open() else drawerState.close()
    }
    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.currentValue == DrawerValue.Closed && drawerVisible) onDrawerVisibleChange(false)
    }
    // Chapter changes arrive as jumps: move the pager; the page applies the jump once loaded.
    LaunchedEffect(state.pendingJump) {
        val jump = state.pendingJump ?: return@LaunchedEffect
        if (pagerState.currentPage != jump.chapterIndex) {
            pagerState.animateScrollToPage(jump.chapterIndex)
        }
        val view = webViews[jump.chapterIndex]
        if (view?.loadedTag != null) applyJump(view, jump, jump.chapterIndex)
    }
    LaunchedEffect(state.highlights) {
        webViews.forEach { (page, view) ->
            val path = state.chapters.getOrNull(page)?.resourcePath
            if (path != null && view.loadedTag != null) applyHighlights(view, path)
        }
    }

    AlumiModalDrawer(
        drawerState = drawerState,
        drawerContent = {
            ReaderDrawer(
                state = state,
                onTocEntry = { path, fragment ->
                    onDrawerVisibleChange(false)
                    actions.onOpenTocEntry(path, fragment)
                },
                onBookmark = {
                    onDrawerVisibleChange(false)
                    actions.onOpenBookmark(it)
                },
                onRemoveBookmark = actions.onRemoveBookmark,
                onHighlight = {
                    onDrawerVisibleChange(false)
                    actions.onOpenHighlightInText(it)
                },
                onHighlightDetails = actions.onOpenHighlight
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(pageInsets),
                userScrollEnabled = false,
                beyondViewportPageCount = 0
            ) { page ->
                val chapter = state.chapters[page]
                val rendered = remember(chapter.html, theme, state.bookId) {
                    EpubRenderer.render(state.bookId, chapter, theme)
                }
                val paged = state.readingMode == ReadingMode.Pages
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        ReaderWebView(ctx).apply {
                            // WRAP_CONTENT (the AndroidView default) gives the page a 0px-tall
                            // viewport: columns would collapse into one line per page.
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            // Only Alumi's own script runs: the page's CSP admits it by nonce and
                            // blocks the book's scripts, inline handlers, frames and network.
                            @SuppressLint("SetJavaScriptEnabled")
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = false
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.cacheMode = WebSettings.LOAD_NO_CACHE
                            isVerticalScrollBarEnabled = false
                            isHorizontalScrollBarEnabled = false
                            overScrollMode = View.OVER_SCROLL_NEVER
                            webViews[page] = this
                            onChapterBoundary = { forward ->
                                val target = page + if (forward) 1 else -1
                                if (target in latestState.chapters.indices) {
                                    actions.onSelectChapter(target, !forward)
                                }
                            }
                            onPageChanged = { reportPosition(this, page) }
                            addJavascriptInterface(
                                EpubReaderBridge(
                                    post = { block -> post(block) },
                                    tapHandler = { x -> handleTap(x, this) },
                                    highlightHandler = { id -> actions.onOpenHighlight(id) },
                                    linkHandler = { href -> actions.onOpenLink(href) }
                                ),
                                EpubReaderBridge.NAME
                            )
                            webViewClient = EpubWebViewClient(
                                resourceResolver = EpubResourceResolver(
                                    bookPath = state.bookPath,
                                    bookId = state.bookId,
                                    resourceMimeTypes = state.resourceMimeTypes,
                                    assets = ctx.assets
                                ),
                                onPageFinished = { finished ->
                                    val view = finished as ReaderWebView
                                    val path = latestState.chapters.getOrNull(page)?.resourcePath
                                    if (path != null) applyHighlights(view, path)
                                    // Let fonts and columns settle before choosing the page.
                                    view.postDelayed({
                                        view.loadedTag = view.pendingTag
                                        val jump = latestState.pendingJump?.takeIf { it.chapterIndex == page }
                                        if (jump != null) {
                                            applyJump(view, jump, page)
                                        } else {
                                            val saved = latestState.readingPosition
                                                ?.takeIf { it.chapterPath == path }?.scrollFraction ?: 0f
                                            view.goToFraction(saved)
                                            reportPosition(view, page)
                                        }
                                    }, 200L)
                                }
                            )
                        }
                    },
                    // Each WebView holds a renderer and GPU tiles: free it as soon as its chapter
                    // leaves the screen, or memory runs out and pages stop drawing.
                    onRelease = { view ->
                        webViews.values.remove(view)
                        view.stopLoading()
                        view.destroy()
                    },
                    update = { view ->
                        view.paged = paged
                        view.selectionActions = listOf(
                            ReaderWebView.SelectionAction(highlightLabel) {
                                captureSelection(view, page, withNote = false)
                            },
                            ReaderWebView.SelectionAction(noteLabel) {
                                captureSelection(view, page, withNote = true)
                            }
                        )
                        view.setBackgroundColor(palette.background.toArgb())
                        if (view.pendingTag != rendered) {
                            view.loadedTag = null
                            view.pendingTag = rendered
                            view.loadDataWithBaseURL(rendered.baseUrl, rendered.html, rendered.contentType, "UTF-8", null)
                        }
                    }
                )
            }

            // A small ribbon in the corner, like a ribbon left between real pages.
            if (state.currentBookmark != null && !state.controlsVisible) {
                Icon(
                    imageVector = Icons.Outlined.Bookmark,
                    contentDescription = stringResource(R.string.reader_bookmarked),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(pageInsets.only(WindowInsetsSides.Top + WindowInsetsSides.End))
                        .padding(end = AlumiSpacing.Medium)
                        .size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = state.controlsVisible,
                enter = fadeIn(tween(AlumiMotion.EnterMillis)),
                exit = fadeOut(tween(AlumiMotion.ExitMillis)),
                modifier = Modifier.zIndex(1f)
            ) {
                ReaderControls(
                    state = state,
                    background = palette.background,
                    pageInsets = pageInsets,
                    onNavigateBack = actions.onNavigateBack,
                    onOpenDrawer = { onDrawerVisibleChange(true) },
                    onToggleBookmark = {
                        val view = webViews[pagerState.currentPage]
                        if (view == null || state.currentBookmark != null) {
                            actions.onToggleBookmark("")
                        } else {
                            view.evaluateJavascript("alumi.visibleExcerpt()") { raw ->
                                val text = runCatching { JSONTokener(raw).nextValue() as? String }.getOrNull()
                                actions.onToggleBookmark(text.orEmpty())
                            }
                        }
                    },
                    // The arrows turn pages, like the page edges; chapters are in the contents panel.
                    onPreviousPage = { webViews[pagerState.currentPage]?.turnPage(forward = false) },
                    onNextPage = { webViews[pagerState.currentPage]?.turnPage(forward = true) }
                )
            }
        }
    }

    state.activeHighlight?.let { highlight ->
        HighlightSheet(
            highlight = highlight,
            focusNote = focusNoteOnOpen,
            onStyle = { actions.onHighlightStyle(highlight, it) },
            onSaveNote = { actions.onHighlightNote(highlight, it) },
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText(highlight.selectedText.take(40), highlight.selectedText))
                Toast.makeText(context, R.string.reader_copied, Toast.LENGTH_SHORT).show()
            },
            onDelete = { actions.onDeleteHighlight(highlight) },
            onDismiss = {
                focusNoteOnOpen = false
                actions.onCloseHighlight()
            }
        )
    }
}

@Composable
private fun ReaderControls(
    state: ReaderUiState,
    background: Color,
    pageInsets: WindowInsets,
    onNavigateBack: () -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val barColor = background
    val bookmarked = state.currentBookmark != null
    Column(Modifier.fillMaxSize()) {
        AlumiSurface(color = barColor, shape = RoundedCornerShape(0.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(pageInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(horizontal = AlumiSpacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlumiIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.reader_back),
                    onClick = onNavigateBack
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = AlumiSpacing.Small)
                ) {
                    Text(
                        text = state.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = state.chapterTitle(state.currentChapterPath),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        AlumiSurface(color = barColor, shape = RoundedCornerShape(0.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(pageInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = AlumiSpacing.ExtraSmall, vertical = AlumiSpacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlumiIconButton(
                    icon = Icons.AutoMirrored.Outlined.NavigateBefore,
                    contentDescription = stringResource(R.string.reader_previous_page),
                    onClick = onPreviousPage,
                    enabled = state.currentChapterIndex > 0 || state.pageInChapter > 0
                )
                // Frequent actions sit at the bottom, where the thumb rests (one-handed reach).
                AlumiIconButton(
                    icon = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(
                        if (bookmarked) R.string.reader_bookmark_remove else R.string.reader_bookmark_add
                    ),
                    onClick = onToggleBookmark,
                    tint = if (bookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            R.string.reader_page_position,
                            state.pageInChapter + 1,
                            state.pagesInChapter
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(
                            R.string.reader_chapter_position,
                            state.currentChapterIndex + 1,
                            state.chapters.size
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AlumiIconButton(
                    icon = Icons.AutoMirrored.Outlined.Notes,
                    contentDescription = stringResource(R.string.reader_toc_open),
                    onClick = onOpenDrawer
                )
                AlumiIconButton(
                    icon = Icons.AutoMirrored.Outlined.NavigateNext,
                    contentDescription = stringResource(R.string.reader_next_page),
                    onClick = onNextPage,
                    enabled = state.currentChapterIndex < state.chapters.lastIndex ||
                        state.pageInChapter < state.pagesInChapter - 1
                )
            }
        }
    }
}

@Composable
private fun ReaderDrawer(
    state: ReaderUiState,
    onTocEntry: (path: String, fragment: String?) -> Unit,
    onBookmark: (Bookmark) -> Unit,
    onRemoveBookmark: (Bookmark) -> Unit,
    onHighlight: (Highlight) -> Unit,
    onHighlightDetails: (String) -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf(
        stringResource(R.string.reader_tab_contents),
        stringResource(R.string.reader_tab_bookmarks),
        stringResource(R.string.reader_tab_highlights)
    )
    Column(Modifier.fillMaxSize()) {
        Text(
            text = state.title,
            modifier = Modifier
                .padding(horizontal = AlumiSpacing.Large, vertical = 20.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        AlumiTabRow(titles = titles, selectedIndex = tab, onSelect = { tab = it })
        when (tab) {
            0 -> TableOfContents(state, onTocEntry)
            1 -> BookmarkList(state, onBookmark, onRemoveBookmark)
            else -> HighlightList(state, onHighlight, onHighlightDetails)
        }
    }
}

@Composable
private fun TableOfContents(state: ReaderUiState, onTocEntry: (String, String?) -> Unit) {
    val entries = remember(state.navigation) { state.navigation.flattenedEntries() }
    val currentLabel = stringResource(R.string.reader_toc_current)
    val currentPath = state.currentChapterPath
    val chapterPaths = remember(state.chapters) { state.chapters.map { it.resourcePath }.toSet() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = entries.indexOfFirst { it.entry.targetPath == currentPath }.coerceAtLeast(0)
    )
    if (entries.isEmpty()) {
        EmptyDrawerMessage(stringResource(R.string.reader_toc_empty))
        return
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(entries) { item ->
            val enabled = item.entry.targetPath in chapterPaths
            val isCurrent = enabled && item.entry.targetPath == currentPath
            DrawerRow(
                selected = isCurrent,
                enabled = enabled,
                onClick = { onTocEntry(item.entry.targetPath, item.entry.fragment) },
                modifier = Modifier.semantics {
                    selected = isCurrent
                    if (isCurrent) stateDescription = currentLabel
                },
                startPadding = (16 + item.depth * 16).dp
            ) {
                Text(
                    text = item.entry.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
                        enabled -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun BookmarkList(state: ReaderUiState, onOpen: (Bookmark) -> Unit, onRemove: (Bookmark) -> Unit) {
    if (state.bookmarks.isEmpty()) {
        EmptyDrawerMessage(stringResource(R.string.reader_bookmarks_empty))
        return
    }
    val deleteLabel = stringResource(R.string.reader_delete)
    LazyColumn(Modifier.fillMaxSize()) {
        items(state.bookmarks, key = { it.id }) { bookmark ->
            DrawerRow(onClick = { onOpen(bookmark) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(AlumiSpacing.Medium))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = state.chapterTitle(bookmark.chapterPath),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bookmark.excerpt.ifBlank { "…" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AlumiIconButton(
                        icon = Icons.Outlined.DeleteOutline,
                        contentDescription = deleteLabel,
                        onClick = { onRemove(bookmark) },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightList(state: ReaderUiState, onOpen: (Highlight) -> Unit, onDetails: (String) -> Unit) {
    if (state.highlights.isEmpty()) {
        EmptyDrawerMessage(stringResource(R.string.reader_highlights_empty))
        return
    }
    val mode = AlumiThemeTokens.mode
    val readingFamily = AlumiThemeTokens.fonts.reading(state.font)
    val noteLabel = stringResource(R.string.highlight_note)
    LazyColumn(Modifier.fillMaxSize()) {
        items(state.highlights, key = { it.id }) { highlight ->
            val style = HighlightStyle.fromStorage(highlight.color)
            DrawerRow(onClick = { onOpen(highlight) }) {
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Box(
                        Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(mode.highlightColor(style).copy(alpha = 1f))
                    )
                    Spacer(Modifier.width(AlumiSpacing.Medium))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = state.chapterTitle(highlight.chapterPath),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = highlight.selectedText,
                            style = alumiReadingTextStyle(readingFamily, 15f),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        highlight.note?.let { note ->
                            Spacer(Modifier.height(AlumiSpacing.ExtraSmall))
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    AlumiIconButton(
                        icon = Icons.Outlined.EditNote,
                        contentDescription = noteLabel,
                        onClick = { onDetails(highlight.id) },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    startPadding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AlumiSpacing.Small, vertical = 2.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.Transparent)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(start = startPadding, end = AlumiSpacing.Small, top = 10.dp, bottom = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) { content() }
}

@Composable
private fun EmptyDrawerMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(AlumiSpacing.Large),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun HighlightSheet(
    highlight: Highlight,
    focusNote: Boolean,
    onStyle: (HighlightStyle) -> Unit,
    onSaveNote: (String) -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val mode = AlumiThemeTokens.mode
    var note by rememberSaveable(highlight.id) { mutableStateOf(highlight.note.orEmpty()) }
    val selectedStyle = HighlightStyle.fromStorage(highlight.color)
    val focusRequester = remember { FocusRequester() }
    val noteChanged = note.trim() != highlight.note.orEmpty()
    AlumiBottomSheet(onDismiss = {
        // Closing the sheet keeps what was written: no note is lost to a stray swipe.
        if (noteChanged) onSaveNote(note)
        onDismiss()
    }) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AlumiSpacing.Large)
                .padding(bottom = AlumiSpacing.Large)
        ) {
            Text(
                text = "“${highlight.selectedText.take(280)}”",
                style = alumiReadingTextStyle(AlumiThemeTokens.fonts.literata, 16f),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(AlumiSpacing.Large))
            Row(horizontalArrangement = Arrangement.spacedBy(AlumiSpacing.ExtraSmall)) {
                HighlightStyle.entries.forEach { style ->
                    StyleSwatch(
                        style = style,
                        color = mode.highlightColor(style),
                        selected = style == selectedStyle,
                        onClick = { onStyle(style) }
                    )
                }
            }
            Spacer(Modifier.height(AlumiSpacing.Medium))
            AlumiTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = stringResource(R.string.highlight_note_hint),
                modifier = Modifier.focusRequester(focusRequester)
            )
            Spacer(Modifier.height(AlumiSpacing.Small))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AlumiIconButton(
                    icon = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.reader_copy),
                    onClick = onCopy
                )
                AlumiIconButton(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.reader_delete),
                    onClick = onDelete,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.weight(1f))
                if (noteChanged) {
                    AlumiTextButton(
                        text = stringResource(R.string.highlight_save_note),
                        onClick = { onSaveNote(note) }
                    )
                }
            }
        }
    }
    LaunchedEffect(highlight.id, focusNote) {
        if (focusNote) runCatching { focusRequester.requestFocus() }
    }
}

@Composable
private fun StyleSwatch(style: HighlightStyle, color: Color, selected: Boolean, onClick: () -> Unit) {
    val label = stringResource(style.labelRes())
    val ring = if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (style == HighlightStyle.Underline) MaterialTheme.colorScheme.surface else color.copy(alpha = 1f)
                )
                .border(if (selected) 2.dp else 1.dp, ring, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when {
                style == HighlightStyle.Underline -> Icon(
                    Icons.Outlined.FormatUnderlined,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                selected -> Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ReaderUiState.chapterTitle(path: String?): String {
    val index = chapters.indexOfFirst { it.resourcePath == path }.coerceAtLeast(0)
    val fallback = stringResource(R.string.reader_chapter_fallback, index + 1)
    return navigation.flattenedEntries()
        .firstOrNull { it.entry.targetPath == path }
        ?.entry
        ?.title
        ?.takeIf { it.isNotBlank() }
        ?: fallback
}

private fun HighlightStyle.labelRes(): Int = when (this) {
    HighlightStyle.Yellow -> R.string.highlight_yellow
    HighlightStyle.Green -> R.string.highlight_green
    HighlightStyle.Blue -> R.string.highlight_blue
    HighlightStyle.Pink -> R.string.highlight_pink
    HighlightStyle.Underline -> R.string.highlight_underline
}

private fun ReaderError.messageRes(): Int = when (this) {
    ReaderError.NotFound -> R.string.reader_error_not_found
    ReaderError.Unreadable -> R.string.reader_error_unreadable
    ReaderError.NoChapters -> R.string.reader_error_no_chapters
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun epubTheme(mode: AlumiThemeMode, palette: AlumiReadingPalette, state: ReaderUiState): EpubHtmlTheme {
    val (upright, italic) = when (state.font) {
        ReadingFont.Literata -> AlumiFontFiles.Literata to AlumiFontFiles.LiterataItalic
        ReadingFont.Lora -> AlumiFontFiles.Lora to AlumiFontFiles.LoraItalic
    }
    return EpubHtmlTheme(
        mode = mode,
        background = palette.background.toCssHex(),
        foreground = palette.foreground.toCssHex(),
        secondaryText = palette.secondary.toCssHex(),
        link = palette.link.toCssHex(),
        heading = palette.heading.toCssHex(),
        quoteBackground = palette.quoteBackground.toCssHex(),
        quoteBorder = palette.quoteBorder.toCssHex(),
        fontSizeSp = state.fontSizeSp,
        marginRem = state.marginRem,
        fontFile = upright.substringAfterLast('/'),
        fontItalicFile = italic.substringAfterLast('/'),
        paged = state.readingMode == ReadingMode.Pages,
        highlightColors = HighlightStyle.entries.associate { it.storageKey to mode.highlightColor(it).toCssRgba() }
    )
}

private fun Color.toCssHex(): String = "#%06X".format(toArgb() and 0xFFFFFF)

private fun Color.toCssRgba(): String = String.format(
    Locale.US,
    "rgba(%d, %d, %d, %.2f)",
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt(),
    alpha
)
