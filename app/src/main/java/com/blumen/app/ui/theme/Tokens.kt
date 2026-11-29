package com.blumen.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The single place the palette lives. The final b.lumen palette is still being chosen:
 * swap the values here and every screen follows.
 *
 * World: "Data Field" — pure black ground, white ink, one grey for secondary text,
 * hairline rules. Alert red is reserved for the alert flow (countdown onwards);
 * Home never uses it.
 */
object BlumenColors {
    val Ground = Color(0xFF000000)
    val Ink = Color(0xFFFFFFFF)

    /** Secondary text on Ground. 6.1:1 against black, passes WCAG AA for body text. */
    val InkMuted = Color(0xFF8A8A8A)

    /** Hairline rules between rows and around the field. Decorative only (never carries meaning). */
    val Rule = Color(0xFF2A2A2A)

    /** Raised surface for sheets and dialogs. */
    val Raised = Color(0xFF111111)

    /** Alert flow only. Never on Home. */
    val Alert = Color(0xFFFF3B30)
}

object BlumenShape {
    val Corner = 4.dp
}

object BlumenSpace {
    val Gutter = 16.dp
    val Gap = 14.dp
    val RowHeight = 56.dp
    val SendHeight = 104.dp
    val FieldHeight = 250.dp
    val FieldHeightCompact = 168.dp
}
