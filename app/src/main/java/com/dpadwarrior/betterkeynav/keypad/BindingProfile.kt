package com.dpadwarrior.betterkeynav.keypad

import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle

/**
 * A separately stored set of key bindings, active when its hint style (and, for the Sidephone
 * ones, its keypad) is. Each profile is editable on its own in settings.
 */
enum class BindingProfile(
    /** Stable: part of the stored preference names, so never change an existing value. */
    val id: String,
    val label: String,
    val hintStyle: QuickJumpHintStyle,
    val keypad: SidephoneKeypad? = null
) {
    NUMBERS("numbers", "Numbers", QuickJumpHintStyle.NUMBERS),
    LETTERS("letters", "Letters", QuickJumpHintStyle.LETTERS),
    SIDEPHONE_CLASSIC(
        "sidephone_classic", "Sidephone Classic", QuickJumpHintStyle.SIDEPHONE, SidephoneKeypad.CLASSIC
    ),
    SIDEPHONE_QWERTY(
        "sidephone_qwerty", "Sidephone Compact QWERTY", QuickJumpHintStyle.SIDEPHONE, SidephoneKeypad.COMPACT_QWERTY
    );

    /** The DataStore preference name holding [target]'s key code in this profile. */
    fun preferenceName(target: KeyBindingTarget): String = "$id.${target.storageKey}"

    companion object {
        /**
         * The profile in effect: an attached Sidephone keypad wins over the chosen hint [style];
         * with none attached, the style's own profile.
         */
        fun resolve(style: QuickJumpHintStyle, keypad: SidephoneKeypad?): BindingProfile =
            entries.firstOrNull { keypad != null && it.keypad == keypad }
                ?: if (style == QuickJumpHintStyle.LETTERS) LETTERS else NUMBERS

        /** The profiles worth offering for editing: Sidephone ones only on a Sidephone. */
        fun available(isSidephone: Boolean): List<BindingProfile> =
            if (isSidephone) entries.toList() else listOf(NUMBERS, LETTERS)
    }
}
