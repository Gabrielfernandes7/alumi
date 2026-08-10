package com.project.alumi.feature.reader

import android.view.MotionEvent
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.saveable.rememberSaveable
import com.project.alumi.core.designsystem.AlumiThemeMode
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.data.epub.EpubHtmlTheme
import com.project.alumi.data.epub.EpubNavigation
import com.project.alumi.data.epub.EpubRenderer
import com.project.alumi.data.epub.EpubResourceResolver
import com.project.alumi.data.epub.RenderedEpubChapter
import com.project.alumi.data.epub.EpubTocEntry
import com.project.alumi.data.epub.EpubWebViewClient
import com.project.alumi.data.epub.ReadingPosition
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun ReaderScreen(
    state: ReaderUiState,
    onNavigateBack: () -> Unit,
    onToggleControls: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onPositionChanged: (ReadingPosition) -> Unit
) {
    val theme = remember(state.theme, state.fontSizeSp, state.marginRem) {
        state.theme.toEpubTheme(state.fontSizeSp, state.marginRem)
    }
    val backgroundColor = remember(theme.background) { Color(android.graphics.Color.parseColor(theme.background)) }
    var tocVisible by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        when {
            tocVisible -> tocVisible = false
            state.controlsVisible -> onToggleControls()
            else -> onNavigateBack()
        }
    }

    when {
        state.isLoading -> Box(
            modifier = Modifier.fillMaxSize().padding(WindowInsets.safeDrawing.asPaddingValues()),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }
        state.error != null -> AlumiPlaceholder(
            title = "Could not open book",
            message = state.error,
            modifier = Modifier.fillMaxSize().padding(WindowInsets.safeDrawing.asPaddingValues())
        )
        state.chapters.isEmpty() -> AlumiPlaceholder(
            title = "Could not open book",
            message = "This EPUB has no readable chapters.",
            modifier = Modifier.fillMaxSize().padding(WindowInsets.safeDrawing.asPaddingValues())
        )
        else -> {
            val pagerState = rememberPagerState(
                initialPage = state.currentChapterIndex.coerceIn(0, state.chapters.lastIndex),
                pageCount = { state.chapters.size }
            )
            val coroutineScope = rememberCoroutineScope()
            val drawerState = rememberDrawerState(DrawerValue.Closed)

            LaunchedEffect(tocVisible) {
                if (tocVisible) drawerState.open() else drawerState.close()
            }

            LaunchedEffect(state.currentChapterIndex, state.chapters.size) {
                if (state.currentChapterIndex in state.chapters.indices &&
                    pagerState.currentPage != state.currentChapterIndex
                ) {
                    pagerState.animateScrollToPage(state.currentChapterIndex)
                }
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ReaderTableOfContents(
                        navigation = state.navigation,
                        chapters = state.chapters.map { it.resourcePath },
                        currentChapterIndex = state.currentChapterIndex,
                        onSelectChapter = { index ->
                            tocVisible = false
                            onSelectChapter(index)
                        }
                    )
                }
            ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = false
                ) { page ->
                    val chapter = state.chapters[page]
                    val initialPosition = state.readingPosition
                        ?.takeIf { it.chapterPath == chapter.resourcePath }
                    val rendered = remember(chapter.html, theme, state.bookId) {
                        EpubRenderer.render(state.bookId, chapter, theme)
                    }
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = false
                                settings.domStorageEnabled = false
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                                isVerticalScrollBarEnabled = false
                                isHorizontalScrollBarEnabled = false
                                overScrollMode = WebView.OVER_SCROLL_NEVER
                                val touchListener = ReaderPageTouchListener(
                                    onCenterTap = onToggleControls,
                                    onOpenToc = { tocVisible = true },
                                    onNavigateBack = onNavigateBack,
                                    onChapterBoundary = { forward ->
                                        val targetPage = if (forward) page + 1 else page - 1
                                        if (targetPage in state.chapters.indices) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(targetPage)
                                                onSelectChapter(targetPage)
                                            }
                                        }
                                    }
                                )
                                setOnScrollChangeListener { view, _, _, _, _ ->
                                    if (pagerState.currentPage != page) return@setOnScrollChangeListener
                                    val changedWebView = view as? WebView ?: return@setOnScrollChangeListener
                                    onPositionChanged(
                                        ReadingPosition(
                                            chapterPath = chapter.resourcePath,
                                            scrollFraction = EpubRenderer.scrollFraction(changedWebView)
                                        )
                                    )
                                }
                                setBackgroundColor(android.graphics.Color.parseColor(theme.background))
                                webViewClient = EpubWebViewClient(
                                    resourceResolver = EpubResourceResolver(
                                        bookPath = state.bookPath,
                                        bookId = state.bookId,
                                        resourceMimeTypes = state.resourceMimeTypes
                                    ),
                                    onPageFinished = { finishedView ->
                                        EpubRenderer.restoreScrollFraction(
                                            finishedView,
                                            initialPosition?.scrollFraction ?: 0f
                                        )
                                    }
                                )
                                loadChapter(
                                    webView = this,
                                    rendered = rendered,
                                    controlsVisible = state.controlsVisible,
                                    fallbackTouchListener = touchListener
                                )
                            }
                        },
                        update = { webView ->
                            loadChapter(
                                webView = webView,
                                rendered = rendered,
                                controlsVisible = state.controlsVisible,
                                fallbackTouchListener = ReaderPageTouchListener(
                                    onCenterTap = onToggleControls,
                                    onOpenToc = { tocVisible = true },
                                    onNavigateBack = onNavigateBack,
                                    onChapterBoundary = { forward ->
                                        val targetPage = if (forward) page + 1 else page - 1
                                        if (targetPage in state.chapters.indices) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(targetPage)
                                                onSelectChapter(targetPage)
                                            }
                                        }
                                    }
                                )
                            )
                        }
                    )
                }

                if (state.controlsVisible) {
                    ReaderControls(
                        state = state,
                        backgroundColor = backgroundColor,
                        onNavigateBack = onNavigateBack,
                        onToggleToc = { tocVisible = true },
                        modifier = Modifier.zIndex(1f)
                    )
                }
            }

        }
    }
}

}

