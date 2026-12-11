package com.dpadwarrior.betterkeynav.accessibility.hints

import android.view.KeyEvent
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.keypad.SidephoneKeypad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class HintAlphabetTest {

    // A QWERTY-ish fake key character map: letter and digit keys type their lowercase
    // character / digit with no modifier, everything else types nothing.
    private val qwerty: (Int) -> Char? = { keyCode ->
        when (keyCode) {
            in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> 'a' + (keyCode - KeyEvent.KEYCODE_A)
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> '0' + (keyCode - KeyEvent.KEYCODE_0)
            else -> null
        }
    }

    private val wasdRemap = listOf(
        KeyEvent.KEYCODE_W,
        KeyEvent.KEYCODE_S,
        KeyEvent.KEYCODE_A,
        KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_SPACE,
    )

    private val sidephoneQwertyRemap = listOf(
        KeyEvent.KEYCODE_T,
        KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_J,
        KeyEvent.KEYCODE_B,
        KeyEvent.KEYCODE_G,
    )

    @Test
    fun `given the Classic keypad, when building for Sidephone, then the digits are returned`() {
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.SIDEPHONE, emptyList(), qwerty, SidephoneKeypad.CLASSIC)

        assertEquals(('0'..'9').toList(), alphabet)
    }

    @Test
    fun `given the Compact QWERTY keypad, when building for Sidephone, then one letter per shared key in order`() {
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.SIDEPHONE, emptyList(), qwerty, SidephoneKeypad.COMPACT_QWERTY)

        assertEquals("QETUOADGJLZCBM".toList(), alphabet)
    }

    @Test
    fun `given remapped keys, when building for the Compact QWERTY keypad, then their letters are dropped`() {
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.SIDEPHONE, sidephoneQwertyRemap, qwerty, SidephoneKeypad.COMPACT_QWERTY)

        assertEquals("QEUOALZCM".toList(), alphabet)
    }

    @Test
    fun `given no keypad, when building for Sidephone, then there are no hints`() {
        assertEquals(emptyList<Char>(), HintAlphabet.build(QuickJumpHintStyle.SIDEPHONE, emptyList(), qwerty))
    }

    @Test
    fun `given no exclusions, when building, then the full base alphabet is returned in order`() {
        assertEquals(('0'..'9').toList(), HintAlphabet.build(QuickJumpHintStyle.NUMBERS, emptyList(), qwerty))
        assertEquals(('A'..'Z').toList(), HintAlphabet.build(QuickJumpHintStyle.LETTERS, emptyList(), qwerty))
    }

    @Test
    fun `given letters and a WASD d-pad remap, when building, then those letters are skipped`() {
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.LETTERS, wasdRemap, qwerty)

        assertEquals(22, alphabet.size)
        assertFalse(listOf('W', 'A', 'S', 'D').any { it in alphabet })
        assertEquals(listOf('B', 'C', 'E', 'F'), alphabet.take(4))
    }

    @Test
    fun `given numbers and letter remaps, when building, then every digit stays`() {
        // On Alt-chord keyboards (Titan 2) a remapped letter only types a digit with Alt held,
        // so its plain press can't collide with a digit hint.
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.NUMBERS, wasdRemap, qwerty)

        assertEquals(('0'..'9').toList(), alphabet)
    }

    @Test
    fun `given numbers and keypad digits remapped to the d-pad, when building, then those digits are skipped`() {
        val keypadRemap = listOf(KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_8)

        val alphabet = HintAlphabet.build(QuickJumpHintStyle.NUMBERS, keypadRemap, qwerty)

        assertEquals(listOf('0', '1', '3', '5', '7', '9'), alphabet)
    }

    @Test
    fun `given excluded keys that type nothing, when building, then nothing is skipped`() {
        val alphabet = HintAlphabet.build(
            QuickJumpHintStyle.LETTERS,
            listOf(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_SHIFT_LEFT),
            qwerty,
        )

        assertEquals(26, alphabet.size)
    }

    @Test
    fun `given a reduced alphabet, when resolving typed characters, then indexes follow the alphabet case-insensitively`() {
        val alphabet = HintAlphabet.build(QuickJumpHintStyle.LETTERS, wasdRemap, qwerty)

        assertEquals(0, HintAlphabet.indexOf(alphabet, 'b'))
        assertEquals(0, HintAlphabet.indexOf(alphabet, 'B'))
        assertEquals(2, HintAlphabet.indexOf(alphabet, 'e'))
        assertNull(HintAlphabet.indexOf(alphabet, 'w'))
        assertNull(HintAlphabet.indexOf(alphabet, '1'))
        assertNull(HintAlphabet.indexOf(alphabet, null))
    }

    @Test
    fun `given a modifier, when stripping meta state, then only that modifier family is removed`() {
        val shiftAndAlt = KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON or
            KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON

        assertEquals(
            KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON,
            ClickModifier.stripFrom(shiftAndAlt, KeyEvent.KEYCODE_SHIFT_RIGHT),
        )
        assertEquals(
            KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON,
            ClickModifier.stripFrom(shiftAndAlt, KeyEvent.KEYCODE_ALT_LEFT),
        )
        assertEquals(shiftAndAlt, ClickModifier.stripFrom(shiftAndAlt, KeyEvent.KEYCODE_Q))
        assertEquals(shiftAndAlt, ClickModifier.stripFrom(shiftAndAlt, null))
    }
}
