package com.dpadwarrior.betterkeynav.views.main.settings

import android.view.KeyEvent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme

/**
 * A bound key drawn as a small outlined keycap ("Alt", "M"), or plain "Not set" text with no
 * keycap when nothing is bound (a "—" in a keycap read as the minus key). [warning] outlines it
 * in the error color, for a key that's also bound to something else.
 */
@Composable
fun KeyChip(
    keyCode: Int?,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge
) {
    if (keyCode == null) {
        Text(
            text = "Not set",
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = modifier
        )
        return
    }
    val color = if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 36.dp)
            .border(1.dp, color.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = (if (warning) "⚠ " else "") + KeyNames.of(keyCode),
            style = textStyle,
            color = color,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KeyChipPreview() {
    BetterKeyNavTheme {
        Row {
            KeyChip(KeyEvent.KEYCODE_ALT_LEFT, Modifier.padding(4.dp))
            KeyChip(KeyEvent.KEYCODE_M, Modifier.padding(4.dp), warning = true)
            KeyChip(null, Modifier.padding(4.dp))
        }
    }
}
