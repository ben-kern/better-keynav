package com.dpadwarrior.betterkeynav.keypad

/**
 * Every action a hardware key can be bound to, in the order the settings list shows them.
 *
 * [storageKey] is the name this binding has always been stored under; a profile's binding lives at
 * `"<profile id>.<storageKey>"` (see [BindingProfile.preferenceName]). The un-prefixed names are
 * the legacy global bindings that [KeyBindingProfilesMigration] moves into the profiles.
 */
enum class KeyBindingTarget(val label: String, val storageKey: String) {
    QUICK_JUMP("Quick Jump", "quick_jump_key_code"),
    CLICK_MODIFIER("Click modifier", "click_modifier_key_code"),
    JUMP_TO_FIRST("Jump to first", "jump_to_first_key_code"),
    JUMP_TO_LAST("Jump to last", "jump_to_last_key_code"),
    TOUCH_LOCK("Touch lock", "touch_lock_key_code"),
    DPAD_UP("D-pad Up", "dpad_up_key_code"),
    DPAD_DOWN("D-pad Down", "dpad_down_key_code"),
    DPAD_LEFT("D-pad Left", "dpad_left_key_code"),
    DPAD_RIGHT("D-pad Right", "dpad_right_key_code"),
    DPAD_SELECT("D-pad Select", "dpad_select_key_code"),
    OPEN_NOTIFICATIONS("Open notifications", "open_notifications_key_code"),
    OPEN_QUICK_SETTINGS("Open quick settings", "open_quick_settings_key_code")
}
