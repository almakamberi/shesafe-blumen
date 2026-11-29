package com.blumen.app.ui.alert

import android.provider.Settings
import com.blumen.app.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle
import kotlinx.coroutines.delay

private const val SECONDS = 7

/**
 * Countdown: the one moment the whole screen belongs to the alert. Red enters here
 * (The Red Is An Event Rule). The countdown keeps running while she types the PIN,
 * so a forced cancel attempt can't stall it.
 */
@Composable
fun CountdownScreen(
    helpersNearby: Int,
    checkPin: (String) -> Boolean,
    onSend: () -> Unit,
    onCancelled: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var left by rememberSaveable { mutableIntStateOf(SECONDS) }
    var enteringPin by rememberSaveable { mutableStateOf(false) }
    val drain = remember { Animatable(1f) }
    val animationsOff = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }

    // Keep the screen awake for the whole flow.
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Back is a way out, but only through the PIN: it opens the pad instead of cancelling.
    BackHandler { enteringPin = true }

    LaunchedEffect(Unit) {
        while (left > 0) {
            tick(context)
            if (!animationsOff) {
                drain.animateTo((left - 1) / SECONDS.toFloat(), tween(1000, easing = LinearEasing))
            } else {
                delay(1000)
                drain.snapTo((left - 1) / SECONDS.toFloat())
            }
            left -= 1
        }
        tick(context, 200)
        onSend()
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
        Text(stringResource(R.string.countdown_title), style = MaterialTheme.typography.headlineSmall)

        val secondsDesc = pluralStringResource(R.plurals.countdown_seconds_desc, left, left)
        Text(
            "$left",
            style = MeasureStyle.Hero.copy(
                fontSize = if (enteringPin) 72.sp else 160.sp,
                lineHeight = if (enteringPin) 72.sp else 160.sp,
            ),
            color = BlumenColors.Alert,
            modifier = Modifier.semantics {
                contentDescription = secondsDesc
                liveRegion = LiveRegionMode.Polite
            },
        )

        // The drain: a red bar emptying over the 7 seconds. Size carries it, not only colour:
        // the number above says the same thing in text.
        Box(Modifier.fillMaxWidth().height(8.dp).background(BlumenColors.Rule)) {
            Box(Modifier.fillMaxWidth(drain.value).height(8.dp).background(BlumenColors.Alert))
        }

        Text(
            if (helpersNearby > 0) pluralStringResource(R.plurals.countdown_reach, helpersNearby, helpersNearby)
            else stringResource(R.string.countdown_reach_none),
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )

        Spacer(Modifier.height(8.dp))

        if (!enteringPin) {
            // Highest-priority action first and biggest: send without waiting.
            Button(
                onClick = { onSend() },
                modifier = Modifier.fillMaxWidth().height(BlumenSpace.SendHeight),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BlumenColors.Alert,
                    // Black on alert red: 6:1, where white would only reach 3.5:1.
                    contentColor = BlumenColors.Ground,
                ),
            ) {
                Text(stringResource(R.string.countdown_send_now), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = { enteringPin = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(stringResource(R.string.countdown_cancel_pin), style = MaterialTheme.typography.titleMedium)
            }
        } else {
            PinPad(
                title = stringResource(R.string.countdown_pin_title),
                onEntered = { pin ->
                    val ok = checkPin(pin)
                    if (ok) onCancelled()
                    ok
                },
            )
            Button(
                onClick = { onSend() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BlumenColors.Alert,
                    contentColor = BlumenColors.Ground,
                ),
            ) { Text(stringResource(R.string.countdown_send_now), style = MaterialTheme.typography.titleMedium) }
        }
    }
}
