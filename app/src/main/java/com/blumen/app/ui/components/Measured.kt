package com.blumen.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.blumen.app.ui.theme.MeasureStyle

private val placeholder = Regex("%(\\d)\\\$s")

/**
 * A translated sentence whose %1$s, %2$s… placeholders are measurements (times, metres,
 * counts). Each value is set in the measuring face, the rest in the sentence's own face.
 * Word order comes from the translation, so the measurement lands wherever each language
 * puts it.
 */
@Composable
fun measured(@StringRes id: Int, vararg values: String): AnnotatedString {
    val template = LocalContext.current.resources.getString(id)
    return buildMeasured(template, values)
}

/** Same as [measured] for a template that was already resolved (e.g. from plurals). */
fun buildMeasured(template: String, values: Array<out String>): AnnotatedString = buildAnnotatedString {
    var last = 0
    for (m in placeholder.findAll(template)) {
        append(template.substring(last, m.range.first))
        val index = m.groupValues[1].toInt() - 1
        withStyle(MeasureStyle.Row.toSpanStyle()) { append(values.getOrElse(index) { "" }) }
        last = m.range.last + 1
    }
    append(template.substring(last))
}
