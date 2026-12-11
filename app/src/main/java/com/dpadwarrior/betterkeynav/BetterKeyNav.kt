package com.dpadwarrior.betterkeynav

import android.app.Application
import com.dpadwarrior.betterkeynav.keypad.KeypadMonitor
import com.dpadwarrior.betterkeynav.shizuku.ShizukuKeyInjector

class BetterKeyNav : Application() {
    val preferences: AppPreferences by lazy { AppPreferences(this) }
    val keypadMonitor: KeypadMonitor by lazy { KeypadMonitor(this) }
    val shizukuKeyInjector: ShizukuKeyInjector by lazy { ShizukuKeyInjector(this) }
}
