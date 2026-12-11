package com.dpadwarrior.betterkeynav

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.keypad.BindingProfile
import com.dpadwarrior.betterkeynav.keypad.KeyBindingProfilesMigration
import com.dpadwarrior.betterkeynav.keypad.KeyBindingTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "app_prefs",
    produceMigrations = { listOf(KeyBindingProfilesMigration) }
)

class AppPreferences(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    private val APP_ENABLED = booleanPreferencesKey("app_enabled")
    private val FOCUS_HIGHLIGHT_ENABLED = booleanPreferencesKey("focus_highlight_enabled")
    private val FOCUS_HIGHLIGHT_APP_FILTER_MODE = stringPreferencesKey("focus_highlight_app_filter_mode")
    private val FOCUS_HIGHLIGHT_APP_LIST = stringSetPreferencesKey("focus_highlight_app_list")
    private val DPAD_MODE_ENABLED = booleanPreferencesKey("dpad_mode_enabled")
    private val SCROLL_TALL_FOCUS_ENABLED = booleanPreferencesKey("scroll_tall_focus_enabled")
    private val QUICK_JUMP_HINT_STYLE = stringPreferencesKey("quick_jump_hint_style")
    private val TOUCH_LOCK_APP_FILTER_MODE = stringPreferencesKey("touch_lock_app_filter_mode")
    private val TOUCH_LOCK_APP_LIST = stringSetPreferencesKey("touch_lock_app_list")

    // Key bindings are stored per BindingProfile, under BindingProfile.preferenceName(target).
    private fun keyCodeKey(profile: BindingProfile, target: KeyBindingTarget) =
        intPreferencesKey(profile.preferenceName(target))

    private val NO_BINDING = -1

    val isAppEnabled: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[APP_ENABLED] ?: true }

    val isFocusHighlightEnabled: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[FOCUS_HIGHLIGHT_ENABLED] ?: false }

    val focusHighlightAppFilterMode: Flow<AppFilterMode> =
        dataStore.data.map { prefs ->
            prefs[FOCUS_HIGHLIGHT_APP_FILTER_MODE]?.let { stored ->
                AppFilterMode.entries.firstOrNull { it.name == stored }
            } ?: AppFilterMode.ALL_EXCEPT_SELECTED
        }

    val focusHighlightAppList: Flow<Set<String>> =
        dataStore.data.map { prefs -> prefs[FOCUS_HIGHLIGHT_APP_LIST] ?: emptySet() }

    val isDpadModeEnabled: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[DPAD_MODE_ENABLED] ?: true }

    val isScrollTallFocusEnabled: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[SCROLL_TALL_FOCUS_ENABLED] ?: true }


    val quickJumpHintStyle: Flow<QuickJumpHintStyle> =
        dataStore.data.map { prefs ->
            prefs[QUICK_JUMP_HINT_STYLE]?.let { stored ->
                QuickJumpHintStyle.entries.firstOrNull { it.name == stored }
            }?.takeIf { it != QuickJumpHintStyle.SIDEPHONE } ?: QuickJumpHintStyle.NUMBERS
        }

    // True once the user has picked a hint style (first-run dialog or settings). A fresh install
    // has nothing stored, which is what triggers the first-run hint style dialog.
    val isQuickJumpHintStyleSet: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs.contains(QUICK_JUMP_HINT_STYLE) }

    fun keyBindings(profile: BindingProfile): Flow<Map<KeyBindingTarget, Int?>> =
        dataStore.data.map { prefs ->
            KeyBindingTarget.entries.associateWith { target ->
                prefs[keyCodeKey(profile, target)]?.takeIf { it != NO_BINDING }
            }
        }.distinctUntilChanged()

    val touchLockAppFilterMode: Flow<AppFilterMode> =
        dataStore.data.map { prefs ->
            prefs[TOUCH_LOCK_APP_FILTER_MODE]?.let { stored ->
                AppFilterMode.entries.firstOrNull { it.name == stored }
            } ?: AppFilterMode.ALL_EXCEPT_SELECTED
        }

    val touchLockAppList: Flow<Set<String>> =
        dataStore.data.map { prefs -> prefs[TOUCH_LOCK_APP_LIST] ?: emptySet() }

    suspend fun setAppEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[APP_ENABLED] = enabled }
    }

    suspend fun setFocusHighlightEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[FOCUS_HIGHLIGHT_ENABLED] = enabled }
    }

    suspend fun setFocusHighlightAppFilterMode(mode: AppFilterMode) {
        dataStore.edit { prefs -> prefs[FOCUS_HIGHLIGHT_APP_FILTER_MODE] = mode.name }
    }

    suspend fun setFocusHighlightAppList(packages: Set<String>) {
        dataStore.edit { prefs -> prefs[FOCUS_HIGHLIGHT_APP_LIST] = packages }
    }

    suspend fun setDpadModeEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[DPAD_MODE_ENABLED] = enabled }
    }

    suspend fun setScrollTallFocusEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[SCROLL_TALL_FOCUS_ENABLED] = enabled }
    }

    suspend fun setQuickJumpHintStyle(style: QuickJumpHintStyle) {
        dataStore.edit { prefs -> prefs[QUICK_JUMP_HINT_STYLE] = style.name }
    }

    /** Binds [keyCode] to [target] in [profile], or unbinds it when null. */
    suspend fun setKeyCode(profile: BindingProfile, target: KeyBindingTarget, keyCode: Int?) {
        dataStore.edit { prefs -> prefs[keyCodeKey(profile, target)] = keyCode ?: NO_BINDING }
    }


    suspend fun setKeyCodes(profile: BindingProfile, changes: Map<KeyBindingTarget, Int?>) {
        dataStore.edit { prefs ->
            for ((target, keyCode) in changes) prefs[keyCodeKey(profile, target)] = keyCode ?: NO_BINDING
        }
    }

    suspend fun setTouchLockAppFilterMode(mode: AppFilterMode) {
        dataStore.edit { prefs -> prefs[TOUCH_LOCK_APP_FILTER_MODE] = mode.name }
    }

    suspend fun setTouchLockAppList(packages: Set<String>) {
        dataStore.edit { prefs -> prefs[TOUCH_LOCK_APP_LIST] = packages }
    }
}
