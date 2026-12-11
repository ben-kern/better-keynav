package com.dpadwarrior.betterkeynav.views.main.settings

import com.dpadwarrior.betterkeynav.keypad.KeyBindingTarget

/**
 * Finds keys bound to more than one action. Pure, so the ViewModel, the rows and the binding
 * dialog all share one definition of what a conflict is.
 */
object KeyConflicts {

    /**
     * Every target other than [except] that [keyCode] is bound to and that would clash with
     * [except], in [KeyBindingTarget] order.
     *
     * Touch lock never clashes: it only acts on a long press, and the service replays a short
     * press through the normal pipeline (AccessibilityService.replayShortPress), so e.g. Quick
     * Jump and Touch lock on the same key both work.
     */
    fun ownersOf(
        keyCode: Int,
        bindings: Map<KeyBindingTarget, Int?>,
        except: KeyBindingTarget? = null
    ): List<KeyBindingTarget> {
        if (except == KeyBindingTarget.TOUCH_LOCK) return emptyList()
        return KeyBindingTarget.entries.filter {
            it != except && it != KeyBindingTarget.TOUCH_LOCK && bindings[it] == keyCode
        }
    }

    /** Each target whose key is also bound elsewhere, mapped to the first of those other targets. */
    fun find(bindings: Map<KeyBindingTarget, Int?>): Map<KeyBindingTarget, KeyBindingTarget> =
        KeyBindingTarget.entries.mapNotNull { target ->
            val keyCode = bindings[target] ?: return@mapNotNull null
            ownersOf(keyCode, bindings, except = target).firstOrNull()?.let { target to it }
        }.toMap()
}
