package com.dpadwarrior.betterkeynav.accessibility.appconfigs

import android.view.accessibility.AccessibilityNodeInfo

abstract class AppAccessibilityConfig {

    enum class ElementType { FIRST, LAST }

    abstract val packageName: String

    open fun getElementOverride(
        elementType: ElementType,
        rootNode: AccessibilityNodeInfo?
    ): AccessibilityNodeInfo? = null
}
