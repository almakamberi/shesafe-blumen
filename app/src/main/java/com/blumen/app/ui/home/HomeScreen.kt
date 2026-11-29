package com.blumen.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.blumen.app.R
import com.blumen.app.ui.components.measured
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.RowIcon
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
    onSafeOnline: () -> Unit = {},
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
            stringResource(R.string.home_greeting, state.firstName),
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
                ListRow(
                    headline = stringResource(R.string.home_send_alert),
                    supporting = AnnotatedString(stringResource(R.string.home_send_hint)),
                    leading = { RowIcon(Icons.Outlined.NotificationsActive) },
                    onClick = onSendAlert,
                )
            }
            state.nextSession?.let { session ->
                ListRow(
                    headline = stringResource(R.string.home_session, session.mentorName),
                    // The time is a measurement, so it keeps the mono face inside the supporting line.
                    supporting = measured(R.string.home_session_detail, session.time),
                    leading = { RowIcon(Icons.Outlined.Event) },
                    onClick = onOpenSession,
                )
            }
            ListRow(
                headline = stringResource(R.string.home_walk),
                leading = { RowIcon(Icons.AutoMirrored.Outlined.DirectionsWalk) },
                onClick = onWalkMeHome,
            )
            ListRow(
                headline = stringResource(R.string.online_entry),
                supporting = AnnotatedString(stringResource(R.string.online_entry_desc)),
                leading = { RowIcon(Icons.Outlined.Shield) },
                onClick = onSafeOnline,
            )
            ListRow(
                headline = stringResource(R.string.home_fake_call),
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
        !state.bluetoothOn -> stringResource(R.string.home_bt_off_desc)
        state.helpersNearby == 0 -> stringResource(R.string.home_no_helpers)
        else -> pluralStringResource(R.plurals.home_helpers_desc, state.helpersNearby, state.helpersNearby, state.radiusMeters)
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
                        FieldMessage(stringResource(R.string.home_bt_off))
                        OutlinedButton(
                            onClick = onTurnOnBluetooth,
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = MaterialTheme.shapes.small,
                        ) { Text(stringResource(R.string.home_bt_turn_on)) }
                    }
                    state.helpersNearby == 0 -> FieldMessage(stringResource(R.string.home_no_helpers))
                    else -> Column {
                        Text("${state.helpersNearby}", style = MeasureStyle.Hero)
                        Text(
                            pluralStringResource(R.plurals.home_helpers_label, state.helpersNearby, state.radiusMeters),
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
            Text(stringResource(R.string.readout_bt_on), style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
        }
        state.nearestHelperMeters?.let {
            Text(stringResource(R.string.readout_nearest, it), style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
        }
        // States the policy, not a claim: the count is a server estimate, so "private" would be untrue.
        Text(stringResource(R.string.readout_location), style = MeasureStyle.Readout, color = BlumenColors.InkMuted)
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
            Text(stringResource(R.string.home_send_alert), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.home_send_hint), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HelperStatus(helping: Boolean, onTogglePause: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(if (helping) R.string.helping_on else R.string.helping_paused),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        // No end padding, so "Pause" lines up with the slab's and rules' right edge.
        TextButton(
            onClick = onTogglePause,
            modifier = Modifier.heightIn(min = 48.dp),
            contentPadding = PaddingValues(start = 12.dp, end = 0.dp),
        ) {
            Text(stringResource(if (helping) R.string.action_pause else R.string.action_resume), style = MaterialTheme.typography.labelLarge)
        }
    }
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
