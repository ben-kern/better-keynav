package com.dpadwarrior.betterkeynav.accessibility.hints

import android.view.KeyEvent

/**
 * Helpers for the Quick Jump click modifier: a user-chosen key that, while held during a hint
 * session, makes picking a hint click the target instead of focusing it. Only uses KeyEvent's
 * compile-time constants, so it runs in plain JVM tests.
 */
object ClickModifier {

    /**
     * The meta-state bits [keyCode] sets while held, or 0 if it isn't a meta key. The whole
     * family is returned (e.g. any Shift for SHIFT_LEFT) so a hint resolves the same whichever
     * side's bits the keyboard reports.
     */
    fun metaMaskFor(keyCode: Int?): Int = when (keyCode) {
        KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> KeyEvent.META_SHIFT_MASK
        KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT -> KeyEvent.META_ALT_MASK
        KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT -> KeyEvent.META_CTRL_MASK
        KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT -> KeyEvent.META_META_MASK
        KeyEvent.KEYCODE_SYM -> KeyEvent.META_SYM_ON
        KeyEvent.KEYCODE_FUNCTION -> KeyEvent.META_FUNCTION_ON
        else -> 0
    }

    /**
     * Alt types the number row on many hardware keyboards (e.g. Alt+letter on the Titan 2), so
     * holding it to mean "click" collides with typing Numbers-style hints.
     */
    fun conflictsWithNumberHints(keyCode: Int?): Boolean =
        metaMaskFor(keyCode) == KeyEvent.META_ALT_MASK

    /** [metaState] without the modifier's own bits, so e.g. Shift+1 still selects hint "1". */
    fun stripFrom(metaState: Int, modifierKeyCode: Int?): Int =
        metaState and metaMaskFor(modifierKeyCode).inv()
}
