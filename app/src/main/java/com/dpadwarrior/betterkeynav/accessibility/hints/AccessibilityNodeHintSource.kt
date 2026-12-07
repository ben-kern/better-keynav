package com.dpadwarrior.betterkeynav.accessibility.hints

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/** Adapts the real accessibility tree for [HintTargetCollector]. */
object AccessibilityNodeHintSource : HintNodeSource<AccessibilityNodeInfo> {
    override fun children(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> =
        (0 until node.childCount).mapNotNull { node.getChild(it) }

    override fun isFocusable(node: AccessibilityNodeInfo) = node.isFocusable
    override fun isClickable(node: AccessibilityNodeInfo) = node.isClickable
    override fun isVisibleToUser(node: AccessibilityNodeInfo) = node.isVisibleToUser

    override fun bounds(node: AccessibilityNodeInfo): HintBounds =
        Rect().also(node::getBoundsInScreen).toHintBounds()
}

fun Rect.toHintBounds() = HintBounds(left, top, right, bottom)

fun HintBounds.toRect() = Rect(left, top, right, bottom)
