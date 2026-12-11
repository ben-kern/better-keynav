package com.dpadwarrior.betterkeynav.keypad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SidephoneDetectionTest {

    @Test
    fun `given the placeholder model, when checking, then it is a Sidephone by model or by device`() {
        val placeholder = SidephoneDetection.SIDEPHONE_MODEL_PLACEHOLDER

        assertTrue(SidephoneDetection.isSidephone(placeholder, "other"))
        assertTrue(SidephoneDetection.isSidephone("other", placeholder.lowercase()))
    }

    @Test
    fun `given other phones, when checking, then they are not a Sidephone`() {
        assertFalse(SidephoneDetection.isSidephone("Titan 2", "titan2"))
        assertFalse(SidephoneDetection.isSidephone(null, null))
    }

    @Test
    fun `given each keypad's device name, when looking up, then that keypad is found`() {
        assertEquals(SidephoneKeypad.CLASSIC, SidephoneDetection.keypadFrom(listOf("gpio-keys", "gxa535_phone")))
        assertEquals(SidephoneKeypad.COMPACT_QWERTY, SidephoneDetection.keypadFrom(listOf("gxa535_qwerty")))
    }

    @Test
    fun `given a differently cased device name, when looking up, then it still matches`() {
        assertEquals(SidephoneKeypad.COMPACT_QWERTY, SidephoneDetection.keypadFrom(listOf("GXA535_QWERTY")))
    }

    @Test
    fun `given no keypad device or an unknown gxa535 one, when looking up, then null`() {
        assertNull(SidephoneDetection.keypadFrom(emptyList()))
        assertNull(SidephoneDetection.keypadFrom(listOf("gpio-keys", "Virtual")))
        assertNull(SidephoneDetection.keypadFrom(listOf("gxa535_other")))
    }
}
