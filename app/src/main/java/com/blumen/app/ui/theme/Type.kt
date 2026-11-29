package com.blumen.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.blumen.app.R

/** Words: Public Sans (pinned in the brief). */
val PublicSans = FontFamily(
    Font(R.font.public_sans_regular, FontWeight.Normal),
    Font(R.font.public_sans_medium, FontWeight.Medium),
    Font(R.font.public_sans_semibold, FontWeight.SemiBold),
    Font(R.font.public_sans_bold, FontWeight.Bold),
)

/** Measurements only: counts, metres, times. Never used for words. Placeholder face. */
val Measure = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
)

private val base = TextStyle(fontFamily = PublicSans)

val BlumenTypography = Typography(
    headlineSmall = base.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = base.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em),
    titleMedium = base.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = base.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = base.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = base.copy(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
)

/** Measurement styles. Tabular figures so counts update in place without reflow. */
object MeasureStyle {
    val Hero = TextStyle(
        fontFamily = Measure, fontWeight = FontWeight.Medium,
        fontSize = 56.sp, lineHeight = 56.sp, fontFeatureSettings = "tnum",
    )
    val Readout = TextStyle(
        fontFamily = Measure, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum",
    )
    val Row = TextStyle(
        fontFamily = Measure, fontSize = 13.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum",
    )
}
