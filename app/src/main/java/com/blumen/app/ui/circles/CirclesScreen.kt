package com.blumen.app.ui.circles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import com.blumen.app.ui.components.buildMeasured
import com.blumen.app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.AppState
import com.blumen.app.ui.Circle
import com.blumen.app.ui.components.Initials
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.ListTop
import com.blumen.app.ui.components.ScreenTitle
import com.blumen.app.ui.components.SectionLabel
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CirclesScreen(app: AppState, contentPadding: PaddingValues) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var creating by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        ScreenTitle(stringResource(R.string.tab_circles))
        Text(
            stringResource(R.string.circles_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )

        Column {
            ListTop()
            if (app.circles.isEmpty()) {
                Text(
                    stringResource(R.string.circles_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
            app.circles.forEach { c ->
                ListRow(
                    headline = c.name,
                    supporting = buildMeasured(
                        LocalContext.current.resources.getQuantityString(R.plurals.circle_members, c.members.size),
                        arrayOf("${c.members.size}"),
                    ),
                    leading = { Initials(c.name) },
                    onClick = { openId = c.id },
                )
            }
        }

        OutlinedButton(
            onClick = { creating = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.circles_start), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(8.dp))
    }

    app.circles.firstOrNull { it.id == openId }?.let { circle ->
        ModalBottomSheet(onDismissRequest = { openId = null }, containerColor = BlumenColors.Raised) {
            CircleSheet(circle, onLeave = { app.leaveCircle(circle.id); openId = null })
        }
    }

    if (creating) {
        ModalBottomSheet(onDismissRequest = { creating = false }, containerColor = BlumenColors.Raised) {
            CreateCircleSheet(onCreate = { app.createCircle(it); creating = false })
        }
    }
}

@Composable
private fun CircleSheet(circle: Circle, onLeave: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = BlumenSpace.Gutter).navigationBarsPadding().padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(circle.name, style = MaterialTheme.typography.headlineSmall)
        Column {
            SectionLabel(stringResource(R.string.circle_members_title))
            ListTop()
            if (circle.members.isEmpty()) {
                Text(stringResource(R.string.circle_just_you), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 12.dp))
            }
            circle.members.forEach { name ->
                ListRow(headline = name, leading = { Initials(name) }, onClick = null, trailing = null)
            }
        }
        // Leaving is a normal, guilt-free action: plain text button, no red, no confirmation scolding.
        TextButton(onClick = onLeave, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.circle_leave), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun CreateCircleSheet(onCreate: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val canCreate = name.isNotBlank()
    Column(
        Modifier.fillMaxWidth().padding(horizontal = BlumenSpace.Gutter).navigationBarsPadding().imePadding().padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.circles_start), style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(40) },
            label = { Text(stringResource(R.string.circle_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (canCreate) onCreate(name) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BlumenColors.Ink,
                unfocusedBorderColor = BlumenColors.InkMuted,
                focusedLabelColor = BlumenColors.Ink,
                cursorColor = BlumenColors.Ink,
            ),
        )
        Text(
            stringResource(R.string.circle_invite_later),
            style = MaterialTheme.typography.bodyMedium,
            color = BlumenColors.InkMuted,
        )
        Button(
            onClick = { onCreate(name) },
            enabled = canCreate,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = BlumenColors.Ink,
                contentColor = BlumenColors.Ground,
                disabledContainerColor = BlumenColors.Rule,
                disabledContentColor = BlumenColors.InkMuted,
            ),
        ) { Text(stringResource(R.string.circle_create), style = MaterialTheme.typography.labelLarge) }
    }
}
