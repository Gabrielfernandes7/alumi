package com.project.alumi.feature.reader

import android.graphics.Color
import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import kotlin.math.abs
import kotlinx.coroutines.launch
import com.project.alumi.core.designsystem.AlumiThemeMode
import com.project.alumi.data.epub.EpubHtmlTheme
import com.project.alumi.data.epub.EpubHtmlThemeInjector
import com.project.alumi.data.epub.EpubWebViewClient
import com.project.alumi.core.designsystem.AlumiPlaceholder
import com.project.alumi.core.designsystem.AlumiScaffold

@Composable
fun ReaderScreen(state: ReaderUiState) {
    val theme = remember(state.theme, state.fontSizeSp, state.marginRem) {
        state.theme.toEpubTheme(state.fontSizeSp, state.marginRem)
    }
    AlumiScaffold(
        title = state.title.ifBlank { "Reader" },
        containerColor = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(theme.background)),
        topBarContainerColor = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(theme.background)),
        topBarContentColor = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(theme.foreground))
    ) { paddingValues ->
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            state.error != null -> AlumiPlaceholder(
                title = "Could not open book",
                message = state.error,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
            else -> {
                val pagerState = rememberPagerState(pageCount = { state.chapters.size })
                val coroutineScope = rememberCoroutineScope()
                LaunchedEffect(state.chapters) { pagerState.scrollToPage(0) }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    verticalArrangement = Arrangement.Top
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f),
                        userScrollEnabled = false
                    ) { page ->
                        val chapter = state.chapters[page]
                        val webViewContentType = EpubWebViewClient.webViewMimeType(chapter.mediaType)
                        val renderedHtml = remember(chapter.html, theme) {
                            EpubHtmlThemeInjector.inject(chapter.html, theme)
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
                                    setOnTouchListener(
                                        ReaderPageTouchListener { forward ->
                                            val targetPage = if (forward) page + 1 else page - 1
                                            if (targetPage in state.chapters.indices) {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(targetPage)
                                                }
                                            }
                                        }
                                    )
                                    setBackgroundColor(Color.parseColor(theme.background))
                                    webViewClient = EpubWebViewClient(
                                        bookPath = state.bookPath,
                                        bookId = state.bookId,
                                        resourceMimeTypes = state.resourceMimeTypes
                                    )
                                    loadDataWithBaseURL(
                                        EpubWebViewClient.baseUrl(state.bookId, chapter.resourcePath),
                                        renderedHtml,
                                        webViewContentType,
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            update = { webView ->
                                webView.loadDataWithBaseURL(
                                    EpubWebViewClient.baseUrl(state.bookId, chapter.resourcePath),
                                    renderedHtml,
                                    webViewContentType,
                                    "UTF-8",
                                    null
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private class ReaderPageTouchListener(
    private val onChapterBoundary: (forward: Boolean) -> Unit
) : View.OnTouchListener {
    private var downX = 0f
    private var downY = 0f
    private var pageTurnStarted = false

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                pageTurnStarted = false
                view.parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.x - downX
                val deltaY = event.y - downY
                if (!pageTurnStarted && abs(deltaX) > 48f && abs(deltaX) > abs(deltaY)) {
                    pageTurnStarted = true
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                    turnPage(view, deltaX)
                    return true
                }
                if (!pageTurnStarted && abs(deltaY) > 48f && abs(deltaY) > abs(deltaX)) {
                    pageTurnStarted = true
                    return true
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                pageTurnStarted = false
                view.parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return true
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
        ValueAnimator.ofInt(webView.scrollY, targetY).apply {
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
