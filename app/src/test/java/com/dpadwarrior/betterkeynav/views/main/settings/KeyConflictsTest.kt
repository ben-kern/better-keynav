package com.dpadwarrior.betterkeynav.views.main.settings

import android.view.KeyEvent
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyConflictsTest {

    @Test
    fun `no conflicts when every key is distinct or unbound`() {
        val bindings = mapOf(
            KeyBindingTarget.QUICK_JUMP to KeyEvent.KEYCODE_M,
            KeyBindingTarget.TOUCH_LOCK to KeyEvent.KEYCODE_L,
            KeyBindingTarget.JUMP_TO_FIRST to null,
            KeyBindingTarget.JUMP_TO_LAST to null
        )
        assertEquals(emptyMap<KeyBindingTarget, KeyBindingTarget>(), KeyConflicts.find(bindings))
    }

    @Test
    fun `two actions on one key point at each other`() {
        val bindings = mapOf(
            KeyBindingTarget.QUICK_JUMP to KeyEvent.KEYCODE_M,
            KeyBindingTarget.TOUCH_LOCK to KeyEvent.KEYCODE_M
        )
        assertEquals(
            mapOf(
                KeyBindingTarget.QUICK_JUMP to KeyBindingTarget.TOUCH_LOCK,
                KeyBindingTarget.TOUCH_LOCK to KeyBindingTarget.QUICK_JUMP
            ),
            KeyConflicts.find(bindings)
        )
    }

    @Test
    fun `three actions on one key each point at the first other one`() {
        val bindings = mapOf(
            KeyBindingTarget.QUICK_JUMP to KeyEvent.KEYCODE_SPACE,
            KeyBindingTarget.DPAD_SELECT to KeyEvent.KEYCODE_SPACE,
            KeyBindingTarget.OPEN_NOTIFICATIONS to KeyEvent.KEYCODE_SPACE
        )
        val conflicts = KeyConflicts.find(bindings)
        assertEquals(KeyBindingTarget.DPAD_SELECT, conflicts[KeyBindingTarget.QUICK_JUMP])
        assertEquals(KeyBindingTarget.QUICK_JUMP, conflicts[KeyBindingTarget.DPAD_SELECT])
        assertEquals(KeyBindingTarget.QUICK_JUMP, conflicts[KeyBindingTarget.OPEN_NOTIFICATIONS])
    }

    @Test
    fun `ownersOf skips the action being bound`() {
        val bindings = mapOf(
            KeyBindingTarget.QUICK_JUMP to KeyEvent.KEYCODE_M,
            KeyBindingTarget.TOUCH_LOCK to KeyEvent.KEYCODE_M
        )
        assertEquals(
            listOf(KeyBindingTarget.TOUCH_LOCK),
            KeyConflicts.ownersOf(KeyEvent.KEYCODE_M, bindings, except = KeyBindingTarget.QUICK_JUMP)
        )
        assertEquals(
            emptyList<KeyBindingTarget>(),
            KeyConflicts.ownersOf(KeyEvent.KEYCODE_Q, bindings, except = KeyBindingTarget.QUICK_JUMP)
        )
    }

    @Test
    fun `settings state exposes every binding to the check`() {
        val state = SettingsState(quickJump = KeyEvent.KEYCODE_M, dpadDown = KeyEvent.KEYCODE_M)
        assertEquals(KeyBindingTarget.entries.toSet(), state.keyBindings.keys)
        assertEquals(KeyBindingTarget.DPAD_DOWN, KeyConflicts.find(state.keyBindings)[KeyBindingTarget.QUICK_JUMP])
    }

    @Test
    fun `alt click modifier only clashes with number hints`() {
        assertTrue(KeyConflicts.clickModifierTypesDigits(KeyEvent.KEYCODE_ALT_LEFT, QuickJumpHintStyle.NUMBERS))
        assertTrue(KeyConflicts.clickModifierTypesDigits(KeyEvent.KEYCODE_ALT_RIGHT, QuickJumpHintStyle.NUMBERS))
        assertFalse(KeyConflicts.clickModifierTypesDigits(KeyEvent.KEYCODE_ALT_LEFT, QuickJumpHintStyle.LETTERS))
        assertFalse(KeyConflicts.clickModifierTypesDigits(KeyEvent.KEYCODE_SHIFT_LEFT, QuickJumpHintStyle.NUMBERS))
        assertFalse(KeyConflicts.clickModifierTypesDigits(null, QuickJumpHintStyle.NUMBERS))
    }
}
