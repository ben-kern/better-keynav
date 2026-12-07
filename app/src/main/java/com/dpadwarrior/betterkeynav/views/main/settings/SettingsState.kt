package com.dpadwarrior.betterkeynav.views.main.settings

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
    val shizukuState: ShizukuState = ShizukuState.UNAVAILABLE
)
