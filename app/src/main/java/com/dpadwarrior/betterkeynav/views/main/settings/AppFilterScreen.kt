package com.dpadwarrior.betterkeynav.views.main.settings

import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.dpadwarrior.betterkeynav.accessibility.AppFilterMode

/** Which part of the screen has focus, for the layered Back. */
private enum class FilterFocus { SEARCH, MODE, APP }

/**
 * Dedicated screen (not a dialog) for scoping a feature (focus highlight, touch lock) to specific
 * apps, since the installed-app list can be long - opened from the feature's row in [SettingsList].
 *
 * The first stop is a Search row; Select on it starts typing (BetterKeyNav's Input mode lets
 * remapped keys type normally here) and the list filters live. Selected apps come first under
 * "Selected (n)". While searching, the Mode row and that header are hidden so the
 * first result is one Down away. Back steps out a level at a time: stop typing (keeping the
 * filter), go from a result up to the search, clear the filter, leave.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppFilterScreen(
    feature: AppFilterFeature,
    modeDescription: String,
    mode: AppFilterMode,
    selectedPackages: Set<String>,
    onAction: (SettingsAction) -> Unit,
    loadInstalledApps: suspend () -> List<InstalledApp>,
    onBack: () -> Unit
) {
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var typing by rememberSaveable { mutableStateOf(false) }
    var focus by remember { mutableStateOf<FilterFocus?>(null) }

    val searchRequester = remember { FocusRequester() }
    val fieldRequester = remember { FocusRequester() }
    val firstResultRequester = remember { FocusRequester() }
    // Focus to move once the search row has switched between its row and field forms.
    var pendingFocus by remember { mutableStateOf<FocusRequester?>(searchRequester) }

    LaunchedEffect(Unit) { apps = loadInstalledApps() }

    LaunchedEffect(pendingFocus, apps) {
        val requester = pendingFocus ?: return@LaunchedEffect
        withFrameNanos {}
        if (runCatching { requester.requestFocus() }.getOrDefault(false)) pendingFocus = null
    }

    fun stopTyping(then: FocusRequester = searchRequester) {
        typing = false
        pendingFocus = then
    }

    // With an on-screen keyboard up, the first Back closes the keyboard and never reaches us;
    // treat that as "stop typing" too.
    val imeVisible = WindowInsets.isImeVisible
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible) {
        if (imeWasVisible && !imeVisible && typing) stopTyping()
        imeWasVisible = imeVisible
    }

    BackHandler {
        when {
            typing -> stopTyping()
            focus == FilterFocus.APP && query.isNotEmpty() -> pendingFocus = searchRequester
            query.isNotEmpty() -> query = ""
            else -> onBack()
        }
    }

    val searching = typing || query.isNotEmpty()
    // The selection the list is ordered by. Re-taken only when searching starts or stops, so
    // checking or unchecking an app never moves it (and focus) while the user is on it.
    var pinnedSelection by remember { mutableStateOf(selectedPackages) }
    LaunchedEffect(searching) { pinnedSelection = selectedPackages }
    val toggle: (String) -> Unit = { packageName ->
        onAction(
            SettingsAction.SetAppFilterApps(
                feature,
                if (packageName in selectedPackages) selectedPackages - packageName else selectedPackages + packageName
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(feature.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            item(key = "search") {
                SearchRow(
                    query = query,
                    typing = typing,
                    onQueryChange = { query = it },
                    onStartTyping = { typing = true; pendingFocus = fieldRequester },
                    onStopTyping = { stopTyping() },
                    onDownFromField = { stopTyping(then = firstResultRequester) },
                    rowRequester = searchRequester,
                    fieldRequester = fieldRequester,
                    onFocused = { focus = FilterFocus.SEARCH }
                )
            }
            if (!searching) {
                item(key = "mode") {
                    ModeRow(
                        mode = mode,
                        description = modeDescription,
                        onClick = {
                            onAction(SettingsAction.SetAppFilterMode(feature, mode.other))
                        },
                        onFocused = { focus = FilterFocus.MODE }
                    )
                }
            }

            val currentApps = apps
            if (currentApps == null) {
                item(key = "loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                return@LazyColumn
            }

            val onAppFocused = { focus = FilterFocus.APP }
            if (searching) {
                val results = currentApps
                    .filter { it.matches(query) }
                    .sortedBy { it.packageName !in pinnedSelection }
                if (results.isEmpty()) {
                    item(key = "empty") { SectionLabel("No apps match \"$query\"") }
                }
                appItems(results, selectedPackages, firstResultRequester, toggle, onAppFocused)
            } else {
                val (selectedFirst, others) = currentApps.partition { it.packageName in pinnedSelection }
                if (selectedFirst.isNotEmpty()) {
                    // Counts the rows listed below it (the pinned selection), not the live one.
                    item(key = "selected-header") { SectionLabel("Selected (${selectedFirst.size})") }
                    appItems(selectedFirst, selectedPackages, firstResultRequester, toggle, onAppFocused)
                    item(key = "all-header") { SectionLabel("All apps") }
                    appItems(others, selectedPackages, null, toggle, onAppFocused)
                } else {
                    appItems(others, selectedPackages, firstResultRequester, toggle, onAppFocused)
                }
            }
        }
    }
}

/**
 * The search row is one focus stop in two forms: a plain row showing the query (Select starts
 * typing), and while typing, the text field itself. Enter stops typing. A real D-pad Down from
 * the field goes to the first result, but the help doesn't promise it: an on-screen keyboard
 * swallows Down, and a remapped Down types its letter in Input mode.
 */
