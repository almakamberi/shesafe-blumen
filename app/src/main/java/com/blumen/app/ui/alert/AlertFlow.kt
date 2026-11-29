package com.blumen.app.ui.alert

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AlertPhase { None, Countdown, Sent }

/** One helper who answered. The pseudonym rotates per alert; no names, ever. */
data class Responder(val pseudonym: String, val meters: Int, val coming: Boolean)

/**
 * State of the alert flow.
 *
 * DEMO ONLY: there is no Nearby/Bluetooth mesh yet, so after sending, [reached] and
 * [responders] are filled by a scripted simulation in SentScreen. Replace with the real
 * Nearby Connections layer; the screens read only this state.
 */
class AlertState {
    var phase by mutableStateOf(AlertPhase.None)
    var reached by mutableIntStateOf(0)
    val responders = mutableStateListOf<Responder>()

    fun start() {
        phase = AlertPhase.Countdown
    }

    fun send() {
        reached = 0
        responders.clear()
        phase = AlertPhase.Sent
    }

    fun end() {
        phase = AlertPhase.None
        reached = 0
        responders.clear()
    }
}

/** One short, silent pulse: felt in a pocket, heard by no one. */
fun tick(context: Context, millis: Long = 40) {
    val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    vibrator?.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
}
