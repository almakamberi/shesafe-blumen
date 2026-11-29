package com.blumen.app.ui.alert

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.components.Initials
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.ListTop
import com.blumen.app.ui.components.SectionLabel
import com.blumen.app.ui.home.DataField
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle
import kotlinx.coroutines.delay

@Composable
fun SentScreen(
    alert: AlertState,
    checkPin: (String) -> Boolean,
    onEnded: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var ending by rememberSaveable { mutableStateOf(false) }
    val coming = alert.responders.count { it.coming }

    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    BackHandler { ending = true }

    // DEMO SIMULATION (no mesh yet): phones are reached over a few seconds and two helpers answer.
    LaunchedEffect(Unit) {
        val target = 14
        while (alert.reached < target) {
            delay(350)
            alert.reached += 1
            when (alert.reached) {
                6 -> alert.responders.add(Responder("Helper K7", 140, coming = true))
                11 -> alert.responders.add(Responder("Helper R2", 320, coming = true))
                13 -> alert.responders.add(Responder("Helper M4", 510, coming = false))
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BlumenColors.Ground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        Text(
            "Your alert is out",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )

        // Always show system status, in figures that update in place.
        Row(
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = "${alert.reached} phones reached, $coming on the way"
                    liveRegion = LiveRegionMode.Polite
                },
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Column {
                Text("${alert.reached}", style = MeasureStyle.Hero)
                Text("phones reached", style = MaterialTheme.typography.bodySmall, color = BlumenColors.InkMuted)
            }
            Column {
                Text("$coming", style = MeasureStyle.Hero, color = if (coming > 0) BlumenColors.Ink else BlumenColors.InkMuted)
                Text("on the way", style = MaterialTheme.typography.bodySmall, color = BlumenColors.InkMuted)
            }
        }

        // The same field as Home, filling as the alert spreads.
        DataField(helpers = alert.reached, active = true, modifier = Modifier.fillMaxWidth().height(96.dp))

        Text(
            "Your location is shared with responders and your circles until you end the alert.",
            style = MaterialTheme.typography.bodyMedium,
            color = BlumenColors.InkMuted,
        )

        if (!ending) {
            Button(
                onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) },
                modifier = Modifier.fillMaxWidth().height(BlumenSpace.SendHeight),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = BlumenColors.Alert, contentColor = BlumenColors.Ground),
            ) {
                Icon(Icons.Outlined.Call, contentDescription = null)
                Spacer(Modifier.padding(start = 12.dp))
                Text("Call 112", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = { ending = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                shape = MaterialTheme.shapes.small,
            ) { Text("I'm safe, end alert", style = MaterialTheme.typography.titleMedium) }
        } else {
            PinPad(
                title = "Enter your PIN to end the alert",
                onEntered = { pin ->
                    val ok = checkPin(pin)
                    if (ok) onEnded()
                    ok
                },
            )
            OutlinedButton(
                onClick = { ending = false },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = MaterialTheme.shapes.small,
            ) { Text("Keep the alert on", style = MaterialTheme.typography.titleMedium) }
        }

        Column {
            SectionLabel("Responders")
            ListTop()
            if (alert.responders.isEmpty()) {
                Text(
                    "Waiting for helpers to answer…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BlumenColors.InkMuted,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
            alert.responders.forEach { r ->
                ListRow(
                    headline = r.pseudonym,
                    supporting = buildAnnotatedString {
                        withStyle(MeasureStyle.Row.toSpanStyle()) { append("${r.meters} m") }
                        append(if (r.coming) " away · on the way" else " away · can't come right now")
                    },
                    leading = { Initials(r.pseudonym.removePrefix("Helper ")) },
                    onClick = null,
                    trailing = null,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
