package com.blumen.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.BlumenTheme
import com.blumen.app.ui.theme.MeasureStyle

@Composable
fun HomeScreen(
    state: HomeState,
    onSendAlert: () -> Unit,
    onTogglePause: () -> Unit,
    onTurnOnBluetooth: () -> Unit,
    onOpenSession: () -> Unit,
    onWalkMeHome: () -> Unit,
    onFakeCall: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        Text(
            "Good evening, ${state.firstName}",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(top = 16.dp)
                .semantics { heading() },
        )

        HelperField(state, onTurnOnBluetooth)

        if (!state.discreet) SendAlertSlab(onSendAlert)

        HelperStatus(helping = state.helping, onTogglePause = onTogglePause)

        Column {
            HorizontalDivider(color = BlumenColors.Rule)
            if (state.discreet) {
                HomeRow(
                    headline = "Send alert",
                    supporting = AnnotatedString("Tap · 7 s to cancel"),
                    leading = { RowIcon(Icons.Outlined.NotificationsActive) },
                    onClick = onSendAlert,
                )
            }
            state.nextSession?.let { session ->
                HomeRow(
                    headline = "Session with mentor ${session.mentorName}",
                    // The time is a measurement, so it keeps the mono face inside the supporting line.
                    supporting = buildAnnotatedString {
                        withStyle(MeasureStyle.Row.toSpanStyle()) { append(session.time) }
                        append(" · ${session.detail}")
                    },
                    leading = { RowIcon(Icons.Outlined.Event) },
                    onClick = onOpenSession,
                )
            }
            HomeRow(
                headline = "Walk me home",
                leading = { RowIcon(Icons.AutoMirrored.Outlined.DirectionsWalk) },
                onClick = onWalkMeHome,
            )
            HomeRow(
                headline = "Fake call",
                leading = { RowIcon(Icons.Outlined.Call) },
                onClick = onFakeCall,
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HelperField(state: HomeState, onTurnOnBluetooth: () -> Unit) {
    // At large font sizes the field gives up height first, so text never clips.
    val compact = LocalDensity.current.fontScale >= 1.3f
    val fieldHeight = if (compact) BlumenSpace.FieldHeightCompact else BlumenSpace.FieldHeight

    val description = when {
        !state.bluetoothOn -> "Bluetooth is off. Nearby helpers can't be reached."
        state.helpersNearby == 0 -> "No helpers nearby yet."
        else -> "${state.helpersNearby} helper phones within ${state.radiusMeters} metres."
    }

    Column(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        HorizontalDivider(color = BlumenColors.Rule)
        // The field clears a soft space around the figure (measured) instead of an opaque box.
        var clearance by remember { mutableStateOf(IntSize.Zero) }
        // Bluetooth off: nothing to draw, so the field hugs its message and button.
        val fieldSize = if (state.bluetoothOn) Modifier.height(fieldHeight) else Modifier.wrapContentHeight()
        Box(Modifier.fillMaxWidth().then(fieldSize)) {
            DataField(
                helpers = state.helpersNearby,
                active = state.bluetoothOn,
                clearance = clearance,
                modifier = Modifier.matchParentSize(),
            )
            Column(
                Modifier
                    .onSizeChanged { clearance = it }
                    .padding(top = 14.dp, end = 12.dp, bottom = if (state.bluetoothOn) 8.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    !state.bluetoothOn -> {
                        FieldMessage("Bluetooth is off")
                        OutlinedButton(
                            onClick = onTurnOnBluetooth,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text("Turn on Bluetooth") }
                    }
                    state.helpersNearby == 0 -> FieldMessage("No helpers nearby yet")
                    else -> Column {
                        Text("${state.helpersNearby}", style = MeasureStyle.Hero)
                        Text(
                            "helper phones within ${state.radiusMeters} m",
                            style = MaterialTheme.typography.bodySmall,
                            color = BlumenColors.InkMuted,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = BlumenColors.Rule)
        Readout(state)
    }
}

@Composable
private fun FieldMessage(text: String) {
    // Lighter than "Send alert" so the slab stays the heaviest word on screen.
    Text(text, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Readout(state: HomeState) {
    // FlowRow so the three readouts wrap instead of colliding at large font sizes.
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // The field above already says when Bluetooth is off; don't repeat it.
        if (state.bluetoothOn) {
            Text("Bluetooth on", style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
        }
        state.nearestHelperMeters?.let {
            Text("Nearest $it m", style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
        }
        // States the policy, not a claim: the count is a server estimate, so "private" would be untrue.
        Text("Location shared only in an alert", style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
    }
}

@Composable
private fun SendAlertSlab(onSendAlert: () -> Unit) {
    Button(
        onClick = onSendAlert,
        modifier = Modifier.fillMaxWidth().height(BlumenSpace.SendHeight),
        colors = ButtonDefaults.buttonColors(
            containerColor = BlumenColors.Ink,
            contentColor = BlumenColors.Ground,
        ),
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 22.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text("Send alert", style = MaterialTheme.typography.titleLarge)
            Text("Tap · 7 s to cancel", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HelperStatus(helping: Boolean, onTogglePause: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (helping) "You're helping nearby" else "Helping is paused",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        // No end padding, so "Pause" lines up with the slab's and rules' right edge.
        TextButton(
            onClick = onTogglePause,
            modifier = Modifier.heightIn(min = 48.dp),
            contentPadding = PaddingValues(start = 12.dp, end = 0.dp),
        ) {
            Text(if (helping) "Pause" else "Resume", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HomeRow(
    headline: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    supporting: AnnotatedString? = null,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = BlumenSpace.RowHeight)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Material list rhythm: a 24 dp icon slot, 16 dp to the label, same start on every row.
            Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) { leading() }
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMedium)
                supporting?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = BlumenColors.InkMuted)
                }
            }
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = BlumenColors.InkMuted,
                // The glyph sits inset in its 24 dp box; shift it so its tip meets the right edge.
                modifier = Modifier.offset(x = 8.dp),
            )
        }
        HorizontalDivider(color = BlumenColors.Rule)
    }
}

@Composable
private fun RowIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp).clearAndSetSemantics { })
}

@Preview(widthDp = 390, heightDp = 760, name = "Typical")
@Composable
private fun PreviewTypical() = PreviewHome(DemoHome.Typical)

@Preview(widthDp = 390, heightDp = 760, name = "Empty")
@Composable
private fun PreviewEmpty() = PreviewHome(DemoHome.Empty)

@Preview(widthDp = 390, heightDp = 760, name = "Bluetooth off")
@Composable
private fun PreviewBluetoothOff() = PreviewHome(DemoHome.BluetoothOff)

@Preview(widthDp = 390, heightDp = 760, name = "Discreet")
@Composable
private fun PreviewDiscreet() = PreviewHome(DemoHome.Discreet)

@Preview(widthDp = 390, heightDp = 760, fontScale = 1.3f, name = "Large text")
@Composable
private fun PreviewLargeText() = PreviewHome(DemoHome.Typical)

@Composable
private fun PreviewHome(state: HomeState) = BlumenTheme {
    HomeScreen(state, {}, {}, {}, {}, {}, {})
}
