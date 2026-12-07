package com.dpadwarrior.betterkeynav.views.main.settings

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.accessibility.hints.ClickModifier
import com.dpadwarrior.betterkeynav.shizuku.ShizukuState
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.dpadFocusHighlight

@Composable
fun SettingsList(
    state: SettingsState,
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
    Column {
        ListItem(
            headlineContent = { Text("Enable BetterKeyNav") },
            supportingContent = { Text("Turn on/off the helper functionalities") },
            trailingContent = {
                Switch(
                    checked = state.appEnabled,
                    onCheckedChange = onAppEnabledToggle,
                    modifier = Modifier.dpadFocusHighlight()
                )
            }
        )
        HorizontalDivider()
        FocusHighlightListItem(
            enabled = state.focusHighlightEnabled,
            onToggle = onFocusHighlightToggle,
            onNavigate = onNavigateToFocusHighlightAppFilter
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Scroll through tall items") },
            supportingContent = {
                Text(
                    "When the focused item runs off the screen, D-pad up/down scrolls to show " +
                        "the rest of it before moving on"
                )
            },
            trailingContent = {
                Switch(
                    checked = state.scrollTallFocusEnabled,
                    onCheckedChange = onScrollTallFocusToggle,
                    modifier = Modifier.dpadFocusHighlight()
                )
            }
        )
        HorizontalDivider()
        Text(
            text = "Universal settings",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        KeyBindingListItem(
            label = "Jump to first element",
            keyCode = state.jumpToFirst,
            onChange = onJumpToFirstChange
        )
        HorizontalDivider()
        KeyBindingListItem(
            label = "Jump to last element",
            keyCode = state.jumpToLast,
            onChange = onJumpToLastChange
        )
        HorizontalDivider()
        KeyBindingListItem(
            label = "Quick Jump",
            description = "Labels every focusable or clickable element on screen - type its key " +
                "to jump straight to it",
            keyCode = state.quickJump,
            onChange = onQuickJumpChange
        )
        HorizontalDivider()
        KeyBindingListItem(
            label = "Click mode modifier",
            description = clickModifierDescription(state.clickModifierKeyCode, state.quickJumpHintStyle),
            keyCode = state.clickModifierKeyCode,
            onChange = onClickModifierKeyChange
        )
        HorizontalDivider()
        KeyBindingListItem(
            label = "Touch lock",
            description = "Long-press this key to block or unblock the touchscreen. A short " +
                "press still does what the key normally does",
            keyCode = state.touchLockKeyCode,
            onChange = onTouchLockKeyChange
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Touch lock apps") },
            supportingContent = {
                Text(appFilterSummary(state.touchLockAppFilterMode, state.touchLockAppList.size))
            },
            modifier = Modifier.clickable(onClick = onNavigateToTouchLockAppFilter)
        )
        HorizontalDivider()
        QuickJumpHintStyleListItem(
            style = state.quickJumpHintStyle,
            onChange = onQuickJumpHintStyleChange
        )
        HorizontalDivider()
        Text(
            text = "D-pad remapping",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        ListItem(
            headlineContent = { Text("Enable D-pad remapping") },
            supportingContent = { Text("Master switch for the bindings below - turn off without losing them") },
            trailingContent = {
                Switch(
                    checked = state.dpadModeEnabled,
                    onCheckedChange = onDpadModeToggle,
                    modifier = Modifier.dpadFocusHighlight()
                )
            }
        )
        HorizontalDivider()
        if (state.shizukuState == ShizukuState.CONNECTING) {
            // Normally only visible for a moment. If it sticks, the key service isn't starting
            // and remapped keys do nothing - say so instead of leaving the user guessing.
            ListItem(
                headlineContent = { Text("Starting Shizuku key service…") },
                supportingContent = {
                    Text(
                        "Remapped keys won't do anything until it's running. If this doesn't go " +
                            "away, check your Shizuku version (13.6.0 is known to break this - see the README)."
                    )
                }
            )
            HorizontalDivider()
        }
        if (state.shizukuState == ShizukuState.READY || state.shizukuState == ShizukuState.CONNECTING) {
            KeyBindingListItem(
                label = "Map key to D-pad Up",
                keyCode = state.dpadUp,
                onChange = onDpadUpChange
            )
            HorizontalDivider()
            KeyBindingListItem(
                label = "Map key to D-pad Down",
                keyCode = state.dpadDown,
                onChange = onDpadDownChange
            )
            HorizontalDivider()
            KeyBindingListItem(
                label = "Map key to D-pad Left",
                keyCode = state.dpadLeft,
                onChange = onDpadLeftChange
            )
            HorizontalDivider()
            KeyBindingListItem(
                label = "Map key to D-pad Right",
                keyCode = state.dpadRight,
                onChange = onDpadRightChange
            )
            HorizontalDivider()
            KeyBindingListItem(
                label = "Map key to D-pad Select",
                keyCode = state.dpadSelect,
                onChange = onDpadSelectChange
            )
            HorizontalDivider()
        } else {
            ListItem(
                headlineContent = { Text("Requires Shizuku") },
                supportingContent = {
                    Text(
                        if (state.shizukuState == ShizukuState.NEEDS_PERMISSION) {
                            "Grant BetterKeyNav access to Shizuku to enable D-pad remapping"
                        } else {
                            "Install and activate Shizuku (via wireless debugging or root) to enable D-pad remapping"
                        }
                    )
                },
                trailingContent = {
                    if (state.shizukuState == ShizukuState.NEEDS_PERMISSION) {
                        TextButton(onClick = onRequestShizukuPermission) { Text("Grant") }
                    }
                }
            )
            HorizontalDivider()
        }
        Text(
            text = "System",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        KeyBindingListItem(
            label = "Open notifications",
            keyCode = state.openNotifications,
            onChange = onOpenNotificationsChange
        )
        HorizontalDivider()
        KeyBindingListItem(
            label = "Open quick settings",
            keyCode = state.openQuickSettings,
            onChange = onOpenQuickSettingsChange
        )
        HorizontalDivider()
    }
}

@Preview(showBackground = true, name = "All disabled")
@Composable
private fun SettingsListPreviewDisabled() {
    BetterKeyNavTheme {
        SettingsList(
            state = SettingsState(),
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

@Preview(showBackground = true, name = "With bindings")
@Composable
private fun SettingsListPreviewWithBindings() {
    BetterKeyNavTheme {
        SettingsList(
            state = SettingsState(
                focusHighlightEnabled = true,
                jumpToFirst = AndroidKeyEvent.KEYCODE_POUND,
                jumpToLast = AndroidKeyEvent.KEYCODE_0,
                dpadUp = AndroidKeyEvent.KEYCODE_W,
                dpadDown = AndroidKeyEvent.KEYCODE_S,
                dpadLeft = AndroidKeyEvent.KEYCODE_A,
                dpadRight = AndroidKeyEvent.KEYCODE_D,
                dpadSelect = AndroidKeyEvent.KEYCODE_SPACE,
                quickJumpHintStyle = QuickJumpHintStyle.LETTERS,
                shizukuState = ShizukuState.READY
            ),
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

@Preview(showBackground = true, name = "Shizuku needs permission")
@Composable
private fun SettingsListPreviewShizukuNeedsPermission() {
    BetterKeyNavTheme {
        SettingsList(
            state = SettingsState(shizukuState = ShizukuState.NEEDS_PERMISSION),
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

/**
 * Like a [ListItem] with a headline/supporting text and a trailing [Switch], but the row and
 * the switch are two separate D-pad focus targets: the text area (left of the switch) opens the
 * per-app filter screen, the switch toggles the feature. A single full-width clickable ListItem
 * makes the switch unreachable by D-pad because it sits inside the row's own focus bounds.
 */
@Composable
private fun FocusHighlightListItem(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onNavigate: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onNavigate)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Show focus highlight", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Draws a border around the focused item, for devices whose skin hides it - " +
                    "tap to choose which apps this applies to",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier
                .padding(end = 16.dp)
                .dpadFocusHighlight()
        )
    }
}

@Composable
private fun KeyBindingListItem(
    label: String,
    keyCode: Int?,
    onChange: (Int?) -> Unit,
    description: String? = null
) {
    var showDialog by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text(label) },
        supportingContent = description?.let { { Text(it) } },
        trailingContent = {
            Text(
                text = keyCode
                    ?.let { AndroidKeyEvent.keyCodeToString(it).removePrefix("KEYCODE_") }
                    ?: "Disabled",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        modifier = Modifier.clickable { showDialog = true }
    )

    if (showDialog) {
        KeyBindingDialog(
            currentKeyCode = keyCode,
            onDismiss = { showDialog = false },
            onConfirm = { newKeyCode ->
                onChange(newKeyCode)
                showDialog = false
            }
        )
    }
}

private fun clickModifierDescription(keyCode: Int?, hintStyle: QuickJumpHintStyle): String {
    val base = "Hold this key during Quick Jump to click a hinted element instead of focusing it. " +
        "Shift works best"
    return if (hintStyle == QuickJumpHintStyle.NUMBERS && ClickModifier.conflictsWithNumberHints(keyCode)) {
        "$base. Warning: many hardware keyboards need Alt to type digits, so with Numbers hints " +
            "every pick would click - choose another key or switch to Letters"
    } else {
        base
    }
}

private val QuickJumpHintStyle.label: String
    get() = when (this) {
        QuickJumpHintStyle.NUMBERS -> "Numbers"
        QuickJumpHintStyle.LETTERS -> "Letters"
    }

@Composable
private fun QuickJumpHintStyleListItem(
    style: QuickJumpHintStyle,
    onChange: (QuickJumpHintStyle) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        ListItem(
            headlineContent = { Text("Quick Jump hint style") },
            supportingContent = {
                Text(
                    "Numbers (0-9, 10 per page) or letters (A-Z, 26 per page) - letters suit QWERTY " +
                        "hardware keyboards better. Keys remapped to D-pad are skipped, since " +
                        "they browse between pages"
                )
            },
            trailingContent = {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            modifier = Modifier.clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            QuickJumpHintStyle.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun appFilterSummary(mode: AppFilterMode, count: Int): String = when {
    mode == AppFilterMode.ALL_EXCEPT_SELECTED && count == 0 -> "Applies in all apps"
    mode == AppFilterMode.ALL_EXCEPT_SELECTED -> "Applies in all apps except $count selected"
    count == 0 -> "Applies in no apps - select some"
    else -> "Applies only in $count selected app${if (count == 1) "" else "s"}"
}
