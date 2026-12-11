package com.dpadwarrior.betterkeynav.keypad

import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BindingProfileTest {

    @Test
    fun `given no keypad, when resolving, then the chosen style's profile is used`() {
        assertEquals(BindingProfile.NUMBERS, BindingProfile.resolve(QuickJumpHintStyle.NUMBERS, null))
        assertEquals(BindingProfile.LETTERS, BindingProfile.resolve(QuickJumpHintStyle.LETTERS, null))
    }

    @Test
    fun `given an attached keypad, when resolving, then its profile wins over the chosen style`() {
        for (style in listOf(QuickJumpHintStyle.NUMBERS, QuickJumpHintStyle.LETTERS)) {
            assertEquals(
                BindingProfile.SIDEPHONE_CLASSIC,
                BindingProfile.resolve(style, SidephoneKeypad.CLASSIC)
            )
            assertEquals(
                BindingProfile.SIDEPHONE_QWERTY,
                BindingProfile.resolve(style, SidephoneKeypad.COMPACT_QWERTY)
            )
        }
    }

    @Test
    fun `given a phone, when listing available profiles, then Sidephone ones appear only on a Sidephone`() {
        assertEquals(listOf(BindingProfile.NUMBERS, BindingProfile.LETTERS), BindingProfile.available(false))
        assertEquals(BindingProfile.entries.toList(), BindingProfile.available(true))
    }

    @Test
    fun `given the profiles, when naming preferences, then every name is unique`() {
        val names = BindingProfile.entries.flatMap { profile ->
            KeyBindingTarget.entries.map { profile.preferenceName(it) }
        }

        assertEquals(names.size, names.toSet().size)
        assertTrue("numbers.quick_jump_key_code" in names)
    }

    @Test
    fun `given profile ids, when stored, then they match the persisted names`() {
        // These ids are part of stored preference names: changing one orphans users' bindings.
        assertEquals(
            listOf("numbers", "letters", "sidephone_classic", "sidephone_qwerty"),
            BindingProfile.entries.map { it.id }
        )
    }
}
