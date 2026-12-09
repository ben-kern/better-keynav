package com.dpadwarrior.betterkeynav.views.main.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.views.dpadFocusHighlight

private val RowShape = RoundedCornerShape(12.dp)

/** Alpha for rows below a paused master switch: still editable, visibly not in effect. */
private const val DIMMED_ALPHA = 0.45f

/**
 * One settings row = exactly one D-pad focus stop. Title plus at most a one-line [summary] on
 * the left, [trailing] (a key chip, switch or value) on the right; the longer explanation lives
 * in [help] and is shown in the [HelpStrip] while the row is focused.
 *
 * With [checked] set the row is a switch: Select anywhere on it toggles, and the [Switch] itself
 * is drawn but not separately focusable.
 *
 * A row that isn't [enabled] is dimmed and ignores Select, but stays focusable so the D-pad can
 * still land on it and the help strip can say why it's off.
 */
@Composable
fun SettingRow(
    stop: FocusStop,
    stops: FocusStops,
    title: String,
    help: StopHelp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    checked: Boolean? = null,
    dimmed: Boolean = false,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {}
) {
    SideEffect { stops.setHelp(stop, help) }

    val action = if (checked != null) {
        Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = { if (enabled) onClick() })
    } else {
        Modifier.clickable { if (enabled) onClick() }
    }.semantics { if (!enabled) disabled() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .dpadFocusHighlight(RowShape)
            .onFocusChanged { stops.onFocusChanged(stop, it.isFocused) }
            .focusRequester(stops.requester(stop))
            .then(action)
            .heightIn(min = 52.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .alpha(if (dimmed || !enabled) DIMMED_ALPHA else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (checked != null) {
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        } else {
            trailing()
        }
    }
}

/** A row showing the key bound to [target]; Select opens the binding dialog via [onEdit]. */
@Composable
fun KeyBindingRow(
    target: KeyBindingTarget,
    state: SettingsState,
    stops: FocusStops,
    title: String,
    help: String,
    onEdit: (KeyBindingTarget) -> Unit,
    dimmed: Boolean = false
) {
    val conflict = state.conflicts[target]
    val warning = when {
        conflict != null -> "Also used by ${conflict.label}"
        target == KeyBindingTarget.CLICK_MODIFIER && state.clickModifierTypesDigits ->
            "Alt also types digits, so with Numbers hints every pick would click"
        else -> null
    }
    val keyCode = state.keyCodeFor(target)
    SettingRow(
        stop = target.stop,
        stops = stops,
        title = title,
        help = StopHelp(help, warning),
        onClick = { onEdit(target) },
        dimmed = dimmed
    ) {
        KeyChip(keyCode, warning = warning != null)
    }
}

/** A row that opens a sub-screen, with its current state as the one-line summary. */
@Composable
fun LinkRow(
    stop: FocusStop,
    stops: FocusStops,
    title: String,
    summary: String,
    help: String,
    onClick: () -> Unit,
    dimmed: Boolean = false
) {
    SettingRow(
        stop = stop,
        stops = stops,
        title = title,
        summary = summary,
        help = StopHelp(help),
        onClick = onClick,
        dimmed = dimmed
    ) {
        Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * A numbered group of rows. The number is the key that jumps focus to the section's first row,
 * so it's drawn as a badge next to the title.
 */
@Composable
fun SettingsSection(
    number: Int,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        content()
    }
}

val KeyBindingTarget.stop: FocusStop
    get() = when (this) {
        KeyBindingTarget.QUICK_JUMP -> FocusStop.QUICK_JUMP_KEY
        KeyBindingTarget.CLICK_MODIFIER -> FocusStop.CLICK_MODIFIER
        KeyBindingTarget.JUMP_TO_FIRST -> FocusStop.JUMP_TO_FIRST
        KeyBindingTarget.JUMP_TO_LAST -> FocusStop.JUMP_TO_LAST
        KeyBindingTarget.TOUCH_LOCK -> FocusStop.TOUCH_LOCK_KEY
        KeyBindingTarget.DPAD_UP -> FocusStop.DPAD_UP
        KeyBindingTarget.DPAD_DOWN -> FocusStop.DPAD_DOWN
        KeyBindingTarget.DPAD_LEFT -> FocusStop.DPAD_LEFT
        KeyBindingTarget.DPAD_RIGHT -> FocusStop.DPAD_RIGHT
        KeyBindingTarget.DPAD_SELECT -> FocusStop.DPAD_SELECT
        KeyBindingTarget.OPEN_NOTIFICATIONS -> FocusStop.OPEN_NOTIFICATIONS
        KeyBindingTarget.OPEN_QUICK_SETTINGS -> FocusStop.OPEN_QUICK_SETTINGS
    }
