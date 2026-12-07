package com.dpadwarrior.betterkeynav.accessibility.scroll

import com.dpadwarrior.betterkeynav.accessibility.hints.HintBounds

/** The vertical d-pad direction being pressed. */
enum class VerticalDirection { UP, DOWN }

/** The accessibility scroll actions a node offers, mirrored framework-free. */
enum class ScrollAction { UP, DOWN, LEFT, RIGHT, FORWARD, BACKWARD }

enum class ScrollOrientation { VERTICAL, HORIZONTAL, UNKNOWN }

/**
 * A node as far as scrolling is concerned. [bounds] are its visible (clipped) screen bounds.
 * [fullHeight] is its unclipped height when the toolkit reports it (View-based nodes report
 * their full size as bounds-in-parent; Compose leaves it empty), else null.
 */
data class ScrollNode(
    val bounds: HintBounds,
    val actions: Set<ScrollAction>,
    val orientation: ScrollOrientation,
    val fullHeight: Int? = null,
)

sealed interface TallFocusScrollDecision {
    /** The focused node scrolls its own content: perform [action] on it. */
    data class ScrollFocused(val action: ScrollAction) : TallFocusScrollDecision

    /** The focused node is cut off by its container: perform [action] on the container. */
    data class ScrollContainer(val action: ScrollAction) : TallFocusScrollDecision

    /** Nothing to reveal - let the key move focus as usual. */
    data object PassThrough : TallFocusScrollDecision
}

/**
 * Decides whether a vertical d-pad press should scroll more of the focused element into view
 * instead of moving focus past it. Framework-free so it runs in plain JVM tests; the service
 * adapts AccessibilityNodeInfo into [ScrollNode]s.
 */
object TallFocusScroll {

    private val horizontalClassNames = setOf(
        "android.widget.HorizontalScrollView",
        "androidx.viewpager.widget.ViewPager",
        "androidx.viewpager2.widget.ViewPager2",
        "android.support.v4.view.ViewPager",
    )

    private val verticalClassNames = setOf(
        "android.widget.ScrollView",
        "androidx.core.widget.NestedScrollView",
        "android.widget.ListView",
        "android.widget.GridView",
    )

    /**
     * Best guess at which way a scrollable node scrolls. A collection with one row and several
     * (or an unknown number of) columns is a horizontal row/carousel - that's how RecyclerView
     * and LazyRow describe themselves; one column and many rows is a vertical list. Offering
     * only left/right directional actions also marks it horizontal.
     */
    fun orientationOf(
        className: String?,
        collectionRows: Int?,
        collectionColumns: Int?,
        actions: Set<ScrollAction>,
    ): ScrollOrientation {
        if (className in horizontalClassNames) return ScrollOrientation.HORIZONTAL
        if (collectionRows != null && collectionColumns != null) {
            if (collectionRows == 1 && collectionColumns != 1) return ScrollOrientation.HORIZONTAL
            if (collectionColumns == 1 && collectionRows != 1) return ScrollOrientation.VERTICAL
        }
        val vertical = ScrollAction.UP in actions || ScrollAction.DOWN in actions
        val horizontal = ScrollAction.LEFT in actions || ScrollAction.RIGHT in actions
        if (horizontal && !vertical) return ScrollOrientation.HORIZONTAL
        if (vertical && !horizontal) return ScrollOrientation.VERTICAL
        if (className in verticalClassNames) return ScrollOrientation.VERTICAL
        return ScrollOrientation.UNKNOWN
    }

    /**
     * The action that scrolls [node] in [direction], or null if it can't. The directional
     * action is preferred; the forward/backward fallback is only trusted when the node isn't
     * horizontal - or, with [requireVertical], only when it's known to be vertical - so a
     * carousel is never scrolled sideways by an up/down press.
     */
    fun scrollActionFor(
        node: ScrollNode,
        direction: VerticalDirection,
        requireVertical: Boolean = false,
    ): ScrollAction? {
        val (directional, fallback) = when (direction) {
            VerticalDirection.DOWN -> ScrollAction.DOWN to ScrollAction.FORWARD
            VerticalDirection.UP -> ScrollAction.UP to ScrollAction.BACKWARD
        }
        if (directional in node.actions) return directional
        if (fallback !in node.actions) return null
        val fallbackAllowed = if (requireVertical) {
            node.orientation == ScrollOrientation.VERTICAL
        } else {
            node.orientation != ScrollOrientation.HORIZONTAL
        }
        return fallback.takeIf { fallbackAllowed }
    }

    /**
     * @param focused the focused node.
     * @param container the nearest ancestor of [focused] that can scroll in [direction]
     *   (see [scrollActionFor]), or null if there is none.
     * @param edgeTolerancePx how close (px) the focused node's visible edge must be to the
     *   container's to count as cut off by it.
     */
    fun decide(
        direction: VerticalDirection,
        focused: ScrollNode,
        container: ScrollNode?,
        edgeTolerancePx: Int,
    ): TallFocusScrollDecision {
        // Elements that scroll by themselves (a scrolling text block, a focused list) do so
        // first. Only a known-vertical node may use forward/backward here: sliders and pickers
        // also offer those, and an up/down press must not nudge a horizontal slider.
        scrollActionFor(focused, direction, requireVertical = true)?.let {
            return TallFocusScrollDecision.ScrollFocused(it)
        }

        if (container == null) return TallFocusScrollDecision.PassThrough
        val action = scrollActionFor(container, direction)
            ?: return TallFocusScrollDecision.PassThrough

        val f = focused.bounds
        val c = container.bounds
        if (f.isEmpty || c.isEmpty || f.bottom <= c.top || f.top >= c.bottom) {
            return TallFocusScrollDecision.PassThrough
        }

        val topFlush = f.top <= c.top + edgeTolerancePx
        val bottomFlush = f.bottom >= c.bottom - edgeTolerancePx
        val leadingFlush = if (direction == VerticalDirection.DOWN) bottomFlush else topFlush
        val trailingFlush = if (direction == VerticalDirection.DOWN) topFlush else bottomFlush

        // Bounds are clipped to what's visible, so "cut off" is inferred from the visible edge
        // sitting on the container's edge. That alone also matches a short element that was
        // just scrolled flush with the edge (bring-into-view does exactly that), so it needs a
        // second signal: the unclipped height when the toolkit reports it, otherwise the
        // element filling the container from edge to edge - which is where bring-into-view
        // leaves an element taller than the viewport.
        val fullHeight = focused.fullHeight
        val cutOff = leadingFlush && if (fullHeight != null && fullHeight > 0) {
            fullHeight > f.bottom - f.top + edgeTolerancePx
        } else {
            trailingFlush
        }
        return if (cutOff) {
            TallFocusScrollDecision.ScrollContainer(action)
        } else {
            TallFocusScrollDecision.PassThrough
        }
    }
}
