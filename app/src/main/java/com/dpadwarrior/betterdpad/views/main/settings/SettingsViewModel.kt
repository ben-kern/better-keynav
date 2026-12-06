package com.dpadwarrior.betterdpad.views.main.settings

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpadwarrior.betterdpad.BetterDpad
import com.dpadwarrior.betterdpad.accessibility.AppFilterMode
import com.dpadwarrior.betterdpad.accessibility.QuickJumpHintStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = (application as BetterDpad).preferences
    private val shizukuKeyInjector = (application as BetterDpad).shizukuKeyInjector

    private val dpadKeyCodes = combine(
        prefs.dpadUpKeyCode,
        prefs.dpadDownKeyCode,
        prefs.dpadLeftKeyCode,
        prefs.dpadRightKeyCode,
        prefs.dpadSelectKeyCode
    ) { up, down, left, right, select -> DpadKeyCodes(up, down, left, right, select) }

    private val globalActionKeyCodes = combine(
        prefs.openNotificationsKeyCode,
        prefs.openQuickSettingsKeyCode
    ) { notifications, quickSettings -> GlobalActionKeyCodes(notifications, quickSettings) }

    val uiState = combine(
        prefs.isAppEnabled,
        prefs.isDebugModeEnabled,
        prefs.jumpToFirstKeyCode,
        prefs.jumpToLastKeyCode,
        prefs.jumpToFabKeyCode
    ) { appEnabled, debugMode, jumpToFirst, jumpToLast, jumpToFab ->
        SettingsState(appEnabled, debugMode, jumpToFirst = jumpToFirst, jumpToLast = jumpToLast, jumpToFab = jumpToFab)
    }.combine(prefs.quickJumpKeyCode) { state, quickJump ->
        state.copy(quickJump = quickJump)
    }.combine(prefs.quickJumpHintStyle) { state, quickJumpHintStyle ->
        state.copy(quickJumpHintStyle = quickJumpHintStyle)
    }.combine(prefs.clickModeKeyCode) { state, clickModeKeyCode ->
        state.copy(clickModeKeyCode = clickModeKeyCode)
    }.combine(prefs.touchLockKeyCode) { state, touchLockKeyCode ->
        state.copy(touchLockKeyCode = touchLockKeyCode)
    }.combine(prefs.touchLockAppFilterMode) { state, mode ->
        state.copy(touchLockAppFilterMode = mode)
    }.combine(prefs.touchLockAppList) { state, packages ->
        state.copy(touchLockAppList = packages)
    }.combine(prefs.isFocusHighlightEnabled) { state, focusHighlightEnabled ->
        state.copy(focusHighlightEnabled = focusHighlightEnabled)
    }.combine(prefs.focusHighlightAppFilterMode) { state, mode ->
        state.copy(focusHighlightAppFilterMode = mode)
    }.combine(prefs.focusHighlightAppList) { state, packages ->
        state.copy(focusHighlightAppList = packages)
    }.combine(prefs.isDpadModeEnabled) { state, dpadModeEnabled ->
        state.copy(dpadModeEnabled = dpadModeEnabled)
    }.combine(dpadKeyCodes) { state, codes ->
        state.copy(
            dpadUp = codes.up,
            dpadDown = codes.down,
            dpadLeft = codes.left,
            dpadRight = codes.right,
            dpadSelect = codes.select
        )
    }.combine(globalActionKeyCodes) { state, codes ->
        state.copy(
            openNotifications = codes.openNotifications,
            openQuickSettings = codes.openQuickSettings
        )
    }.combine(shizukuKeyInjector.state) { state, shizukuState ->
        state.copy(shizukuState = shizukuState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    /**
     * Whether to show the first-run hint style dialog: true when no hint style has ever been
     * stored. Starts as null while DataStore loads, so the dialog never flashes on launch for
     * users who already picked a style.
     */
    val showHintStyleOnboarding: StateFlow<Boolean?> = prefs.isQuickJumpHintStyleSet
        .map { isSet -> !isSet }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setAppEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setAppEnabled(enabled) }
    }

    fun setDebugMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setDebugMode(enabled) }
    }

    fun setFocusHighlightEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setFocusHighlightEnabled(enabled) }
    }

    fun setDpadModeEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setDpadModeEnabled(enabled) }
    }

    fun setFocusHighlightAppFilterMode(mode: AppFilterMode) {
        viewModelScope.launch { prefs.setFocusHighlightAppFilterMode(mode) }
    }

    fun setFocusHighlightAppList(packages: Set<String>) {
        viewModelScope.launch { prefs.setFocusHighlightAppList(packages) }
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

    fun setJumpToFirst(keyCode: Int?) {
        viewModelScope.launch { prefs.setJumpToFirstKeyCode(keyCode) }
    }

    fun setJumpToLast(keyCode: Int?) {
        viewModelScope.launch { prefs.setJumpToLastKeyCode(keyCode) }
    }

    fun setJumpToFab(keyCode: Int?) {
        viewModelScope.launch { prefs.setJumpToFabKeyCode(keyCode) }
    }

    fun setQuickJump(keyCode: Int?) {
        viewModelScope.launch { prefs.setQuickJumpKeyCode(keyCode) }
    }

    fun setQuickJumpHintStyle(style: QuickJumpHintStyle) {
        viewModelScope.launch { prefs.setQuickJumpHintStyle(style) }
    }

    fun setClickModeKeyCode(keyCode: Int?) {
        viewModelScope.launch { prefs.setClickModeKeyCode(keyCode) }
    }

    fun setTouchLockKeyCode(keyCode: Int?) {
        viewModelScope.launch { prefs.setTouchLockKeyCode(keyCode) }
    }

    fun setTouchLockAppFilterMode(mode: AppFilterMode) {
        viewModelScope.launch { prefs.setTouchLockAppFilterMode(mode) }
    }

    fun setTouchLockAppList(packages: Set<String>) {
        viewModelScope.launch { prefs.setTouchLockAppList(packages) }
    }

    fun setDpadUp(keyCode: Int?) {
        viewModelScope.launch { prefs.setDpadUpKeyCode(keyCode) }
    }

    fun setDpadDown(keyCode: Int?) {
        viewModelScope.launch { prefs.setDpadDownKeyCode(keyCode) }
    }

    fun setDpadLeft(keyCode: Int?) {
        viewModelScope.launch { prefs.setDpadLeftKeyCode(keyCode) }
    }

    fun setDpadRight(keyCode: Int?) {
        viewModelScope.launch { prefs.setDpadRightKeyCode(keyCode) }
    }

    fun setDpadSelect(keyCode: Int?) {
        viewModelScope.launch { prefs.setDpadSelectKeyCode(keyCode) }
    }

    fun setOpenNotifications(keyCode: Int?) {
        viewModelScope.launch { prefs.setOpenNotificationsKeyCode(keyCode) }
    }

    fun setOpenQuickSettings(keyCode: Int?) {
        viewModelScope.launch { prefs.setOpenQuickSettingsKeyCode(keyCode) }
    }

    fun requestShizukuPermission() {
        shizukuKeyInjector.requestPermission()
    }
}

private data class GlobalActionKeyCodes(
    val openNotifications: Int?,
    val openQuickSettings: Int?
)

private data class DpadKeyCodes(
    val up: Int?,
    val down: Int?,
    val left: Int?,
    val right: Int?,
    val select: Int?
)
