package com.dpadwarrior.betterkeynav.keypad

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.InputDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tells which Sidephone keypad, if any, is attached right now, and keeps that current as keypads
 * are hot-swapped. App-scoped and cheap: one listener on the main looper for the process lifetime.
 *
 * [attachedKeypad] is always null on a phone that isn't a Sidephone, so an unrelated input device
 * can never switch the key profile elsewhere.
 */
class KeypadMonitor(context: Context) {

    private val inputManager = context.applicationContext.getSystemService(Context.INPUT_SERVICE) as InputManager

    val isSidephone: Boolean = SidephoneDetection.isSidephone(Build.MODEL, Build.DEVICE)

    private val _attachedKeypad = MutableStateFlow<SidephoneKeypad?>(null)
    val attachedKeypad: StateFlow<SidephoneKeypad?> = _attachedKeypad.asStateFlow()

    private val listener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refresh()
        override fun onInputDeviceRemoved(deviceId: Int) = refresh()
        override fun onInputDeviceChanged(deviceId: Int) = refresh()
    }

    init {
        // Logged at info so the real Sidephone model strings can be read off logcat and put in
        // SidephoneDetection.SIDEPHONE_MODELS.
        Log.i(TAG, "model=${Build.MODEL} device=${Build.DEVICE} isSidephone=$isSidephone " +
            "inputDevices=${inputDeviceNames()}")
        inputManager.registerInputDeviceListener(listener, Handler(Looper.getMainLooper()))
        refresh()
    }

    private fun refresh() {
        if (!isSidephone) return
        val keypad = SidephoneDetection.keypadFrom(inputDeviceNames())
        if (_attachedKeypad.value != keypad) Log.i(TAG, "attached keypad: $keypad")
        _attachedKeypad.value = keypad
    }

    private fun inputDeviceNames(): List<String> =
        inputManager.inputDeviceIds.toList().mapNotNull { id -> InputDevice.getDevice(id)?.name }

    private companion object {
        const val TAG = "KeypadMonitor"
    }
}
