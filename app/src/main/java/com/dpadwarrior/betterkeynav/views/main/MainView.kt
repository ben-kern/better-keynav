package com.dpadwarrior.betterkeynav.views.main

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dpadwarrior.betterkeynav.accessibility.BetterKeyNavAccessibilityService
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.main.settings.AppFilterScreen
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsViewModel

private enum class Screen { MAIN, FOCUS_HIGHLIGHT_APP_FILTER, TOUCH_LOCK_APP_FILTER }

class MainView : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BetterKeyNavTheme {
                val context = LocalContext.current
                var serviceEnabled by remember { mutableStateOf(false) }
                var screen by remember { mutableStateOf(Screen.MAIN) }
                val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
                val showRestrictedSettingsStep = remember { isRestrictedSettingsLikely(context) }

                BackHandler(enabled = screen != Screen.MAIN) { screen = Screen.MAIN }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            serviceEnabled = isAccessibilityServiceEnabled(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                // Null while DataStore loads - only show once we know no style was ever stored.
                val showHintStyleOnboarding by settingsViewModel.showHintStyleOnboarding
                    .collectAsStateWithLifecycle()
                if (showHintStyleOnboarding == true) {
                    HintStyleOnboardingDialog(onSelect = settingsViewModel::setQuickJumpHintStyle)
                }

                when (screen) {
                    Screen.MAIN -> MainScreen(
                        serviceEnabled = serviceEnabled,
                        showRestrictedSettingsStep = showRestrictedSettingsStep,
                        onEnableClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                        onOpenAppInfoClick = {
                            startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", packageName, null)
                                )
                            )
                        },
                        settingsState = settingsState,
                        onAppEnabledToggle = settingsViewModel::setAppEnabled,
                        onJumpToFirstChange = settingsViewModel::setJumpToFirst,
                        onJumpToLastChange = settingsViewModel::setJumpToLast,
                        onQuickJumpChange = settingsViewModel::setQuickJump,
                        onQuickJumpHintStyleChange = settingsViewModel::setQuickJumpHintStyle,
                        onClickModifierKeyChange = settingsViewModel::setClickModifierKeyCode,
                        onTouchLockKeyChange = settingsViewModel::setTouchLockKeyCode,
                        onNavigateToTouchLockAppFilter = { screen = Screen.TOUCH_LOCK_APP_FILTER },
                        onFocusHighlightToggle = settingsViewModel::setFocusHighlightEnabled,
                        onNavigateToFocusHighlightAppFilter = { screen = Screen.FOCUS_HIGHLIGHT_APP_FILTER },
                        onScrollTallFocusToggle = settingsViewModel::setScrollTallFocusEnabled,
                        onDpadUpChange = settingsViewModel::setDpadUp,
                        onDpadDownChange = settingsViewModel::setDpadDown,
                        onDpadLeftChange = settingsViewModel::setDpadLeft,
                        onDpadRightChange = settingsViewModel::setDpadRight,
                        onDpadSelectChange = settingsViewModel::setDpadSelect,
                        onDpadModeToggle = settingsViewModel::setDpadModeEnabled,
                        onOpenNotificationsChange = settingsViewModel::setOpenNotifications,
                        onOpenQuickSettingsChange = settingsViewModel::setOpenQuickSettings,
                        onRequestShizukuPermission = settingsViewModel::requestShizukuPermission
                    )
                    Screen.FOCUS_HIGHLIGHT_APP_FILTER -> AppFilterScreen(
                        title = "Focus highlight apps",
                        modeDescription = "Which apps the highlight applies to",
                        mode = settingsState.focusHighlightAppFilterMode,
                        onModeChange = settingsViewModel::setFocusHighlightAppFilterMode,
                        selectedPackages = settingsState.focusHighlightAppList,
                        onSelectedPackagesChange = settingsViewModel::setFocusHighlightAppList,
                        loadInstalledApps = settingsViewModel::loadInstalledApps,
                        onBack = { screen = Screen.MAIN }
                    )
                    Screen.TOUCH_LOCK_APP_FILTER -> AppFilterScreen(
                        title = "Touch lock apps",
                        modeDescription = "Which apps touch lock applies to - in the others, " +
                            "touch keeps working while the lock is on",
                        mode = settingsState.touchLockAppFilterMode,
                        onModeChange = settingsViewModel::setTouchLockAppFilterMode,
                        selectedPackages = settingsState.touchLockAppList,
                        onSelectedPackagesChange = settingsViewModel::setTouchLockAppList,
                        loadInstalledApps = settingsViewModel::loadInstalledApps,
                        onBack = { screen = Screen.MAIN }
                    )
                }
            }
        }
    }
}

// Installers whose installs aren't hit by Android 13+'s restricted settings.
private val STORE_INSTALLERS = setOf(
    "com.android.vending", // Google Play
    "org.fdroid.fdroid",
    "com.looker.droidify", // Droid-ify, an F-Droid client
    "com.machiav3lli.fdroid", // Neo Store, an F-Droid client
    "com.aurora.store",
    "com.amazon.venezia",
    "com.sec.android.app.samsungapps",
    "com.huawei.appmarket"
)

/**
 * Whether Android 13+ is likely greying out the accessibility toggle because the app was
 * sideloaded rather than installed from an app store. A missing or unknown installer counts as
 * sideloaded.
 */
private fun isRestrictedSettingsLikely(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    val source = try {
        context.packageManager.getInstallSourceInfo(context.packageName)
    } catch (_: PackageManager.NameNotFoundException) {
        return true
    }
    if (source.packageSource == PackageInstaller.PACKAGE_SOURCE_STORE) return false
    return source.installingPackageName !in STORE_INSTALLERS
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean {
    var accessibilityEnabled = 0
    val service = context.packageName + "/" + BetterKeyNavAccessibilityService::class.java.canonicalName
    try {
        accessibilityEnabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED
        )
    } catch (_: Settings.SettingNotFoundException) {
        // accessibility is not enabled
    }
    val stringColonSplitter = TextUtils.SimpleStringSplitter(':')
    if (accessibilityEnabled == 1) {
        val settingValue = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        if (settingValue != null) {
            stringColonSplitter.setString(settingValue)
            while (stringColonSplitter.hasNext()) {
                if (stringColonSplitter.next().equals(service, ignoreCase = true)) return true
            }
        }
    }
    return false
}
