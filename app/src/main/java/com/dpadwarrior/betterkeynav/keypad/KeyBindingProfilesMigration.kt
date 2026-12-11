package com.dpadwarrior.betterkeynav.keypad

import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.toMutablePreferences

/**
 * Moves the old single global set of key bindings into the per-profile layout: every legacy
 * binding is copied into **every** profile, so no one loses a binding on update and each profile
 * then diverges as it is edited. Runs once, before the first read.
 */
object KeyBindingProfilesMigration : DataMigration<Preferences> {

    private val SCHEMA_VERSION = intPreferencesKey("key_binding_schema")
    private const val CURRENT_SCHEMA = 2

    private val legacyKeys = KeyBindingTarget.entries.associateWith { intPreferencesKey(it.storageKey) }

    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        (currentData[SCHEMA_VERSION] ?: 1) < CURRENT_SCHEMA &&
            legacyKeys.values.any { currentData.contains(it) }

    override suspend fun migrate(currentData: Preferences): Preferences {
        val migrated: MutablePreferences = currentData.toMutablePreferences()
        for ((target, legacyKey) in legacyKeys) {
            val value = currentData[legacyKey] ?: continue
            for (profile in BindingProfile.entries) {
                migrated[intPreferencesKey(profile.preferenceName(target))] = value
            }
            migrated.remove(legacyKey)
        }
        migrated[SCHEMA_VERSION] = CURRENT_SCHEMA
        return migrated
    }

    override suspend fun cleanUp() = Unit
}
