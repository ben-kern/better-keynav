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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsList
import com.dpadwarrior.betterkeynav.views.main.settings.SettingsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    serviceEnabled: Boolean,
    onEnableClick: () -> Unit,
    settingsState: SettingsState,
    onAppEnabledToggle: (Boolean) -> Unit,
    onJumpToFirstChange: (Int?) -> Unit,
    onJumpToLastChange: (Int?) -> Unit,
    onQuickJumpChange: (Int?) -> Unit,
    onQuickJumpHintStyleChange: (QuickJumpHintStyle) -> Unit,
    onClickModifierKeyChange: (Int?) -> Unit,
    onTouchLockKeyChange: (Int?) -> Unit,
    onNavigateToTouchLockAppFilter: () -> Unit,
    onFocusHighlightToggle: (Boolean) -> Unit,
    onNavigateToFocusHighlightAppFilter: () -> Unit,
    onScrollTallFocusToggle: (Boolean) -> Unit,
    onDpadUpChange: (Int?) -> Unit,
    onDpadDownChange: (Int?) -> Unit,
    onDpadLeftChange: (Int?) -> Unit,
    onDpadRightChange: (Int?) -> Unit,
    onDpadSelectChange: (Int?) -> Unit,
    onDpadModeToggle: (Boolean) -> Unit,
    onOpenNotificationsChange: (Int?) -> Unit,
    onOpenQuickSettingsChange: (Int?) -> Unit,
    onRequestShizukuPermission: () -> Unit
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
                Card(
                    onClick = onEnableClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "Accessibility permission needed - click me to open settings",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            SettingsList(
                state = settingsState,
                onAppEnabledToggle = onAppEnabledToggle,
                onJumpToFirstChange = onJumpToFirstChange,
                onJumpToLastChange = onJumpToLastChange,
                onQuickJumpChange = onQuickJumpChange,
                onQuickJumpHintStyleChange = onQuickJumpHintStyleChange,
                onClickModifierKeyChange = onClickModifierKeyChange,
                onTouchLockKeyChange = onTouchLockKeyChange,
                onNavigateToTouchLockAppFilter = onNavigateToTouchLockAppFilter,
                onFocusHighlightToggle = onFocusHighlightToggle,
                onNavigateToFocusHighlightAppFilter = onNavigateToFocusHighlightAppFilter,
                onScrollTallFocusToggle = onScrollTallFocusToggle,
                onDpadUpChange = onDpadUpChange,
                onDpadDownChange = onDpadDownChange,
                onDpadLeftChange = onDpadLeftChange,
                onDpadRightChange = onDpadRightChange,
                onDpadSelectChange = onDpadSelectChange,
                onDpadModeToggle = onDpadModeToggle,
                onOpenNotificationsChange = onOpenNotificationsChange,
                onOpenQuickSettingsChange = onOpenQuickSettingsChange,
                onRequestShizukuPermission = onRequestShizukuPermission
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
            onEnableClick = {},
            settingsState = SettingsState(),
            onAppEnabledToggle = {},
            onJumpToFirstChange = {},
            onJumpToLastChange = {},
            onQuickJumpChange = {},
            onQuickJumpHintStyleChange = {},
            onClickModifierKeyChange = {},
            onTouchLockKeyChange = {},
            onNavigateToTouchLockAppFilter = {},
            onFocusHighlightToggle = {},
            onNavigateToFocusHighlightAppFilter = {},
            onScrollTallFocusToggle = {},
            onDpadUpChange = {},
            onDpadDownChange = {},
            onDpadLeftChange = {},
            onDpadRightChange = {},
            onDpadSelectChange = {},
            onDpadModeToggle = {},
            onOpenNotificationsChange = {},
            onOpenQuickSettingsChange = {},
            onRequestShizukuPermission = {}
        )
    }
}
