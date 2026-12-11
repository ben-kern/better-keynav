package com.dpadwarrior.betterkeynav.keypad

/**
 * The Sidephone's hot-swappable keypads. [deviceName] is the Android input device name the
 * attached keypad registers under; [hintChars] are the Quick Jump hint labels that keypad can
 * type, in label order.
 */
enum class SidephoneKeypad(
    val label: String,
    val deviceName: String,
    val hintChars: List<Char>
) {
    /** T9-style keypad: the digit keys. */
    CLASSIC("Classic", "gxa535_phone", ('0'..'9').toList()),

    /**
     * Compact QWERTY: some letters share a key (Q/W, E/R, T/Y, ...), so only one letter per key
     * is offered, otherwise two hints would land on the same key.
     */
    COMPACT_QWERTY(
        "Compact QWERTY",
        "gxa535_qwerty",
        listOf('Q', 'E', 'T', 'U', 'O', 'A', 'D', 'G', 'J', 'L', 'Z', 'C', 'B', 'M')
    )
}
