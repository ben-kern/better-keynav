package com.dpadwarrior.betterkeynav.views.main.settings

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode
import com.dpadwarrior.betterkeynav.accessibility.QuickJumpHintStyle
import com.dpadwarrior.betterkeynav.shizuku.ShizukuState
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme

/**
 * The numbered settings sections, one D-pad focus stop per row. Rows below a paused master
 * switch are dimmed but stay editable.
 */
@Composable
fun SettingsList(
    state: SettingsState,
    stops: FocusStops,
    onAction: (SettingsAction) -> Unit
) {
    var editing by remember { mutableStateOf<KeyBindingTarget?>(null) }
    val onEdit: (KeyBindingTarget) -> Unit = { editing = it }
    val dimmed = !state.appEnabled

    Column {
        SettingsSection(number = 1, title = "Quick Jump") {
            KeyBindingRow(
                target = KeyBindingTarget.QUICK_JUMP,
                state = state,
                stops = stops,
                title = "Trigger key",
                help = "Labels everything on screen; type a label to jump there.",
                onEdit = onEdit,
                dimmed = dimmed
            )
            SettingRow(
                stop = FocusStop.HINT_STYLE,
                stops = stops,
                title = "Hint style",
                help = StopHelp(
                    "Numbers 0-9, or Letters A-Z (best on QWERTY). Select switches.",
                    warning = "Alt click modifier also types digits".takeIf { state.clickModifierTypesDigits }
                ),
                onClick = { onAction(SettingsAction.SetHintStyle(state.quickJumpHintStyle.other)) },
                dimmed = dimmed
            ) {
                Text(
                    text = state.quickJumpHintStyle.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            KeyBindingRow(
                target = KeyBindingTarget.CLICK_MODIFIER,
                state = state,
                stops = stops,
                title = "Click modifier",
                help = "Hold while typing a label to click it. Shift works best.",
                onEdit = onEdit,
                dimmed = dimmed
            )
        }

        SettingsSection(number = 2, title = "Navigation") {
            KeyBindingRow(
                target = KeyBindingTarget.JUMP_TO_FIRST,
                state = state,
                stops = stops,
                title = "Jump to first",
                help = "Moves focus to the first item on screen.",
                onEdit = onEdit,
                dimmed = dimmed
            )
            KeyBindingRow(
                target = KeyBindingTarget.JUMP_TO_LAST,
                state = state,
                stops = stops,
                title = "Jump to last",
                help = "Moves focus to the last item on screen.",
                onEdit = onEdit,
                dimmed = dimmed
            )
            SettingRow(
                stop = FocusStop.SCROLL_TALL_FOCUS,
                stops = stops,
                title = "Scroll through tall items",
                help = StopHelp(
                    "Up/Down reveal the rest of a tall item before moving on."
                ),
                checked = state.scrollTallFocusEnabled,
                onClick = { onAction(SettingsAction.SetScrollTallFocus(!state.scrollTallFocusEnabled)) },
                dimmed = dimmed
            )
            SettingRow(
                stop = FocusStop.FOCUS_HIGHLIGHT,
                stops = stops,
                title = "Focus highlight",
                help = StopHelp("Draws a border around the focused item."),
                checked = state.focusHighlightEnabled,
                onClick = { onAction(SettingsAction.SetFocusHighlight(!state.focusHighlightEnabled)) },
                dimmed = dimmed
            )
            LinkRow(
                stop = FocusStop.FOCUS_HIGHLIGHT_APPS,
                stops = stops,
                title = "Focus highlight apps",
                summary = appFilterSummary(state.focusHighlightAppFilterMode, state.focusHighlightAppList.size),
                help = "Choose which apps get the focus highlight.",
                onClick = { onAction(SettingsAction.OpenAppFilter(AppFilterFeature.FOCUS_HIGHLIGHT)) },
                dimmed = dimmed || !state.focusHighlightEnabled
            )
        }

        SettingsSection(number = 3, title = "Touch lock") {
            KeyBindingRow(
                target = KeyBindingTarget.TOUCH_LOCK,
                state = state,
                stops = stops,
                title = "Long-press key",
                help = "Hold to lock or unlock the touchscreen. A tap works as usual.",
                onEdit = onEdit,
                dimmed = dimmed
            )
            LinkRow(
                stop = FocusStop.TOUCH_LOCK_APPS,
                stops = stops,
                title = "Touch lock apps",
                summary = appFilterSummary(state.touchLockAppFilterMode, state.touchLockAppList.size),
                help = "Choose which apps touch lock applies to.",
                onClick = { onAction(SettingsAction.OpenAppFilter(AppFilterFeature.TOUCH_LOCK)) },
                dimmed = dimmed
            )
        }

        SettingsSection(number = 4, title = "D-pad remapping") {
            DpadSection(state = state, stops = stops, onAction = onAction, onEdit = onEdit, dimmed = dimmed)
        }

        SettingsSection(number = 5, title = "System shortcuts") {
            KeyBindingRow(
                target = KeyBindingTarget.OPEN_NOTIFICATIONS,
                state = state,
                stops = stops,
                title = "Open notifications",
                help = "Pulls down the notification shade from anywhere.",
                onEdit = onEdit,
                dimmed = dimmed
            )
            KeyBindingRow(
                target = KeyBindingTarget.OPEN_QUICK_SETTINGS,
                state = state,
                stops = stops,
                title = "Open quick settings",
                help = "Opens quick settings from anywhere.",
                onEdit = onEdit,
                dimmed = dimmed
            )
        }
    }

    editing?.let { target ->
        KeyBindingDialog(
            target = target,
            currentKeyCode = state.keyCodeFor(target),
            warningFor = { state.keyWarning(target, it) },
            onDismiss = { editing = null },
            onConfirm = { keyCode ->
                onAction(SettingsAction.SetKey(target, keyCode))
                editing = null
            }
        )
    }
}

/** The first row of each numbered section, for the 1-5 jump keys. */
val SECTION_FIRST_STOPS = mapOf(
    1 to FocusStop.QUICK_JUMP_KEY,
    2 to FocusStop.JUMP_TO_FIRST,
    3 to FocusStop.TOUCH_LOCK_KEY,
    4 to FocusStop.DPAD_MODE,
    5 to FocusStop.OPEN_NOTIFICATIONS
)

private val QuickJumpHintStyle.label: String
    get() = when (this) {
        QuickJumpHintStyle.NUMBERS -> "Numbers"
        QuickJumpHintStyle.LETTERS -> "Letters"
    }

private val QuickJumpHintStyle.other: QuickJumpHintStyle
    get() = when (this) {
        QuickJumpHintStyle.NUMBERS -> QuickJumpHintStyle.LETTERS
        QuickJumpHintStyle.LETTERS -> QuickJumpHintStyle.NUMBERS
    }

fun appFilterSummary(mode: AppFilterMode, count: Int): String = when {
    mode == AppFilterMode.ALL_EXCEPT_SELECTED && count == 0 -> "All apps"
    mode == AppFilterMode.ALL_EXCEPT_SELECTED -> "All apps except $count"
    count == 0 -> "No apps - select some"
    else -> "Only $count app${if (count == 1) "" else "s"}"
}

@Preview(showBackground = true, name = "Defaults")
@Composable
private fun SettingsListPreview() {
    BetterKeyNavTheme {
        SettingsList(state = SettingsState(), stops = remember { FocusStops() }, onAction = {})
    }
}

@Preview(showBackground = true, name = "With bindings and a conflict", heightDp = 1200)
@Composable
private fun SettingsListPreviewWithBindings() {
    BetterKeyNavTheme {
        val state = SettingsState(
            focusHighlightEnabled = true,
            quickJump = AndroidKeyEvent.KEYCODE_M,
            touchLockKeyCode = AndroidKeyEvent.KEYCODE_M,
            clickModifierKeyCode = AndroidKeyEvent.KEYCODE_ALT_LEFT,
            jumpToFirst = AndroidKeyEvent.KEYCODE_POUND,
            dpadUp = AndroidKeyEvent.KEYCODE_I,
            dpadDown = AndroidKeyEvent.KEYCODE_K,
            dpadLeft = AndroidKeyEvent.KEYCODE_J,
            dpadRight = AndroidKeyEvent.KEYCODE_L,
            dpadSelect = AndroidKeyEvent.KEYCODE_SPACE,
            shizukuState = ShizukuState.READY
        )
        SettingsList(
            state = state.copy(conflicts = KeyConflicts.find(state.keyBindings)),
            stops = remember { FocusStops() },
            onAction = {}
        )
    }
}
