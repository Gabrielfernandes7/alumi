package com.project.alumi.feature.reader

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.webkit.WebView
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * A book page. In paged mode the chapter is laid out as screen-wide CSS columns and this view
 * moves one full width per page, so a page always starts and ends on whole lines.
 */
@SuppressLint("ViewConstructor")
class ReaderWebView(context: Context) : WebView(context) {
    data class SelectionAction(val title: String, val onClick: () -> Unit)

    var paged: Boolean = true
    var selectionActions: List<SelectionAction> = emptyList()
    var onChapterBoundary: (forward: Boolean) -> Unit = {}
    var onPageChanged: () -> Unit = {}

    /** The rendered chapter being loaded, and the one shown once loading and layout are done. */
    var pendingTag: Any? = null
    var loadedTag: Any? = null

    private val density = resources.displayMetrics.density
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val swipeThreshold = 40f * density
    private val pageOverlap = 40f * density
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var swiping = false
    private var selecting = false
    private var animator: ValueAnimator? = null
    /** Page a running turn is heading to: quick taps count from there, not from mid-animation. */
    private var targetPage: Int? = null
    private var lastFraction = 0f

    /** Page in the chapter (0-based) and number of pages. */
    fun pageInfo(): Pair<Int, Int> = if (paged) {
        val width = width.coerceAtLeast(1)
        val count = (computeHorizontalScrollRange().toFloat() / width).roundToInt().coerceAtLeast(1)
        (scrollX.toFloat() / width).roundToInt().coerceIn(0, count - 1) to count
    } else {
        val height = height.coerceAtLeast(1)
        val count = ceil(computeVerticalScrollRange().toFloat() / height).toInt().coerceAtLeast(1)
        val max = (computeVerticalScrollRange() - height).coerceAtLeast(0)
        val page = if (max == 0) 0 else ((scrollY.toFloat() / max) * (count - 1)).roundToInt()
        page to count
    }

    /** Position in the chapter, 0 (start) to 1 (end). */
    fun fraction(): Float = if (paged) {
        val (page, count) = pageInfo()
        if (count <= 1) 0f else page.toFloat() / (count - 1)
    } else {
        val max = (computeVerticalScrollRange() - height).coerceAtLeast(0)
        if (max == 0) 0f else (scrollY.toFloat() / max).coerceIn(0f, 1f)
    }

    fun goToFraction(fraction: Float) {
        animator?.cancel()
        val safe = fraction.coerceIn(0f, 1f)
        if (paged) {
            val (_, count) = pageInfo()
            val page = (safe * (count - 1)).roundToInt()
            scrollTo(page * width, 0)
        } else {
            val max = (computeVerticalScrollRange() - height).coerceAtLeast(0)
            scrollTo(0, (max * safe).roundToInt())
        }
        lastFraction = safe
    }

    /** Moves one page; at the chapter's first or last page it hands over to the next chapter. */
    fun turnPage(forward: Boolean) {
        if (paged) {
            val (current, count) = pageInfo()
            val page = targetPage?.takeIf { animator?.isRunning == true } ?: current
            animator?.cancel()
            val target = page + if (forward) 1 else -1
            if (target !in 0 until count) {
                targetPage = null
                scrollTo(page * width, 0)
                onChapterBoundary(forward)
                return
            }
            targetPage = target
            animateScroll(scrollX, target * width, horizontal = true)
        } else {
            animator?.cancel()
            val step = (height - pageOverlap).coerceAtLeast(height / 2f).toInt()
            val canMove = canScrollVertically(if (forward) 1 else -1)
            if (!canMove) {
                onChapterBoundary(forward)
                return
            }
            val max = (computeVerticalScrollRange() - height).coerceAtLeast(0)
            val target = (scrollY + if (forward) step else -step).coerceIn(0, max)
            animateScroll(scrollY, target, horizontal = false)
        }
    }

    private fun animateScroll(from: Int, to: Int, horizontal: Boolean) {
        animator = ValueAnimator.ofInt(from, to).apply {
            duration = 200L
            addUpdateListener {
                val value = it.animatedValue as Int
                if (horizontal) scrollTo(value, 0) else scrollTo(0, value)
            }
            start()
        }
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        // During a page-turn animation only the final frame counts.
        val animating = animator?.let { it.isRunning && it.animatedFraction < 1f } == true
        if (!animating) {
            lastFraction = fraction()
            onPageChanged()
        }
    }

    /** Rotation or a split screen reflows the columns: stay on the same place in the text. */
    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (ow != 0 && (w != ow || h != oh)) {
            val keep = lastFraction
            postDelayed({ goToFraction(keep) }, 250L)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (selecting) return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                moved = false
                swiping = false
                return super.onTouchEvent(event)
            }
            MotionEvent.ACTION_MOVE -> {
                if (swiping) return true
                val dx = event.x - downX
                val dy = event.y - downY
                if (abs(dx) > swipeThreshold && abs(dx) > abs(dy) * 1.2f) {
                    swiping = true
                    cancelInner(event)
                    turnPage(forward = (dx < 0) != isRtl())
                    return true
                }
                if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                    if (paged && !moved) cancelInner(event)
                    moved = true
                }
                // Paged chapters never scroll by dragging: only whole pages move.
                return if (paged && moved) true else super.onTouchEvent(event)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (paged && moved && !swiping) snapToPage()
                if (swiping || (paged && moved)) return true
                return super.onTouchEvent(event)
            }
        }
        return super.onTouchEvent(event)
    }

    private fun snapToPage() {
        val w = width.coerceAtLeast(1)
        scrollTo((scrollX.toFloat() / w).roundToInt() * w, 0)
    }

    private fun cancelInner(event: MotionEvent) {
        val cancel = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
        super.onTouchEvent(cancel)
        cancel.recycle()
    }

    private fun isRtl() = layoutDirection == View.LAYOUT_DIRECTION_RTL

    override fun startActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? =
        super.startActionMode(callback?.let(::withBookActions), type)

    override fun startActionMode(callback: ActionMode.Callback?): ActionMode? =
        super.startActionMode(callback?.let(::withBookActions))

    /** Adds Alumi's actions (highlight, note) in front of the system's Copy and Share. */
    private fun withBookActions(inner: ActionMode.Callback): ActionMode.Callback =
        object : ActionMode.Callback2() {
            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                selecting = true
                val created = inner.onCreateActionMode(mode, menu)
                selectionActions.forEachIndexed { index, action ->
                    menu.add(Menu.NONE, MenuIdBase + index, index, action.title)
                        .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
                }
                return created
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu) =
                inner.onPrepareActionMode(mode, menu)

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                val action = selectionActions.getOrNull(item.itemId - MenuIdBase)
                    ?: return inner.onActionItemClicked(mode, item)
                action.onClick()
                return true
            }

            override fun onDestroyActionMode(mode: ActionMode) {
                selecting = false
                inner.onDestroyActionMode(mode)
            }

            override fun onGetContentRect(mode: ActionMode, view: View, outRect: Rect) {
                if (inner is ActionMode.Callback2) {
                    inner.onGetContentRect(mode, view, outRect)
                } else {
                    super.onGetContentRect(mode, view, outRect)
                }
            }
        }

    private companion object {
        const val MenuIdBase = 0x4A100
    }
}
