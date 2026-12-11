package com.dpadwarrior.betterkeynav.accessibility.hints

import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.keypad.SidephoneKeypad

/**
 * The characters available as Quick Jump hint labels, in label order. Kept framework-free (the
 * key -> character lookup is injected) so it runs in plain JVM tests.
 */
object HintAlphabet {

    fun base(style: QuickJumpHintStyle, keypad: SidephoneKeypad? = null): List<Char> = when (style) {
        QuickJumpHintStyle.NUMBERS -> ('0'..'9').toList()
        QuickJumpHintStyle.LETTERS -> ('A'..'Z').toList()
        QuickJumpHintStyle.SIDEPHONE -> keypad?.hintChars.orEmpty()
    }

    /**
     * The [style]'s base alphabet minus every character that one of [excludedKeyCodes] types
     * with no modifier held, as reported by [charForKeyCode] (null when the key types nothing).
     *
     * Used to drop characters whose physical key already means something during a hint session:
     * keys remapped to d-pad functions (left/right page through hints, so they can't also select
     * one) and a non-meta click modifier key. A key that only reaches a hint character through a
     * modifier chord (e.g. Alt+W -> "1" on Alt-chord number rows) stays usable, since its plain
     * press types something else.
     */
    fun build(
        style: QuickJumpHintStyle,
        excludedKeyCodes: Collection<Int>,
        charForKeyCode: (Int) -> Char?,
        keypad: SidephoneKeypad? = null,
    ): List<Char> {
        val excludedChars = excludedKeyCodes.mapNotNullTo(HashSet()) { charForKeyCode(it)?.uppercaseChar() }
        return base(style, keypad).filterNot { it in excludedChars }
    }

    /** Index of [typed] in [alphabet] (case-insensitive), or null if it isn't a hint character. */
    fun indexOf(alphabet: List<Char>, typed: Char?): Int? {
        if (typed == null) return null
        return alphabet.indexOf(typed.uppercaseChar()).takeIf { it >= 0 }
    }
}
