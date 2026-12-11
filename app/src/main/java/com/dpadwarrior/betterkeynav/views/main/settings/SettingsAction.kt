package com.dpadwarrior.betterkeynav.views.main.settings

import com.dpadwarrior.betterkeynav.keypad.BindingProfile
import com.dpadwarrior.betterkeynav.keypad.KeyBindingTarget
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle

/**
 * Everything the settings UI can ask for. Preference changes are handled by
 * [SettingsViewModel.onAction]; the navigation ones ([OpenAppFilter], [OpenAccessibilitySettings],
 * [OpenAppInfo]) by the activity.
 */
sealed class SettingsAction {
    data class SetAppEnabled(val enabled: Boolean) : SettingsAction()
    data class SetFocusHighlight(val enabled: Boolean) : SettingsAction()
    data class SetScrollTallFocus(val enabled: Boolean) : SettingsAction()
    data class SetDpadMode(val enabled: Boolean) : SettingsAction()
    data class SetHintStyle(val style: QuickJumpHintStyle) : SettingsAction()

    /** Chooses which profile's bindings the settings rows show and edit. */
    data class SetEditingProfile(val profile: BindingProfile) : SettingsAction()

    /** Binds [keyCode] to [target] in the profile being edited, or unbinds it when null. */
    data class SetKey(val target: KeyBindingTarget, val keyCode: Int?) : SettingsAction()

    data class SetAppFilterMode(val feature: AppFilterFeature, val mode: AppFilterMode) : SettingsAction()
    data class SetAppFilterApps(val feature: AppFilterFeature, val packages: Set<String>) : SettingsAction()
    data object RequestShizukuPermission : SettingsAction()

    data class OpenAppFilter(val feature: AppFilterFeature) : SettingsAction()
    data object OpenAccessibilitySettings : SettingsAction()
    data object OpenAppInfo : SettingsAction()
}
