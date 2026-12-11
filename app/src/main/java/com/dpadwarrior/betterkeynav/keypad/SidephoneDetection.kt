package com.dpadwarrior.betterkeynav.keypad

/** Framework-free detection rules, so they run in plain JVM tests. */
object SidephoneDetection {

    /**
     * FILLER: the real `Build.MODEL` / `Build.DEVICE` of a Sidephone isn't known yet. Read both
     * from the `KeypadMonitor` startup log line (or `adb shell getprop ro.product.model` /
     * `ro.product.device`) on the device and put them in [SIDEPHONE_MODELS].
     */
    const val SIDEPHONE_MODEL_PLACEHOLDER = "CHANGE_ME_SIDEPHONE_MODEL"

    /** Values of `Build.MODEL` or `Build.DEVICE` that identify a Sidephone (case-insensitive). */
    val SIDEPHONE_MODELS: Set<String> = setOf(SIDEPHONE_MODEL_PLACEHOLDER)

    fun isSidephone(model: String?, device: String?): Boolean =
        listOfNotNull(model, device).any { value ->
            SIDEPHONE_MODELS.any { it.equals(value.trim(), ignoreCase = true) }
        }

    /**
     * The keypad whose input device is among [inputDeviceNames], or null when none is attached.
     * Names must match exactly (case-insensitive) rather than by prefix, so an unrelated device
     * that merely starts with `gxa535` can't switch profiles.
     */
    fun keypadFrom(inputDeviceNames: Collection<String>): SidephoneKeypad? =
        SidephoneKeypad.entries.firstOrNull { keypad ->
            inputDeviceNames.any { it.trim().equals(keypad.deviceName, ignoreCase = true) }
        }
}
