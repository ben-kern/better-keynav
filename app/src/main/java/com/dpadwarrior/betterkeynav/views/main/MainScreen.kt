package com.dpadwarrior.betterkeynav.views.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.main.settings.FocusStop
import com.dpadwarrior.betterkeynav.views.main.settings.FocusStops
import com.dpadwarrior.betterkeynav.views.main.settings.HelpStrip
import com.dpadwarrior.betterkeynav.views.main.settings.SECTION_FIRST_STOPS
import com.dpadwarrior.betterkeynav.views.main.settings.SettingRow
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsAction
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsList
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsState
import com.dpadwarrior.betterkeynav.views.main.settings.StopHelp

private const val DEFAULT_HELP = "Press 1-5 to jump to a section. Select changes a setting."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    serviceEnabled: Boolean,
    showRestrictedSettingsStep: Boolean,
    settingsState: SettingsState,
    stops: FocusStops,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
    pendingFocus: FocusStop? = null,
    onPendingFocusHandled: () -> Unit = {}
) {
    LaunchedEffect(pendingFocus) {
        val stop = pendingFocus ?: return@LaunchedEffect
        // Wait a frame so rows composed in this same pass (e.g. right after the setup card
        // went away) are attached before focus is requested.
        withFrameNanos {}
        if (!stops.request(stop)) stops.request(FocusStop.QUICK_JUMP_KEY)
        onPendingFocusHandled()
    }

    Scaffold(
        modifier = modifier.onPreviewKeyEvent { event -> jumpToSection(event, stops) },
        topBar = { TopAppBar(title = { Text("BetterKeyNav") }) },
        bottomBar = { MainHelpStrip(serviceEnabled, settingsState.appEnabled, stops) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            if (!serviceEnabled) {
                SideEffect {
                    stops.setHelp(
                        FocusStop.SETUP_APP_INFO,
                        StopHelp("In App info, open the ⋮ menu and choose Allow restricted settings.")
                    )
                    stops.setHelp(
                        FocusStop.SETUP_ACCESSIBILITY,
                        StopHelp("In Accessibility settings, open BetterKeyNav and turn it on.")
                    )
                }
                AccessibilitySetupCard(
                    showRestrictedSettingsStep = showRestrictedSettingsStep,
                    onOpenAppInfoClick = { onAction(SettingsAction.OpenAppInfo) },
                    onOpenAccessibilitySettingsClick = { onAction(SettingsAction.OpenAccessibilitySettings) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                    appInfoButtonModifier = Modifier.focusStop(FocusStop.SETUP_APP_INFO, stops),
                    accessibilitySettingsButtonModifier = Modifier.focusStop(FocusStop.SETUP_ACCESSIBILITY, stops)
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                SettingRow(
                    stop = FocusStop.MASTER_SWITCH,
                    stops = stops,
                    title = "BetterKeyNav",
                    summary = if (settingsState.appEnabled) "On - service running" else "Paused - keys work as normal",
                    help = StopHelp("Pauses all BetterKeyNav keys without losing settings."),
                    checked = settingsState.appEnabled,
                    onClick = { onAction(SettingsAction.SetAppEnabled(!settingsState.appEnabled)) }
                )
            }

            SettingsList(state = settingsState, stops = stops, onAction = onAction)
        }
    }
}

@Composable
private fun MainHelpStrip(serviceEnabled: Boolean, appEnabled: Boolean, stops: FocusStops) {
    val focused = stops.focused
    val help = stops.helpFor(focused)
    val isSettingRow = focused != null && focused != FocusStop.SETUP_APP_INFO &&
        focused != FocusStop.SETUP_ACCESSIBILITY && focused != FocusStop.MASTER_SWITCH
    HelpStrip(
        text = help?.text ?: DEFAULT_HELP,
        warning = help?.warning,
        note = when {
            !isSettingRow -> null
            !serviceEnabled -> "Works once BetterKeyNav is turned on"
            !appEnabled -> "BetterKeyNav is paused - turn it on at the top"
            else -> null
        }
    )
}

/**
 * Number keys 1-5 move focus to the first row of that section. Goes by the typed character, so
 * keyboards that need Alt (or Fn) for digits work too. Quick Jump hints never reach here: while
 * a hint session is up the accessibility service consumes every key.
 */
private fun jumpToSection(event: KeyEvent, stops: FocusStops): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val digit = event.nativeKeyEvent.unicodeChar.toChar().digitToIntOrNull() ?: return false
    val stop = SECTION_FIRST_STOPS[digit] ?: return false
    return stops.request(stop)
}

private fun Modifier.focusStop(stop: FocusStop, stops: FocusStops): Modifier =
    onFocusChanged { stops.onFocusChanged(stop, it.isFocused) }
        .focusRequester(stops.requester(stop))

@Preview(showBackground = true, widthDp = 360, heightDp = 400)
@Composable
fun MainScreenPreview() {
    BetterKeyNavTheme {
        MainScreen(
            serviceEnabled = true,
            showRestrictedSettingsStep = false,
            settingsState = SettingsState(),
            stops = remember { FocusStops() },
            onAction = {}
        )
    }
}
