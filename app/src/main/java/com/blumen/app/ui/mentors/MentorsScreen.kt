package com.blumen.app.ui.mentors

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

private enum class Filter(val label: String) { All("All"), Volunteers("Volunteers"), Professionals("Professionals") }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MentorsScreen(app: AppState, contentPadding: PaddingValues) {
    var filter by rememberSaveable { mutableStateOf(Filter.All) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }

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
        ScreenTitle("Mentors")

        Column {
            SectionLabel("Next session")
            ListTop()
            ListRow(
                headline = "Session with mentor Drita",
                supporting = buildAnnotatedString {
                    withStyle(MeasureStyle.Row.toSpanStyle()) { append("18:30") }
                    append(" today · Video · 45 min")
                },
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
                    label = { Text(f.label, maxLines = 1, softWrap = false) },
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
            shown.forEach { m ->
                ListRow(
                    headline = m.name,
                    supporting = buildAnnotatedString {
                        append(subtitle(m))
                        append(" · next ")
                        withStyle(MeasureStyle.Row.toSpanStyle()) { append(m.nextFree) }
                        if (m.id in app.requestedMentorIds) append(" · Requested")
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

private fun subtitle(m: Mentor) = when (m.kind) {
    MentorKind.Volunteer -> "Volunteer"
    MentorKind.Professional -> m.role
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
                MentorKind.Volunteer -> "Volunteer, vetted by the b.lumen team"
                MentorKind.Professional -> "${mentor.role} from a partner organisation"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )
        Column {
            SectionLabel("Talks about")
            mentor.topics.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
        }
        Text(
            buildAnnotatedString {
                append("Next free: ")
                withStyle(MeasureStyle.Row.toSpanStyle()) { append(mentor.nextFree) }
            },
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
            Text(if (requested) "Requested · the mentor will confirm a time" else "Request a session", style = MaterialTheme.typography.labelLarge)
        }
    }
}
