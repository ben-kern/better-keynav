package com.dpadwarrior.betterkeynav.views.main.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dpadwarrior.betterkeynav.views.BetterKeyNavTheme

/**
 * A fixed two-line strip pinned to the bottom of a screen, explaining whatever has focus. Always
 * exactly two lines tall, so moving focus never shifts the list above it; text that doesn't fit
 * shrinks instead (large font scales are common on keypad phones). [warning] leads in the error
 * color, then [text], then [note] (e.g. "Works once BetterKeyNav is turned on").
 */
@Composable
fun HelpStrip(
    text: String,
    modifier: Modifier = Modifier,
    warning: String? = null,
    note: String? = null
) {
    val error = MaterialTheme.colorScheme.error
    val content = buildAnnotatedString {
        if (warning != null) {
            withStyle(SpanStyle(color = error, fontWeight = FontWeight.Medium)) { append("⚠ $warning. ") }
        }
        append(text)
        if (note != null) {
            withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(" $note.") }
        }
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        // Sits above the on-screen keyboard while it's up (e.g. typing an app search).
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))) {
            HorizontalDivider()
            val style = MaterialTheme.typography.bodySmall
            // The invisible placeholder fixes the height at two lines of the full-size style;
            // the real text is laid over it and shrinks to fit.
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(text = "", style = style, minLines = 2, maxLines = 2, modifier = Modifier.alpha(0f))
                Text(
                    text = content,
                    style = style,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 8.sp,
                        maxFontSize = style.fontSize,
                        stepSize = 0.5.sp
                    ),
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HelpStripPreview() {
    BetterKeyNavTheme {
        HelpStrip(
            text = "Long-press to block or unblock the touchscreen.",
            warning = "Also used by Quick Jump",
            note = "Works once BetterKeyNav is turned on"
        )
    }
}
