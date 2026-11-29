package com.blumen.app.ui.home

/** Everything Home shows. Comes from the backend estimate + local radio state. */
data class HomeState(
    val firstName: String,
    /** Opted-in helper phones within [radiusMeters], from the backend estimate (refreshed every few minutes). */
    val helpersNearby: Int,
    val radiusMeters: Int = 600,
    /**
     * PLACEHOLDER until the mechanism is confirmed with Elsa: a nearest distance implies the server
     * knows helper positions continuously, which PRODUCT.md's location rule may not allow.
     */
    val nearestHelperMeters: Int?,
    val bluetoothOn: Boolean,
    /** She is opted in as a helper and currently available. */
    val helping: Boolean,
    val nextSession: MentorSession?,
    /** Discreet Home: Send alert becomes an ordinary first row instead of the white slab. */
    val discreet: Boolean = false,
)

data class MentorSession(
    val time: String,
    val mentorName: String,
    val detail: String,
)

/** Synthetic demo data. Replace with the backend once the API exists. */
object DemoHome {
    val Typical = HomeState(
        firstName = "Arta",
        helpersNearby = 23,
        nearestHelperMeters = 140,
        bluetoothOn = true,
        helping = true,
        nextSession = MentorSession("18:30", "Drita", "Video · 45 min"),
    )
    val Empty = Typical.copy(helpersNearby = 0, nearestHelperMeters = null, nextSession = null)
    val BluetoothOff = Typical.copy(bluetoothOn = false, nearestHelperMeters = null)
    val Paused = Typical.copy(helping = false)
    val Discreet = Typical.copy(discreet = true)
}
