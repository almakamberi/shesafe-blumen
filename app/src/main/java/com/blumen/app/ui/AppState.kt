package com.blumen.app.ui

import android.content.Context
import com.blumen.app.Prefs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class MentorKind { Volunteer, Professional }

data class Mentor(
    val id: String,
    val name: String,
    val kind: MentorKind,
    /** e.g. "Counsellor" for professionals; volunteers show their topics instead. */
    val role: String,
    val topics: List<String>,
    /** Next free slot, e.g. "Thu 18:00". Set in the mono measurement face. */
    val nextFree: String,
)

data class Circle(
    val id: String,
    val name: String,
    val members: List<String>,
)

/**
 * In-memory app state for the demo. Every value here is SYNTHETIC: no real people or
 * organisations. Replace with the Laravel API once `backend/` exists.
 */
class AppState(private val context: Context) {
    var helping by mutableStateOf(true)
    var discreet by mutableStateOf(false)

    /** Cancel PIN lives in [Prefs] as a hash; demo PIN 1234 until she sets her own. */
    var pinIsDefault by mutableStateOf(Prefs.pinIsDefault(context))
        private set
    var disguised by mutableStateOf(Prefs.disguised(context))
        private set

    fun checkPin(pin: String) = Prefs.checkPin(context, pin)

    fun changeDisguise(on: Boolean) {
        Prefs.setDisguised(context, on)
        disguised = on
    }

    val requestedMentorIds = mutableStateListOf<String>()

    val mentors = listOf(
        Mentor("drita", "Drita Krasniqi", MentorKind.Volunteer, "Volunteer", listOf("Walking home at night", "Moving to Prishtina"), "Thu 18:00"),
        Mentor("teuta", "Teuta Berisha", MentorKind.Professional, "Counsellor", listOf("After a frightening experience", "Anxiety"), "Fri 10:30"),
        Mentor("blerta", "Blerta Gashi", MentorKind.Volunteer, "Volunteer", listOf("Starting university", "Dorm life"), "Sat 12:00"),
        Mentor("vjosa", "Vjosa Hoxha", MentorKind.Professional, "Safety trainer", listOf("Confidence on public transport", "Self-defence basics"), "Mon 17:00"),
        Mentor("arberesha", "Arbëresha Morina", MentorKind.Volunteer, "Volunteer", listOf("Online harassment", "Privacy settings"), "Tue 19:30"),
    )

    val circles = mutableStateListOf(
        Circle("family", "Family", listOf("Mom", "Era", "Aunt Shpresa")),
        Circle("dorm", "Dorm floor 4", listOf("Lira", "Fjolla", "Donika", "Albina", "Rina", "Besa")),
        Circle("book", "Thursday book club", listOf("Mimoza", "Kaltrina", "Ariana", "Elona", "Valbona")),
    )

    fun createCircle(name: String) {
        circles.add(Circle(id = "c${System.nanoTime()}", name = name.trim(), members = emptyList()))
    }

    fun leaveCircle(id: String) {
        circles.removeAll { it.id == id }
    }

    fun changePin(newPin: String) {
        Prefs.setPin(context, newPin)
        pinIsDefault = false
    }
}
