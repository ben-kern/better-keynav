package com.dpadwarrior.betterkeynav.views.main.settings

import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.accessibility.hints.ClickModifier

/**
 * Finds keys bound to more than one action. Pure, so the ViewModel, the rows and the binding
 * dialog all share one definition of what a conflict is.
 */
object KeyConflicts {

    /** Every target other than [except] that [keyCode] is bound to, in [KeyBindingTarget] order. */
    fun ownersOf(
        keyCode: Int,
        bindings: Map<KeyBindingTarget, Int?>,
        except: KeyBindingTarget? = null
    ): List<KeyBindingTarget> =
        KeyBindingTarget.entries.filter { it != except && bindings[it] == keyCode }

    /** Each target whose key is also bound elsewhere, mapped to the first of those other targets. */
    fun find(bindings: Map<KeyBindingTarget, Int?>): Map<KeyBindingTarget, KeyBindingTarget> =
        KeyBindingTarget.entries.mapNotNull { target ->
            val keyCode = bindings[target] ?: return@mapNotNull null
            ownersOf(keyCode, bindings, except = target).firstOrNull()?.let { target to it }
        }.toMap()

    /**
     * True when the click modifier is a key that also types digits on many hardware keyboards
     * (Alt), while hints are Numbers - so every hint pick would click. See
     * [ClickModifier.conflictsWithNumberHints].
     */
    fun clickModifierTypesDigits(clickModifierKeyCode: Int?, hintStyle: QuickJumpHintStyle): Boolean =
        hintStyle == QuickJumpHintStyle.NUMBERS && ClickModifier.conflictsWithNumberHints(clickModifierKeyCode)
}
