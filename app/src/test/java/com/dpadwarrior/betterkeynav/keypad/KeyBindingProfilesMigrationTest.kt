package com.dpadwarrior.betterkeynav.keypad

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyBindingProfilesMigrationTest {

    private fun key(name: String) = intPreferencesKey(name)

    private fun legacy(vararg bindings: Pair<KeyBindingTarget, Int>): Preferences =
        mutablePreferencesOf().apply { bindings.forEach { (target, code) -> this[key(target.storageKey)] = code } }

    private fun migrate(prefs: Preferences): Preferences = runBlocking {
        KeyBindingProfilesMigration.migrate(prefs)
    }

    @Test
    fun `given legacy bindings, when migrating, then every profile gets a copy and the legacy keys go`() {
        val migrated = migrate(legacy(KeyBindingTarget.QUICK_JUMP to 41, KeyBindingTarget.DPAD_UP to 51))

        for (profile in BindingProfile.entries) {
            assertEquals(41, migrated[key(profile.preferenceName(KeyBindingTarget.QUICK_JUMP))])
            assertEquals(51, migrated[key(profile.preferenceName(KeyBindingTarget.DPAD_UP))])
        }
        assertNull(migrated[key("quick_jump_key_code")])
        assertNull(migrated[key("dpad_up_key_code")])
    }

    @Test
    fun `given a cleared binding, when migrating, then it stays cleared in every profile`() {
        val migrated = migrate(legacy(KeyBindingTarget.TOUCH_LOCK to -1))

        for (profile in BindingProfile.entries) {
            assertEquals(-1, migrated[key(profile.preferenceName(KeyBindingTarget.TOUCH_LOCK))])
        }
    }

    @Test
    fun `given a binding that was never set, when migrating, then no profile gets one`() {
        val migrated = migrate(legacy(KeyBindingTarget.QUICK_JUMP to 41))

        for (profile in BindingProfile.entries) {
            assertNull(migrated[key(profile.preferenceName(KeyBindingTarget.JUMP_TO_LAST))])
        }
    }

    @Test
    fun `given legacy bindings, when deciding, then migration is needed until it has run`() {
        val before = legacy(KeyBindingTarget.QUICK_JUMP to 41)

        assertTrue(runBlocking { KeyBindingProfilesMigration.shouldMigrate(before) })
        assertFalse(runBlocking { KeyBindingProfilesMigration.shouldMigrate(migrate(before)) })
    }

    @Test
    fun `given a fresh install, when deciding, then there is nothing to migrate`() {
        assertFalse(runBlocking { KeyBindingProfilesMigration.shouldMigrate(mutablePreferencesOf()) })
    }
}
