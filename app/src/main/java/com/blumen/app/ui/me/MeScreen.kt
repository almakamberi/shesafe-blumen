package com.blumen.app.ui.me

import android.content.Intent
import com.blumen.app.Language
import com.blumen.app.AppLanguage
import androidx.compose.runtime.remember
import androidx.compose.material3.RadioButton
import androidx.compose.material.icons.outlined.Language
import android.app.Activity
import com.blumen.app.ui.components.measured
import com.blumen.app.R
import androidx.compose.ui.res.stringResource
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Calculate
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
import androidx.compose.ui.text.input.ImeAction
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
    var choosingLanguage by rememberSaveable { mutableStateOf(false) }
    var confirmingDisguise by rememberSaveable { mutableStateOf(false) }
    // Set when she asked for the disguise but still had the demo PIN: turn it on after saving her own.
    var disguiseAfterPin by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        ScreenTitle(stringResource(R.string.tab_me))

        Column {
            ListTop()
            ListRow(
                headline = firstName,
                supporting = stringResource(if (app.helping) R.string.me_helping else R.string.helping_paused),
                leading = { Initials(firstName) },
                onClick = null,
                trailing = null,
            )
        }

        Column {
            SectionLabel(stringResource(R.string.me_section_safety))
            ListTop()
            SwitchRow(
                headline = stringResource(R.string.me_help_title),
                supporting = stringResource(R.string.me_help_desc),
                icon = { RowIcon(Icons.Outlined.VolunteerActivism) },
                checked = app.helping,
                onChange = { app.helping = it },
            )
            SwitchRow(
                headline = stringResource(R.string.me_discreet_title),
                supporting = stringResource(R.string.me_discreet_desc),
                icon = { RowIcon(Icons.Outlined.VisibilityOff) },
                checked = app.discreet,
                onChange = { app.discreet = it },
            )
            SwitchRow(
                headline = stringResource(R.string.me_calc_title),
                supporting = stringResource(if (app.disguised) R.string.me_calc_on else R.string.me_calc_off),
                icon = { RowIcon(Icons.Outlined.Calculate) },
                checked = app.disguised,
                onChange = { on -> if (on) confirmingDisguise = true else app.changeDisguise(false) },
            )
            ListRow(
                headline = stringResource(R.string.me_pin_title),
                supporting = stringResource(if (app.pinIsDefault) R.string.me_pin_default else R.string.me_pin_set),
                leading = { RowIcon(Icons.Outlined.Lock) },
                onClick = { settingPin = true },
            )
        }

        Column {
            SectionLabel(stringResource(R.string.me_section_privacy))
            ListTop()
            ListRow(
                headline = stringResource(R.string.me_location_title),
                supporting = stringResource(R.string.me_location_desc),
                leading = { RowIcon(Icons.Outlined.LocationOn) },
                onClick = null,
                trailing = null,
            )
            ListRow(
                headline = stringResource(R.string.me_bt_title),
                supporting = stringResource(R.string.me_bt_desc),
                leading = { RowIcon(Icons.Outlined.Bluetooth) },
                onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
            )
        }

        Column {
            ListTop()
            val language = remember { Language.current(context) }
            ListRow(
                headline = stringResource(R.string.me_language_title),
                supporting = if (language == AppLanguage.System) stringResource(R.string.me_language_system) else language.nativeName,
                leading = { RowIcon(Icons.Outlined.Language) },
                onClick = { choosingLanguage = true },
            )
        }

        Text(
            measured(R.string.me_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyMedium,
            color = BlumenColors.InkMuted,
        )
        Spacer(Modifier.height(8.dp))
    }

    if (settingPin) {
        ModalBottomSheet(onDismissRequest = { settingPin = false }, containerColor = BlumenColors.Raised) {
            PinSheet(onSave = {
                app.changePin(it)
                settingPin = false
                if (disguiseAfterPin) { disguiseAfterPin = false; app.changeDisguise(true) }
            })
        }
    }

    if (choosingLanguage) {
        ModalBottomSheet(onDismissRequest = { choosingLanguage = false }, containerColor = BlumenColors.Raised) {
            LanguageSheet(
                current = Language.current(context),
                onPick = { choosingLanguage = false; Language.set(context as Activity, it) },
            )
        }
    }

    if (confirmingDisguise) {
        ModalBottomSheet(onDismissRequest = { confirmingDisguise = false }, containerColor = BlumenColors.Raised) {
            DisguiseSheet(
                needsPin = app.pinIsDefault,
                onConfirm = {
                    confirmingDisguise = false
                    if (app.pinIsDefault) { disguiseAfterPin = true; settingPin = true } else app.changeDisguise(true)
                },
            )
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
private fun LanguageSheet(current: AppLanguage, onPick: (AppLanguage) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter)
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
    ) {
        Text(
            stringResource(R.string.me_language_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        ListTop()
        AppLanguage.entries.forEach { lang ->
            ListRow(
                headline = if (lang == AppLanguage.System) stringResource(R.string.me_language_system) else lang.nativeName,
                leading = { },
                onClick = { onPick(lang) },
                trailing = { RadioButton(selected = lang == current, onClick = null) },
            )
        }
    }
}

@Composable
private fun DisguiseSheet(needsPin: Boolean, onConfirm: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = BlumenSpace.Gutter).navigationBarsPadding().padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.me_calc_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.calc_sheet_body),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            stringResource(R.string.calc_sheet_note),
            style = MaterialTheme.typography.bodyMedium,
            color = BlumenColors.InkMuted,
        )
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(containerColor = BlumenColors.Ink, contentColor = BlumenColors.Ground),
        ) {
            Text(stringResource(if (needsPin) R.string.calc_sheet_set_pin else R.string.calc_sheet_turn_on), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PinSheet(onSave: (String) -> Unit) {
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    val mismatch = second.length == 4 && first != second
    val ready = first.length == 4 && first == second

    Column(
        Modifier
            .fillMaxWidth()
            // Scrolls above the keyboard so both fields and Save stay reachable.
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter)
            .navigationBarsPadding()
            .imePadding()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.pin_sheet_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.pin_sheet_body),
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )
        PinField(stringResource(R.string.pin_new), first, imeAction = ImeAction.Next) { first = it }
        PinField(
            stringResource(R.string.pin_repeat), second,
            error = if (mismatch) stringResource(R.string.pin_mismatch) else null,
            imeAction = ImeAction.Done,
            onDone = { if (ready) onSave(first) },
        ) { second = it }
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
        ) { Text(stringResource(R.string.pin_save), style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun PinField(
    label: String,
    value: String,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {},
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter(Char::isDigit).take(4)) },
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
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
