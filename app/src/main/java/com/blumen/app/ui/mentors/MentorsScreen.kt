package com.blumen.app.ui.mentors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import androidx.annotation.StringRes
import com.blumen.app.ui.components.buildMeasured
import com.blumen.app.ui.components.measured
import com.blumen.app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.AppState
import com.blumen.app.ui.Mentor
import com.blumen.app.ui.MentorKind
import com.blumen.app.ui.components.Initials
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.ListTop
import com.blumen.app.ui.components.RowIcon
import com.blumen.app.ui.components.ScreenTitle
import com.blumen.app.ui.components.SectionLabel
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle

private enum class Filter(@StringRes val label: Int) { All(R.string.filter_all), Volunteers(R.string.filter_volunteers), Professionals(R.string.filter_professionals) }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MentorsScreen(
    app: AppState,
    contentPadding: PaddingValues,
    /** Open this mentor's sheet on arrival (from another screen), then call [onMentorOpened]. */
    openMentorId: String? = null,
    onMentorOpened: () -> Unit = {},
) {
    var filter by rememberSaveable { mutableStateOf(Filter.All) }
    var openId by rememberSaveable { mutableStateOf(openMentorId) }
    LaunchedEffect(Unit) { if (openMentorId != null) onMentorOpened() }

    val shown = app.mentors.filter {
        when (filter) {
            Filter.All -> true
            Filter.Volunteers -> it.kind == MentorKind.Volunteer
            Filter.Professionals -> it.kind == MentorKind.Professional
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        ScreenTitle(stringResource(R.string.tab_mentors))

        Column {
            SectionLabel(stringResource(R.string.mentors_next))
            ListTop()
            ListRow(
                headline = stringResource(R.string.home_session, "Drita"),
                supporting = measured(R.string.mentors_next_detail, "18:30"),
                leading = { RowIcon(Icons.Outlined.Event) },
                onClick = { openId = "drita" },
            )
        }

        // FlowRow so chips move to a new line at large text instead of breaking words.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Filter.entries.forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(stringResource(f.label), maxLines = 1, softWrap = false) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BlumenColors.Ink,
                        selectedLabelColor = BlumenColors.Ground,
                        labelColor = BlumenColors.Ink,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filter == f,
                        borderColor = BlumenColors.Rule,
                    ),
                )
            }
        }

        Column {
            ListTop()
            val rowTemplate = LocalContext.current.resources.getString(R.string.mentor_row)
            val requestedShort = stringResource(R.string.mentor_requested_short)
            shown.forEach { m ->
                ListRow(
                    headline = m.name,
                    supporting = buildAnnotatedString {
                        // Role and weekday are plain text; only the time is a measurement.
                        append(slotRow(rowTemplate, m.role, m.nextFree))
                        if (m.id in app.requestedMentorIds) append(" · " + requestedShort)
                    },
                    leading = { Initials(m.name) },
                    onClick = { openId = m.id },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    val open = app.mentors.firstOrNull { it.id == openId }
    if (open != null) {
        ModalBottomSheet(onDismissRequest = { openId = null }, containerColor = BlumenColors.Raised) {
            MentorSheet(
                mentor = open,
                requested = open.id in app.requestedMentorIds,
                onRequest = { if (open.id !in app.requestedMentorIds) app.requestedMentorIds.add(open.id) },
            )
        }
    }
}


@Composable
private fun MentorSheet(mentor: Mentor, requested: Boolean, onRequest: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = BlumenSpace.Gutter)
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(mentor.name, style = MaterialTheme.typography.headlineSmall)
        Text(
            when (mentor.kind) {
                MentorKind.Volunteer -> stringResource(R.string.mentor_volunteer_long)
                MentorKind.Professional -> stringResource(R.string.mentor_pro_long, mentor.role)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )
        Column {
            SectionLabel(stringResource(R.string.mentor_talks))
            mentor.topics.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
        }
        Text(
            buildSlot(LocalContext.current.resources.getString(R.string.mentor_next_free), 1, mentor.nextFree),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(
            onClick = onRequest,
            enabled = !requested,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = BlumenColors.Ink,
                contentColor = BlumenColors.Ground,
                disabledContainerColor = BlumenColors.Rule,
                disabledContentColor = BlumenColors.Ink,
            ),
        ) {
            Text(stringResource(if (requested) R.string.mentor_requested else R.string.mentor_request), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * A template whose %N$s is a "day time" slot such as "Thu 18:00". Only the time is a
 * measurement (mono); the weekday is a word and stays in the sentence's own face.
 */
internal fun buildSlot(template: String, slotArg: Int, slot: String): AnnotatedString {
    val cut = slot.lastIndexOf(' ')
    val day = slot.substring(0, cut + 1)
    val values = Array(slotArg) { "" }.also { it[slotArg - 1] = slot.substring(cut + 1) }
    return buildMeasured(template.replace("%$slotArg\$s", day + "%$slotArg\$s"), values)
}

/** The mentor row line, "%1$s · next %2$s": role as plain text, then the slot. */
internal fun slotRow(template: String, role: String, slot: String) =
    buildSlot(template.replace("%1\$s", role), 2, slot)
