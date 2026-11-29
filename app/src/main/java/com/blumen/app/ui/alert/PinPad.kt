package com.blumen.app.ui.alert

import androidx.compose.foundation.background
import com.blumen.app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenShape
import com.blumen.app.ui.theme.MeasureStyle

/**
 * Four boxes and a large on-screen keypad. On-screen rather than the system keyboard:
 * bigger keys for shaking hands, and no keyboard animation stealing seconds.
 */
@Composable
fun PinPad(
    title: String,
    onEntered: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var digits by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    fun press(d: String) {
        if (digits.length >= 4) return
        wrong = false
        digits += d
        if (digits.length == 4) {
            if (!onEntered(digits)) {
                wrong = true
                digits = ""
            }
        }
    }

    val progressDesc = stringResource(R.string.pin_progress, digits.length)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.semantics { contentDescription = progressDesc },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(4) { i ->
                Box(
                    Modifier
                        .size(48.dp)
                        .border(1.dp, if (i == digits.length) BlumenColors.Ink else BlumenColors.InkMuted, RoundedCornerShape(BlumenShape.Corner)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (i < digits.length) {
                        Box(Modifier.size(12.dp).background(BlumenColors.Ink, RoundedCornerShape(BlumenShape.Corner)))
                    }
                }
            }
        }
        // Plain correction, never alarm: no red here even though we're in the alert flow.
        Text(
            if (wrong) stringResource(R.string.pin_wrong) else " ",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    when (key) {
                        "" -> Box(Modifier.weight(1f).height(56.dp))
                        "⌫" -> OutlinedButton(
                            onClick = { digits = digits.dropLast(1); wrong = false },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                            shape = MaterialTheme.shapes.small,
                        ) { Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = stringResource(R.string.pin_delete)) }
                        else -> OutlinedButton(
                            onClick = { press(key) },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                            shape = MaterialTheme.shapes.small,
                        ) { Text(key, style = MeasureStyle.Row.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize)) }
                    }
                }
            }
        }
    }
}
