package com.dpadwarrior.betterkeynav.views.main.settings

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpadwarrior.betterkeynav.BetterKeyNav
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.keypad.BindingProfile
import com.dpadwarrior.betterkeynav.keypad.KeyBindingTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = (application as BetterKeyNav).preferences
    private val keypadMonitor = (application as BetterKeyNav).keypadMonitor
    private val shizukuKeyInjector = (application as BetterKeyNav).shizukuKeyInjector

    private val availableProfiles = BindingProfile.available(keypadMonitor.isSidephone)

    /** The profile in effect: an attached Sidephone keypad's, otherwise the chosen style's. */
    private val activeProfile = combine(prefs.quickJumpHintStyle, keypadMonitor.attachedKeypad) { style, keypad ->
        BindingProfile.resolve(style, keypad)
    }.distinctUntilChanged()

    /** A profile the user picked to edit instead of the active one; null follows the active one. */
    private val pickedProfile = MutableStateFlow<BindingProfile?>(null)

    private val profiles = combine(activeProfile, pickedProfile) { active, picked ->
        ProfileSelection(active = active, editing = picked ?: active)
    }.distinctUntilChanged()

    private val editedBindings = profiles
        .map { it.editing }
        .distinctUntilChanged()
        .flatMapLatest { prefs.keyBindings(it) }

    val uiState = combine(
        prefs.isAppEnabled,
        prefs.quickJumpHintStyle,
        prefs.touchLockAppFilterMode,
        prefs.touchLockAppList,
        prefs.isFocusHighlightEnabled
    ) { appEnabled, quickJumpHintStyle, touchLockMode, touchLockApps, focusHighlightEnabled ->
        SettingsState(
            appEnabled = appEnabled,
            quickJumpHintStyle = quickJumpHintStyle,
            touchLockAppFilterMode = touchLockMode,
            touchLockAppList = touchLockApps,
            focusHighlightEnabled = focusHighlightEnabled,
            availableProfiles = availableProfiles
        )
    }.combine(prefs.focusHighlightAppFilterMode) { state, mode ->
        state.copy(focusHighlightAppFilterMode = mode)
    }.combine(prefs.focusHighlightAppList) { state, packages ->
        state.copy(focusHighlightAppList = packages)
    }.combine(prefs.isDpadModeEnabled) { state, dpadModeEnabled ->
        state.copy(dpadModeEnabled = dpadModeEnabled)
    }.combine(prefs.isScrollTallFocusEnabled) { state, scrollTallFocusEnabled ->
        state.copy(scrollTallFocusEnabled = scrollTallFocusEnabled)
    }.combine(profiles) { state, selection ->
        state.copy(activeProfile = selection.active, editingProfile = selection.editing)
    }.combine(editedBindings) { state, bindings ->
        state.withKeyBindings(bindings)
    }.combine(shizukuKeyInjector.state) { state, shizukuState ->
        state.copy(shizukuState = shizukuState)
    }.map { state ->
        state.copy(conflicts = KeyConflicts.find(state.keyBindings))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    /**
     * Whether to show the first-run hint style dialog: true when no hint style has ever been
     * stored. Starts as null while DataStore loads, so the dialog never flashes on launch for
     * users who already picked a style.
     */
    val showHintStyleOnboarding: StateFlow<Boolean?> = prefs.isQuickJumpHintStyleSet
        .map { isSet -> !isSet }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.SetAppEnabled -> launch { prefs.setAppEnabled(action.enabled) }
            is SettingsAction.SetFocusHighlight -> launch { prefs.setFocusHighlightEnabled(action.enabled) }
            is SettingsAction.SetScrollTallFocus -> launch { prefs.setScrollTallFocusEnabled(action.enabled) }
            is SettingsAction.SetDpadMode -> launch { prefs.setDpadModeEnabled(action.enabled) }
            is SettingsAction.SetHintStyle -> setQuickJumpHintStyle(action.style)
            is SettingsAction.SetEditingProfile -> setEditingProfile(action.profile)
            is SettingsAction.SetKey -> launch { bindKey(action.target, action.keyCode) }
            is SettingsAction.SetAppFilterMode -> launch {
                when (action.feature) {
                    AppFilterFeature.FOCUS_HIGHLIGHT -> prefs.setFocusHighlightAppFilterMode(action.mode)
                    AppFilterFeature.TOUCH_LOCK -> prefs.setTouchLockAppFilterMode(action.mode)
                }
            }
            is SettingsAction.SetAppFilterApps -> launch {
                when (action.feature) {
                    AppFilterFeature.FOCUS_HIGHLIGHT -> prefs.setFocusHighlightAppList(action.packages)
                    AppFilterFeature.TOUCH_LOCK -> prefs.setTouchLockAppList(action.packages)
                }
            }
            SettingsAction.RequestShizukuPermission -> shizukuKeyInjector.requestPermission()
            // Navigation - handled by the activity, never forwarded here.
            is SettingsAction.OpenAppFilter,
            SettingsAction.OpenAccessibilitySettings,
            SettingsAction.OpenAppInfo -> Unit
        }
    }

    fun setQuickJumpHintStyle(style: QuickJumpHintStyle) {
        launch { prefs.setQuickJumpHintStyle(style) }
    }

    /** Picking the active profile goes back to following it, as the active profile can change. */
    private fun setEditingProfile(profile: BindingProfile) {
        pickedProfile.value = profile.takeIf { it in availableProfiles && it != uiState.value.activeProfile }
    }

    /**
     * One key, one action: binding a key that another action already uses unbinds it there
     * (the binding dialog warns about this before the user confirms). Conflicts are per profile,
     * and the whole change is one write so observers never see it half applied.
     */
    private suspend fun bindKey(target: KeyBindingTarget, keyCode: Int?) {
        val state = uiState.value
        val changes = mutableMapOf<KeyBindingTarget, Int?>()
        if (keyCode != null) {
            KeyConflicts.ownersOf(keyCode, state.keyBindings, except = target).forEach { changes[it] = null }
        }
        changes[target] = keyCode
        prefs.setKeyCodes(state.editingProfile, changes)
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val packageManager = getApplication<Application>().packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(launcherIntent, 0)
            .distinctBy { it.activityInfo.packageName }
            .map { resolveInfo ->
                InstalledApp(
                    packageName = resolveInfo.activityInfo.packageName,
                    label = resolveInfo.loadLabel(packageManager).toString(),
                    icon = resolveInfo.loadIcon(packageManager)
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}

private data class ProfileSelection(val active: BindingProfile, val editing: BindingProfile)
