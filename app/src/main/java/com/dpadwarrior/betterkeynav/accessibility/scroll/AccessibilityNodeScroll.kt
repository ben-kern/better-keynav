package com.dpadwarrior.betterkeynav.accessibility.scroll

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import com.dpadwarrior.betterkeynav.accessibility.hints.toHintBounds

private val actionIds = mapOf(
    AccessibilityAction.ACTION_SCROLL_UP.id to ScrollAction.UP,
    AccessibilityAction.ACTION_SCROLL_DOWN.id to ScrollAction.DOWN,
    AccessibilityAction.ACTION_SCROLL_LEFT.id to ScrollAction.LEFT,
    AccessibilityAction.ACTION_SCROLL_RIGHT.id to ScrollAction.RIGHT,
    AccessibilityAction.ACTION_SCROLL_FORWARD.id to ScrollAction.FORWARD,
    AccessibilityAction.ACTION_SCROLL_BACKWARD.id to ScrollAction.BACKWARD,
)

fun ScrollAction.accessibilityActionId(): Int = actionIds.entries.first { it.value == this }.key

/** Adapts a real accessibility node for [TallFocusScroll]. */
fun AccessibilityNodeInfo.toScrollNode(): ScrollNode {
    // Sliders and progress bars offer forward/backward too, but those change a value rather
    // than scroll anything.
    val actions = if (rangeInfo != null) {
        emptySet()
    } else {
        actionList.mapNotNullTo(mutableSetOf()) { actionIds[it.id] }
    }
    val collection = collectionInfo
    val orientation = TallFocusScroll.orientationOf(
        className = className?.toString(),
        collectionRows = collection?.rowCount,
        collectionColumns = collection?.columnCount,
        actions = actions,
    )
    // View-based nodes report their full drawing rect as bounds-in-parent - the only
    // unclipped size an accessibility service gets. Compose leaves it empty.
    @Suppress("DEPRECATION")
    val fullHeight = Rect().also(::getBoundsInParent).height().takeIf { it > 0 }
    return ScrollNode(
        bounds = Rect().also(::getBoundsInScreen).toHintBounds(),
        actions = actions,
        orientation = orientation,
        fullHeight = fullHeight,
    )
}
