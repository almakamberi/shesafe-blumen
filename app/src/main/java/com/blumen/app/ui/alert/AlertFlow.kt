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
import java.security.SecureRandom
import java.util.UUID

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

    /**
     * The id of the alert that is out, for dedupe. The nearby message carries it (PRODUCT.md),
     * and the server copy uses the same one. Null when no alert is out.
     */
    var alertId by mutableStateOf<String?>(null)
        private set

    /** Rotating sender pseudonym: new for every alert, never her name or account. */
    var pseudonym by mutableStateOf("")
        private set

    var reached by mutableIntStateOf(0)
    val responders = mutableStateListOf<Responder>()

    fun start() {
        phase = AlertPhase.Countdown
    }

    fun send() {
        alertId = UUID.randomUUID().toString()
        pseudonym = newPseudonym()
        reached = 0
        responders.clear()
        phase = AlertPhase.Sent
    }

    fun end() {
        phase = AlertPhase.None
        alertId = null
        reached = 0
        responders.clear()
    }
}

private val random = SecureRandom()

/** e.g. "Sender 7QK2". No vowels in the code, so it never spells a word. */
private fun newPseudonym(): String {
    val letters = "BCDFGHJKLMNPQRSTVWXZ23456789"
    return "Sender " + (1..4).map { letters[random.nextInt(letters.length)] }.joinToString("")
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