@Composable
private fun ReaderControls(
    state: ReaderUiState,
    backgroundColor: Color,
    onNavigateBack: () -> Unit,
    onToggleToc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chapterLabel = state.currentChapterLabel()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Surface(color = backgroundColor.copy(alpha = 0.96f), tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.semantics { contentDescription = "Back to library" }
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                }
                Text(
                    text = state.title,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(
                    onClick = onToggleToc,
                    modifier = Modifier.semantics { contentDescription = "Open table of contents" }
                ) {
                    Icon(Icons.AutoMirrored.Outlined.List, contentDescription = null)
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Surface(color = backgroundColor.copy(alpha = 0.96f), tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(chapterLabel, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${state.currentChapterIndex + 1} / ${state.chapters.size}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderTableOfContents(
    navigation: EpubNavigation,
    chapters: List<String>,
    currentChapterIndex: Int,
    onSelectChapter: (Int) -> Unit
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(WindowInsets.safeDrawing.asPaddingValues())
        ) {
            Text(
                text = "Table of contents",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                style = MaterialTheme.typography.titleLarge
            )
        val entries = navigation.flattenedEntries()
        if (entries.isEmpty()) {
            Text(
                text = "This book has no table of contents.",
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(entries) { _, item ->
                    val chapterIndex = chapters.indexOf(item.entry.targetPath)
                    TextButton(
                        onClick = {
                            if (chapterIndex >= 0) {
                                onSelectChapter(chapterIndex)
                            }
                        },
                        enabled = chapterIndex >= 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (16 + item.depth * 20).dp, end = 12.dp)
                            .semantics {
                                contentDescription = "Chapter ${item.entry.title}"
                            }
                    ) {
                        Text(
                            text = item.entry.title,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = if (chapterIndex == currentChapterIndex) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
        }
    }
}

private fun ReaderUiState.currentChapterLabel(): String {
    val path = chapters.getOrNull(currentChapterIndex)?.resourcePath ?: return "Reading"
    return navigation.flattenedEntries()
        .firstOrNull { it.entry.targetPath == path }
        ?.entry
        ?.title
        ?.takeIf { it.isNotBlank() }
        ?: "Chapter ${currentChapterIndex + 1}"
}

private data class LoadedChapter(
    val rendered: RenderedEpubChapter,
    val touchListener: ReaderPageTouchListener
)

private fun loadChapter(
    webView: WebView,
    rendered: RenderedEpubChapter,
    controlsVisible: Boolean,
    fallbackTouchListener: ReaderPageTouchListener
) {
    val loadedChapter = webView.tag as? LoadedChapter
    val touchListener = loadedChapter?.touchListener ?: fallbackTouchListener
    touchListener.controlsVisible = controlsVisible
    webView.setOnTouchListener(touchListener)
    if (loadedChapter?.rendered == rendered) return
    webView.loadDataWithBaseURL(
        rendered.baseUrl,
        rendered.html,
        rendered.contentType,
        "UTF-8",
        null
    )
    webView.tag = LoadedChapter(rendered, touchListener)
}

private class ReaderPageTouchListener(
    private val onCenterTap: () -> Unit,
    private val onOpenToc: () -> Unit,
    private val onNavigateBack: () -> Unit,
    private val onChapterBoundary: (forward: Boolean) -> Unit
) : View.OnTouchListener {
    var controlsVisible: Boolean = false
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var pageTurnStarted = false

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                moved = false
                pageTurnStarted = false
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.x - downX
                val deltaY = event.y - downY
                if (!pageTurnStarted && abs(deltaX) > 48f && abs(deltaX) > abs(deltaY)) {
                    moved = true
                    pageTurnStarted = true
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                    turnPage(view, deltaX)
                    return true
                }
                if (abs(deltaX) > 16f || abs(deltaY) > 16f) moved = true
                return false
            }
            MotionEvent.ACTION_UP -> {
                val wasPageTurn = pageTurnStarted
                if (controlsVisible && !moved && event.y < 260f) {
                    when {
                        event.x < view.width * 0.2f -> onNavigateBack()
                        event.x > view.width * 0.8f -> onOpenToc()
                    }
                    pageTurnStarted = false
                    view.parent?.requestDisallowInterceptTouchEvent(false)
                    return true
                }
                if (!moved && !wasPageTurn && event.x in (view.width * 0.25f)..(view.width * 0.75f)) {
                    onCenterTap()
                }
                pageTurnStarted = false
                view.parent?.requestDisallowInterceptTouchEvent(false)
                return wasPageTurn
            }
            MotionEvent.ACTION_CANCEL -> {
                pageTurnStarted = false
                view.parent?.requestDisallowInterceptTouchEvent(false)
                return false
            }
        }
        return false
    }

    private fun turnPage(view: View, deltaX: Float) {
        val webView = view as? WebView ?: return
        val pageHeight = view.height.coerceAtLeast(1)
        val targetY = if (deltaX < 0 && webView.canScrollVertically(1)) {
            (webView.scrollY + pageHeight).coerceAtLeast(0)
        } else if (deltaX > 0 && webView.canScrollVertically(-1)) {
            (webView.scrollY - pageHeight).coerceAtLeast(0)
        } else {
            onChapterBoundary(deltaX < 0)
            return
        }
        android.animation.ValueAnimator.ofInt(webView.scrollY, targetY).apply {
            duration = 220L
            addUpdateListener { animation ->
                webView.scrollTo(0, animation.animatedValue as Int)
            }
            start()
        }
    }
}

private fun AlumiThemeMode.toEpubTheme(fontSizeSp: Float, marginRem: Float): EpubHtmlTheme = when (this) {
    AlumiThemeMode.Light -> EpubHtmlTheme(
        mode = this,
        background = "#FFF8EE",
        foreground = "#2F2F2F",
        secondaryText = "#6F6256",
        link = "#8A5A00",
        heading = "#3F2A16",
        quoteBackground = "#F3E8D6",
        quoteBorder = "#C49A59",
        fontSizeSp = fontSizeSp,
        marginRem = marginRem
    )
    AlumiThemeMode.Dark -> EpubHtmlTheme(
        mode = this,
        background = "#221E1A",
        foreground = "#F8EBD8",
        secondaryText = "#D8C6AD",
        link = "#F2BE4D",
        heading = "#FFE5AE",
        quoteBackground = "#2A241E",
        quoteBorder = "#9E8A70",
        fontSizeSp = fontSizeSp,
        marginRem = marginRem
    )
    AlumiThemeMode.Sepia -> EpubHtmlTheme(
        mode = this,
        background = "#F2E2C2",
        foreground = "#4B3822",
        secondaryText = "#705A3E",
        link = "#7F5410",
        heading = "#3F2D18",
        quoteBackground = "#E8D1A5",
        quoteBorder = "#A68D63",
        fontSizeSp = fontSizeSp,
        marginRem = marginRem
    )
}
