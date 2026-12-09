package com.dpadwarrior.betterkeynav.views.main

import android.content.Context
import android.content.Intent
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
import com.dpadwarrior.betterkeynav.views.main.settings.AppFilterFeature
import com.dpadwarrior.betterkeynav.views.main.settings.AppFilterScreen
import com.dpadwarrior.betterkeynav.views.main.settings.FocusStops
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsAction
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsViewModel

private enum class Screen(val feature: AppFilterFeature? = null) {
    MAIN,
    FOCUS_HIGHLIGHT_APP_FILTER(AppFilterFeature.FOCUS_HIGHLIGHT),
    TOUCH_LOCK_APP_FILTER(AppFilterFeature.TOUCH_LOCK)
}

private val AppFilterFeature.screen: Screen
    get() = Screen.entries.first { it.feature == this }

private val AppFilterFeature.modeDescription: String
    get() = when (this) {
        AppFilterFeature.FOCUS_HIGHLIGHT -> "Which apps the highlight applies to"
        AppFilterFeature.TOUCH_LOCK -> "Which apps touch lock applies to - in the others, " +
            "touch keeps working while the lock is on"
    }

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
                val stops = remember { FocusStops() }
                val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
                // Android 13+ can grey out the service toggle for apps installed from an APK file.
                // Whether it did depends on how the installer worked, which we can't reliably
                // tell, so every 13+ user sees the (conditionally worded) restricted settings step.
                val showRestrictedSettingsStep = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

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

                val onAction: (SettingsAction) -> Unit = { action ->
                    when (action) {
                        is SettingsAction.OpenAppFilter -> screen = action.feature.screen
                        SettingsAction.OpenAccessibilitySettings ->
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        SettingsAction.OpenAppInfo -> startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", packageName, null)
                            )
                        )
                        else -> settingsViewModel.onAction(action)
                    }
                }

                when (val current = screen) {
                    Screen.MAIN -> MainScreen(
                        serviceEnabled = serviceEnabled,
                        showRestrictedSettingsStep = showRestrictedSettingsStep,
                        settingsState = settingsState,
                        stops = stops,
                        onAction = onAction
                    )
                    else -> {
                        val feature = checkNotNull(current.feature)
                        AppFilterScreen(
                            feature = feature,
                            modeDescription = feature.modeDescription,
                            mode = settingsState.appFilterMode(feature),
                            selectedPackages = settingsState.appFilterApps(feature),
                            onAction = onAction,
                            loadInstalledApps = settingsViewModel::loadInstalledApps,
                            onBack = { screen = Screen.MAIN }
                        )
                    }
                }
            }
        }
    }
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
