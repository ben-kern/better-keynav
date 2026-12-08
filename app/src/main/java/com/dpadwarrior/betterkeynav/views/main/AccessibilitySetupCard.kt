package com.dpadwarrior.betterkeynav.views.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme
import com.dpadwarrior.betterkeynav.views.dpadFocusHighlight

/**
 * Shown while the accessibility service is off. Normally a single tappable card that opens
 * Accessibility settings.
 *
 * With [showRestrictedSettingsStep] (Android 13+, installed outside an app store) it becomes two
 * numbered steps, since Android greys out the service toggle for sideloaded apps until "Allow
 * restricted settings" is chosen on the app's App info page. There's no public API to tell
 * whether that's been done, so step 1 is always shown; the whole card goes away once the service
 * is enabled.
 */
@Composable
fun AccessibilitySetupCard(
    showRestrictedSettingsStep: Boolean,
    onOpenAppInfoClick: () -> Unit,
    onOpenAccessibilitySettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.errorContainer
    )

    if (!showRestrictedSettingsStep) {
        Card(
            onClick = onOpenAccessibilitySettingsClick,
            modifier = modifier.fillMaxWidth(),
            colors = colors
        ) {
            Text(
                text = "Accessibility permission needed - click me to open settings",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        return
    }

    Card(modifier = modifier.fillMaxWidth(), colors = colors) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Accessibility permission needed",
                style = MaterialTheme.typography.titleSmall
            )
            SetupStep(
                text = "1. Android blocks Accessibility access for apps installed outside an " +
                    "app store. On App info, open the three-dot menu at the top right and " +
                    "choose Allow restricted settings. If it's not there yet, try step 2 " +
                    "once, then come back.",
                buttonLabel = "Open App info",
                onClick = onOpenAppInfoClick
            )
            SetupStep(
                text = "2. Turn on BetterKeyNav in Accessibility settings.",
                buttonLabel = "Open Accessibility settings",
                onClick = onOpenAccessibilitySettingsClick
            )
        }
    }
}

@Composable
private fun SetupStep(text: String, buttonLabel: String, onClick: () -> Unit) {
    Column {
        Text(text = text, style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = onClick, modifier = Modifier.dpadFocusHighlight()) {
            Text(buttonLabel)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AccessibilitySetupCardPreview() {
    BetterKeyNavTheme {
        AccessibilitySetupCard(
            showRestrictedSettingsStep = false,
            onOpenAppInfoClick = {},
            onOpenAccessibilitySettingsClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccessibilitySetupCardRestrictedPreview() {
    BetterKeyNavTheme {
        AccessibilitySetupCard(
            showRestrictedSettingsStep = true,
            onOpenAppInfoClick = {},
            onOpenAccessibilitySettingsClick = {}
        )
    }
}
