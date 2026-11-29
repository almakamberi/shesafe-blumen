package com.blumen.app.ui

import android.content.Context
import com.blumen.app.R
import java.time.DayOfWeek
import java.time.format.TextStyle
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

    /** Privacy check-up progress, kept on the phone. */
    val checksDone = mutableStateListOf<String>().apply { addAll(Prefs.checksDone(context)) }

    fun toggleCheck(id: String) {
        if (id in checksDone) checksDone.remove(id) else checksDone.add(id)
        Prefs.setChecksDone(context, checksDone.toSet())
    }

    /** DEMO: circles told about online harassment (no messaging backend yet). */
    var onlineSentTo by mutableStateOf<String?>(null)

    fun changeDisguise(on: Boolean) {
        Prefs.setDisguised(context, on)
        disguised = on
    }

    val requestedMentorIds = mutableStateListOf<String>()

    // Demo content follows the app language: roles, topics and circle names are resources,
    // weekday names come from the locale. People's names stay as they are.
    private fun str(id: Int) = context.getString(id)
    private val locale = context.resources.configuration.locales[0]
    private fun slot(day: DayOfWeek, time: String) = day.getDisplayName(TextStyle.SHORT, locale) + " " + time

    val mentors = listOf(
        Mentor("drita", "Drita Krasniqi", MentorKind.Volunteer, str(R.string.mentor_volunteer), listOf(str(R.string.topic_walking_home), str(R.string.topic_moving)), slot(DayOfWeek.THURSDAY, "18:00")),
        Mentor("teuta", "Teuta Berisha", MentorKind.Professional, str(R.string.role_counsellor), listOf(str(R.string.topic_after_fear), str(R.string.topic_anxiety)), slot(DayOfWeek.FRIDAY, "10:30")),
        Mentor("blerta", "Blerta Gashi", MentorKind.Volunteer, str(R.string.mentor_volunteer), listOf(str(R.string.topic_university), str(R.string.topic_dorm)), slot(DayOfWeek.SATURDAY, "12:00")),
        Mentor("vjosa", "Vjosa Hoxha", MentorKind.Professional, str(R.string.role_safety_trainer), listOf(str(R.string.topic_transport), str(R.string.topic_self_defence)), slot(DayOfWeek.MONDAY, "17:00")),
        Mentor("arberesha", "Arbëresha Morina", MentorKind.Volunteer, str(R.string.mentor_volunteer), listOf(str(R.string.topic_online), str(R.string.topic_privacy)), slot(DayOfWeek.TUESDAY, "19:30")),
    )

    val circles = mutableStateListOf(
        Circle("family", str(R.string.demo_circle_family), listOf(str(R.string.demo_member_mom), "Era", str(R.string.demo_member_aunt))),
        Circle("dorm", str(R.string.demo_circle_dorm), listOf("Lira", "Fjolla", "Donika", "Albina", "Rina", "Besa")),
        Circle("book", str(R.string.demo_circle_book), listOf("Mimoza", "Kaltrina", "Ariana", "Elona", "Valbona")),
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
