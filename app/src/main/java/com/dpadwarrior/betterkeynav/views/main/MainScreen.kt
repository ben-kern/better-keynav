package com.dpadwarrior.betterkeynav.views.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsAction
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsList
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    serviceEnabled: Boolean,
    showRestrictedSettingsStep: Boolean,
    settingsState: SettingsState,
    onAction: (SettingsAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BetterKeyNav") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            if (!serviceEnabled) {
                AccessibilitySetupCard(
                    showRestrictedSettingsStep = showRestrictedSettingsStep,
                    onOpenAppInfoClick = { onAction(SettingsAction.OpenAppInfo) },
                    onOpenAccessibilitySettingsClick = { onAction(SettingsAction.OpenAccessibilitySettings) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            SettingsList(
                state = settingsState,
                onAction = onAction
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    BetterKeyNavTheme {
        MainScreen(
            serviceEnabled = false,
            showRestrictedSettingsStep = false,
            settingsState = SettingsState(),
            onAction = {}
        )
    }
}
