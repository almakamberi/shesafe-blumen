package com.blumen.app.ui.me

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.blumen.app.BuildConfig
import com.blumen.app.ui.AppState
import com.blumen.app.ui.components.Initials
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.ListTop
import com.blumen.app.ui.components.RowIcon
import com.blumen.app.ui.components.ScreenTitle
import com.blumen.app.ui.components.SectionLabel
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeScreen(app: AppState, firstName: String, contentPadding: PaddingValues) {
    val context = LocalContext.current
    var settingPin by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        ScreenTitle("Me")

        Column {
            ListTop()
            ListRow(
                headline = firstName,
                supporting = if (app.helping) "Helping nearby" else "Helping is paused",
                leading = { Initials(firstName) },
                onClick = null,
                trailing = null,
            )
        }

        Column {
            SectionLabel("Safety")
            ListTop()
            SwitchRow(
                headline = "Help women nearby",
                supporting = "Get alerts from women close to you. Pause anytime.",
                icon = { RowIcon(Icons.Outlined.VolunteerActivism) },
                checked = app.helping,
                onChange = { app.helping = it },
            )
            SwitchRow(
                headline = "Discreet Home",
                supporting = "Send alert shows as a normal list row",
                icon = { RowIcon(Icons.Outlined.VisibilityOff) },
                checked = app.discreet,
                onChange = { app.discreet = it },
            )
            ListRow(
                headline = "Cancel PIN",
                supporting = if (app.pinIsDefault) "Not set yet · demo PIN in use" else "Set · stops an alert during the countdown",
                leading = { RowIcon(Icons.Outlined.Lock) },
                onClick = { settingPin = true },
            )
        }

        Column {
            SectionLabel("Privacy")
            ListTop()
            ListRow(
                headline = "Your location",
                supporting = "Shared only during an alert, with helpers who respond and your circles.",
                leading = { RowIcon(Icons.Outlined.LocationOn) },
                onClick = null,
                trailing = null,
            )
            ListRow(
                headline = "Bluetooth",
                supporting = "Lets nearby phones reach you without the internet",
                leading = { RowIcon(Icons.Outlined.Bluetooth) },
                onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
            )
        }

        Text(
            buildAnnotatedString {
                append("Version ")
                withStyle(MeasureStyle.Row.toSpanStyle()) { append(BuildConfig.VERSION_NAME) }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = BlumenColors.InkMuted,
        )
        Spacer(Modifier.height(8.dp))
    }

    if (settingPin) {
        ModalBottomSheet(onDismissRequest = { settingPin = false }, containerColor = BlumenColors.Raised) {
            PinSheet(onSave = { app.changePin(it); settingPin = false })
        }
    }
}

@Composable
private fun SwitchRow(
    headline: String,
    supporting: String,
    icon: @Composable () -> Unit,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    ListRow(
        headline = headline,
        supporting = supporting,
        leading = icon,
        onClick = { onChange(!checked) },
        trailing = {
            // Native Switch keeps its platform form (DESIGN.md exception); the row carries the click.
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BlumenColors.Ground,
                    checkedTrackColor = BlumenColors.Ink,
                    uncheckedThumbColor = BlumenColors.InkMuted,
                    uncheckedTrackColor = BlumenColors.Ground,
                    uncheckedBorderColor = BlumenColors.InkMuted,
                ),
            )
        },
    )
}

@Composable
private fun PinSheet(onSave: (String) -> Unit) {
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    val mismatch = second.length == 4 && first != second
    val ready = first.length == 4 && first == second

    Column(
        Modifier.fillMaxWidth().padding(horizontal = BlumenSpace.Gutter).navigationBarsPadding().imePadding().padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Set your cancel PIN", style = MaterialTheme.typography.headlineSmall)
        Text(
            "4 digits. You'll enter it to stop an alert during the 7-second countdown.",
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )
        PinField("New PIN", first) { first = it }
        PinField("Repeat PIN", second, error = if (mismatch) "The two PINs don't match. Try again." else null) { second = it }
        Button(
            onClick = { onSave(first) },
            enabled = ready,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = BlumenColors.Ink,
                contentColor = BlumenColors.Ground,
                disabledContainerColor = BlumenColors.Rule,
                disabledContentColor = BlumenColors.InkMuted,
            ),
        ) { Text("Save PIN", style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun PinField(label: String, value: String, error: String? = null, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter(Char::isDigit).take(4)) },
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = MeasureStyle.Row.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BlumenColors.Ink,
            unfocusedBorderColor = BlumenColors.InkMuted,
            focusedLabelColor = BlumenColors.Ink,
            cursorColor = BlumenColors.Ink,
            // Mismatch is a correction, not an alarm: white border and text, never red outside the alert flow.
            errorBorderColor = BlumenColors.Ink,
            errorLabelColor = BlumenColors.Ink,
            errorSupportingTextColor = BlumenColors.Ink,
            errorCursorColor = BlumenColors.Ink,
        ),
    )
}