@Composable
private fun SearchRow(
    query: String,
    typing: Boolean,
    onQueryChange: (String) -> Unit,
    onStartTyping: () -> Unit,
    onStopTyping: () -> Unit,
    onDownFromField: () -> Unit,
    rowRequester: FocusRequester,
    fieldRequester: FocusRequester,
    onFocused: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var focused by remember { mutableStateOf(false) }
    val shapes = groupedRowShapes(0, 1)
    val rowModifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp)

    if (typing) {
        LaunchedEffect(Unit) { keyboard?.show() }
        Column {
            Box(
                modifier = rowModifier
                    .background(MaterialTheme.colorScheme.surfaceContainer, shapes.shape)
                    .border(3.dp, MaterialTheme.colorScheme.primary, shapes.shape)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onStopTyping() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(fieldRequester)
                        .onFocusChanged { if (it.isFocused) onFocused() }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.nativeKeyEvent.keyCode) {
                                AndroidKeyEvent.KEYCODE_DPAD_DOWN -> { onDownFromField(); true }
                                AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_NUMPAD_ENTER,
                                AndroidKeyEvent.KEYCODE_DPAD_CENTER -> { onStopTyping(); true }
                                else -> false
                            }
                        }
                )
                if (query.isEmpty()) {
                    Text(
                        "Type an app name…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // An on-screen keyboard swallows Down, and a remapped Down types its letter here.
            SearchHint("Back to stop typing, then Down for results")
        }
    } else {
        Row(
            modifier = rowModifier
                .settingsRowContainer(shapes)
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .focusRequester(rowRequester)
                .clickable(onClick = onStartTyping)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("⌕", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Column {
                RowTitle(query.ifEmpty { "Search apps" }, emphasized = focused)
                Text(
                    text = if (query.isEmpty()) "Select to type an app name" else "Select to edit · Back clears it",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SearchHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun ModeRow(mode: AppFilterMode, description: String, onClick: () -> Unit, onFocused: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .settingsRowContainer(groupedRowShapes(0, 1))
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            RowTitle("Applies to", emphasized = focused)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(mode.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 16.dp, bottom = 8.dp)
    )
}

private fun LazyListScope.appItems(
    apps: List<InstalledApp>,
    selectedPackages: Set<String>,
    firstRequester: FocusRequester?,
    onToggle: (String) -> Unit,
    onFocused: () -> Unit
) {
    itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
        val checked = app.packageName in selectedPackages
        var focused by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = RowGap)
                .settingsRowContainer(groupedRowShapes(index, apps.size))
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .then(if (index == 0 && firstRequester != null) Modifier.focusRequester(firstRequester) else Modifier)
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle(app.packageName) })
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                bitmap = remember(app.icon) { app.icon.toBitmap().asImageBitmap() },
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            RowTitle(app.label, emphasized = focused, modifier = Modifier.weight(1f))
            Checkbox(checked = checked, onCheckedChange = null)
        }
    }
}

private fun InstalledApp.matches(query: String): Boolean =
    label.contains(query, ignoreCase = true) || packageName.contains(query, ignoreCase = true)

private val AppFilterMode.label: String
    get() = when (this) {
        AppFilterMode.ALL_EXCEPT_SELECTED -> "All except selected"
        AppFilterMode.ONLY_SELECTED -> "Only selected"
    }

private val AppFilterMode.other: AppFilterMode
    get() = when (this) {
        AppFilterMode.ALL_EXCEPT_SELECTED -> AppFilterMode.ONLY_SELECTED
        AppFilterMode.ONLY_SELECTED -> AppFilterMode.ALL_EXCEPT_SELECTED
    }
