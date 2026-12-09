package com.dpadwarrior.betterkeynav.views.main.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.R
import com.dpadwarrior.betterkeynav.views.dpadFocusContainer

/** Alpha for rows below a paused master switch: still editable, visibly not in effect. */
private const val DIMMED_ALPHA = 0.45f

/**
 * What a focused row morphs to: rounder than any resting corner in a group (whose outer corners
 * are the group's large radius and inner corners small), so focus reads as a shape change too.
 */
private val FocusedRowShape = RoundedCornerShape(28.dp)

/** The shapes of the row being composed, from its position in its [SettingsSection]. */
private val LocalRowShapes = compositionLocalOf<ListItemShapes?> { null }

/**
 * A grouped-list row container (Android 16 Settings style): a neutral surfaceContainer tile whose
 * corners follow its place in the group ([shapes]), plus the shared D-pad focus treatment
 * ([dpadFocusContainer]) morphing to [FocusedRowShape]. Used by every row on the settings and app
 * filter screens.
 */
@Composable
fun Modifier.settingsRowContainer(shapes: ListItemShapes = currentRowShapes()): Modifier =
    dpadFocusContainer(
        restShape = shapes.shape,
        focusedShape = FocusedRowShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )

/** Shapes for row [index] of a group of [count] rows. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun groupedRowShapes(index: Int, count: Int): ListItemShapes = ListItemDefaults.segmentedShapes(index, count)

@Composable
private fun currentRowShapes(): ListItemShapes = LocalRowShapes.current ?: groupedRowShapes(0, 1)

/** Spacing between the rows of a group. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val RowGap = ListItemDefaults.SegmentedGap

/**
 * One settings row = exactly one D-pad focus stop. Title, then an optional [description] and
 * [warning] under it on the left; [trailing] (a key, switch or value) on the right. The focused
 * row's title goes one weight heavier; the heavier version's width is reserved, so the title
 * never reflows.
 *
 * With [checked] set the row is a switch: Select anywhere on it toggles, and the [Switch] itself
 * is drawn (with a check or close icon, so its state doesn't rely on color) but not separately
 * focusable.
 *
 * A row that isn't [enabled] is dimmed and ignores Select, but stays focusable so the D-pad can
 * still land on it and its description can say why it's off.
 */
@Composable
fun SettingRow(
    stop: FocusStop,
    stops: FocusStops,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    warning: String? = null,
    checked: Boolean? = null,
    dimmed: Boolean = false,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    val action = if (checked != null) {
        Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = { if (enabled) onClick() })
    } else {
        Modifier.clickable { if (enabled) onClick() }
    }.semantics { if (!enabled) disabled() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .settingsRowContainer()
            .onFocusChanged {
                focused = it.isFocused
                stops.onFocusChanged(stop, it.isFocused)
            }
            .focusRequester(stops.requester(stop))
            .then(action)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .alpha(if (dimmed || !enabled) DIMMED_ALPHA else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            RowTitle(title, emphasized = focused)
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (warning != null) WarningText(warning)
        }
        if (checked != null) {
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                thumbContent = {
                    Icon(
                        painter = painterResource(if (checked) R.drawable.ic_check else R.drawable.ic_close),
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            )
        } else {
            trailing()
        }
    }
}

/**
 * A row title that goes heavier while [emphasized]. An invisible copy in the heavier weight
 * reserves its width, so the switch never reflows or re-ellipsizes the title. SemiBold rather
 * than bodyLargeEmphasized's Medium: on the Titan 2's system font Medium renders like Regular.
 */
@Composable
fun RowTitle(text: String, emphasized: Boolean, modifier: Modifier = Modifier) {
    val regular = MaterialTheme.typography.bodyLarge
    val heavy = regular.copy(fontWeight = FontWeight.SemiBold)
    Box(modifier = modifier) {
        Text(text = text, style = heavy, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.alpha(0f))
        Text(
            text = text,
            style = if (emphasized) heavy else regular,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** A conflict or clash warning: the one place rows use a container color (errorContainer). */
@Composable
private fun WarningText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier
            .padding(top = 4.dp)
            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

/** A row showing the key bound to [target]; Select opens the binding dialog via [onEdit]. */
@Composable
fun KeyBindingRow(
    target: KeyBindingTarget,
    state: SettingsState,
    stops: FocusStops,
    title: String,
    description: String,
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
    SettingRow(
        stop = target.stop,
        stops = stops,
        title = title,
        description = description,
        warning = warning,
        onClick = { onEdit(target) },
        dimmed = dimmed
    ) {
        KeyLabel(state.keyCodeFor(target), warning = warning != null)
    }
}

/** A row that opens a sub-screen, with its current state ([summary]) under the title. */
@Composable
fun LinkRow(
    stop: FocusStop,
    stops: FocusStops,
    title: String,
    summary: String,
    onClick: () -> Unit,
    dimmed: Boolean = false
) {
    SettingRow(
        stop = stop,
        stops = stops,
        title = title,
        description = summary,
        onClick = onClick,
        dimmed = dimmed
    ) {
        Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Collects the rows of a [SettingsSection], so each can be given its place in the group. */
class SectionScope internal constructor() {
    internal val rows = mutableListOf<@Composable () -> Unit>()

    fun row(content: @Composable () -> Unit) {
        rows += content
    }
}

/**
 * A group of rows in one rounded container: each row is its own tile, with small gaps between
 * them and the larger corner radius only at the top and bottom of the group. [title], if given,
 * is an emphasized header in the primary color.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSection(
    title: String?,
    modifier: Modifier = Modifier,
    content: SectionScope.() -> Unit
) {
    val rows = SectionScope().apply(content).rows
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 8.dp)
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(RowGap)
        ) {
            rows.forEachIndexed { index, row ->
                CompositionLocalProvider(LocalRowShapes provides groupedRowShapes(index, rows.size)) { row() }
            }
        }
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
