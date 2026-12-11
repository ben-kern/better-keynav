package com.dpadwarrior.betterkeynav.views.main.settings

import com.dpadwarrior.betterkeynav.keypad.BindingProfile
import com.dpadwarrior.betterkeynav.keypad.KeyBindingTarget
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.shizuku.ShizukuState

data class SettingsState(
    val appEnabled: Boolean = true,
    val focusHighlightEnabled: Boolean = false,
    val focusHighlightAppFilterMode: AppFilterMode = AppFilterMode.ALL_EXCEPT_SELECTED,
    val focusHighlightAppList: Set<String> = emptySet(),
    val dpadModeEnabled: Boolean = true,
    val scrollTallFocusEnabled: Boolean = true,
    val jumpToFirst: Int? = null,
    val jumpToLast: Int? = null,
    val quickJump: Int? = null,
    val quickJumpHintStyle: QuickJumpHintStyle = QuickJumpHintStyle.NUMBERS,
    val clickModifierKeyCode: Int? = null,
    val touchLockKeyCode: Int? = null,
    val touchLockAppFilterMode: AppFilterMode = AppFilterMode.ALL_EXCEPT_SELECTED,
    val touchLockAppList: Set<String> = emptySet(),
    val dpadUp: Int? = null,
    val dpadDown: Int? = null,
    val dpadLeft: Int? = null,
    val dpadRight: Int? = null,
    val dpadSelect: Int? = null,
    val openNotifications: Int? = null,
    val openQuickSettings: Int? = null,
    /** The profile whose bindings are in effect right now (follows hint style and attached keypad). */
    val activeProfile: BindingProfile = BindingProfile.NUMBERS,
    /** The profile the binding rows below show and edit; the active one unless the user picked another. */
    val editingProfile: BindingProfile = BindingProfile.NUMBERS,
    val availableProfiles: List<BindingProfile> = BindingProfile.available(isSidephone = false),
    val shizukuState: ShizukuState = ShizukuState.UNAVAILABLE,
    /** Each action whose key is also bound to another, mapped to that other - see [KeyConflicts]. */
    val conflicts: Map<KeyBindingTarget, KeyBindingTarget> = emptyMap()
) {
    val keyBindings: Map<KeyBindingTarget, Int?>
        get() = mapOf(
            KeyBindingTarget.QUICK_JUMP to quickJump,
            KeyBindingTarget.CLICK_MODIFIER to clickModifierKeyCode,
            KeyBindingTarget.JUMP_TO_FIRST to jumpToFirst,
            KeyBindingTarget.JUMP_TO_LAST to jumpToLast,
            KeyBindingTarget.TOUCH_LOCK to touchLockKeyCode,
            KeyBindingTarget.DPAD_UP to dpadUp,
            KeyBindingTarget.DPAD_DOWN to dpadDown,
            KeyBindingTarget.DPAD_LEFT to dpadLeft,
            KeyBindingTarget.DPAD_RIGHT to dpadRight,
            KeyBindingTarget.DPAD_SELECT to dpadSelect,
            KeyBindingTarget.OPEN_NOTIFICATIONS to openNotifications,
            KeyBindingTarget.OPEN_QUICK_SETTINGS to openQuickSettings
        )

    fun keyCodeFor(target: KeyBindingTarget): Int? = keyBindings[target]

    /** This state with the twelve bindings taken from [bindings] (a missing target is unbound). */
    fun withKeyBindings(bindings: Map<KeyBindingTarget, Int?>): SettingsState = copy(
        quickJump = bindings[KeyBindingTarget.QUICK_JUMP],
        clickModifierKeyCode = bindings[KeyBindingTarget.CLICK_MODIFIER],
        jumpToFirst = bindings[KeyBindingTarget.JUMP_TO_FIRST],
        jumpToLast = bindings[KeyBindingTarget.JUMP_TO_LAST],
        touchLockKeyCode = bindings[KeyBindingTarget.TOUCH_LOCK],
        dpadUp = bindings[KeyBindingTarget.DPAD_UP],
        dpadDown = bindings[KeyBindingTarget.DPAD_DOWN],
        dpadLeft = bindings[KeyBindingTarget.DPAD_LEFT],
        dpadRight = bindings[KeyBindingTarget.DPAD_RIGHT],
        dpadSelect = bindings[KeyBindingTarget.DPAD_SELECT],
        openNotifications = bindings[KeyBindingTarget.OPEN_NOTIFICATIONS],
        openQuickSettings = bindings[KeyBindingTarget.OPEN_QUICK_SETTINGS]
    )

    fun appFilterMode(feature: AppFilterFeature): AppFilterMode = when (feature) {
        AppFilterFeature.FOCUS_HIGHLIGHT -> focusHighlightAppFilterMode
        AppFilterFeature.TOUCH_LOCK -> touchLockAppFilterMode
    }

    fun appFilterApps(feature: AppFilterFeature): Set<String> = when (feature) {
        AppFilterFeature.FOCUS_HIGHLIGHT -> focusHighlightAppList
        AppFilterFeature.TOUCH_LOCK -> touchLockAppList
    }
}
