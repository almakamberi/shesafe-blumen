package com.blumen.app.ui.online

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.blumen.app.R
import com.blumen.app.ui.AppState
import com.blumen.app.ui.components.Initials
import com.blumen.app.ui.components.buildMeasured
import com.blumen.app.ui.components.ListRow
import com.blumen.app.ui.components.ListTop
import com.blumen.app.ui.components.RowIcon
import com.blumen.app.ui.components.SectionLabel
import com.blumen.app.ui.components.measured
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenSpace
import com.blumen.app.ui.theme.MeasureStyle

/** Where a check-up step can take her: a phone settings screen, a web page, or nowhere. */
private sealed interface Target {
    data class Setting(val action: String) : Target
    data class Web(val url: String) : Target
    data class Dial(val number: String) : Target
    data object None : Target
}

private data class Check(val id: String, @StringRes val title: Int, @StringRes val body: Int, val target: Target)

private val checks = listOf(
    Check("location", R.string.check_location_t, R.string.check_location_d, Target.Setting(Settings.ACTION_LOCATION_SOURCE_SETTINGS)),
    Check("profiles", R.string.check_profiles_t, R.string.check_profiles_d, Target.None),
    Check("photos", R.string.check_photos_t, R.string.check_photos_d, Target.None),
    Check("passwords", R.string.check_passwords_t, R.string.check_passwords_d, Target.None),
    Check("twostep", R.string.check_twostep_t, R.string.check_twostep_d, Target.Web("https://myaccount.google.com/security")),
    Check("devices", R.string.check_devices_t, R.string.check_devices_d, Target.Web("https://myaccount.google.com/device-activity")),
    Check("spyware", R.string.check_spyware_t, R.string.check_spyware_d, Target.Setting(Settings.ACTION_ACCESSIBILITY_SETTINGS)),
    Check("lockscreen", R.string.check_lockscreen_t, R.string.check_lockscreen_d, Target.Setting(Settings.ACTION_SECURITY_SETTINGS)),
)

/** One platform's evidence, block and report steps, plus its official help centre. Names are not translated. */
private data class Platform(
    val name: String,
    val helpUrl: String,
    @StringRes val evidence: Int,
    @StringRes val block: Int,
    @StringRes val report: Int,
)

private val platforms = listOf(
    Platform("Instagram", "https://help.instagram.com/", R.string.instagram_evidence, R.string.instagram_block, R.string.instagram_report),
    Platform("TikTok", "https://support.tiktok.com/", R.string.tiktok_evidence, R.string.tiktok_block, R.string.tiktok_report),
    Platform("Facebook & Messenger", "https://www.facebook.com/help/", R.string.facebook_evidence, R.string.facebook_block, R.string.facebook_report),
    Platform("WhatsApp", "https://faq.whatsapp.com/", R.string.whatsapp_evidence, R.string.whatsapp_block, R.string.whatsapp_report),
    Platform("Snapchat", "https://help.snapchat.com/", R.string.snapchat_evidence, R.string.snapchat_block, R.string.snapchat_report),
    Platform("X", "https://help.x.com/", R.string.x_evidence, R.string.x_block, R.string.x_report),
)

/** A place to get help in Kosovo: a phone number (opens the dialer, never calls) or a web page. */
private data class Resource(@StringRes val name: Int, @StringRes val desc: Int, val phone: String? = null, val url: String? = null)

/*
 * Kosovo help resources. Only numbers and links checked on an official page are listed
 * (Kosovo Women's Network, "Need help?", womensnetwork.org/need-help, checked 29 Nov 2026; 112 is the emergency number).
 * TODO(team): confirm and consider adding, once checked on an official Kosovo Police page:
 *  - the police's anonymous line 0800 19999 and the "Report to the Police" app (seen only in news coverage);
 *  - the Kosovo Law Institute's free line 0800 22 222 (listed by KWN, but not on its own site);
 *  - any service specifically for online harassment in Kosovo (none found).
 * Re-check every number before each release.
 */
private val resources = listOf(
    Resource(R.string.res_emergency, R.string.res_emergency_d, phone = "112"),
    Resource(R.string.res_police, R.string.res_police_d, phone = "192"),
    Resource(R.string.res_victim, R.string.res_victim_d, phone = "0800 11 112"),
    Resource(R.string.res_kwn, R.string.res_kwn_d, phone = "+383 48 105 800"),
    Resource(R.string.res_legal, R.string.res_legal_d, url = "https://platforma.ndihmajuridikeikd.org"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineScreen(
    app: AppState,
    firstName: String,
    onBack: () -> Unit,
    /** Opens the Mentors tab, with this mentor's sheet open when an id is given. */
    onOpenMentor: (String?) -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    var telling by rememberSaveable { mutableStateOf(false) }
    var openCheck by rememberSaveable { mutableStateOf<String?>(null) }
    var openPlatform by rememberSaveable { mutableStateOf<String?>(null) }
    var evidence by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter),
        verticalArrangement = Arrangement.spacedBy(BlumenSpace.Gap),
    ) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.online_back))
            }
            Text(
                stringResource(R.string.online_entry),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }

        // 1. Tell my circles: the one action on this screen, so it comes first and is the only filled button.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(stringResource(R.string.online_tell_title))
            Text(stringResource(R.string.online_tell_desc), style = MaterialTheme.typography.bodyLarge, color = BlumenColors.InkMuted)
            Button(
                onClick = { telling = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = BlumenColors.Ink, contentColor = BlumenColors.Ground),
            ) { Text(stringResource(R.string.online_tell_button), style = MaterialTheme.typography.titleMedium) }
            app.onlineSentTo?.let {
                Text(stringResource(R.string.online_tell_sent, it), style = MaterialTheme.typography.bodyMedium, color = BlumenColors.InkMuted)
            }
        }

        // 2. Privacy check-up, with progress she can come back to.
        Column {
            SectionLabel(stringResource(R.string.online_check_title))
            Text(
                measured(R.string.online_check_progress, "${checks.count { it.id in app.checksDone }}", "${checks.size}"),
                style = MaterialTheme.typography.bodyMedium,
                color = BlumenColors.InkMuted,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            ListTop()
            checks.forEach { c ->
                val done = c.id in app.checksDone
                ListRow(
                    headline = stringResource(c.title),
                    leading = { RowIcon(if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked) },
                    onClick = { openCheck = c.id },
                )
            }
        }

        // 3. Report & get help: evidence first, then block and report steps for each platform.
        Column {
            SectionLabel(stringResource(R.string.online_report_title))
            ListTop()
            ListRow(
                headline = stringResource(R.string.online_evidence_title),
                supporting = AnnotatedString(stringResource(R.string.online_evidence_desc)),
                leading = { RowIcon(Icons.Outlined.PhotoCamera) },
                onClick = { evidence = true },
            )
            platforms.forEach { p ->
                ListRow(headline = p.name, leading = { RowIcon(Icons.Outlined.ChatBubbleOutline) }, onClick = { openPlatform = p.name })
            }
        }

        // 4. Help in Kosovo. Numbers open the dialer with the number filled in; she decides to call.
        Column {
            SectionLabel(stringResource(R.string.online_kosovo_title))
            ListTop()
            resources.forEach { r ->
                val desc = stringResource(r.desc)
                ListRow(
                    headline = stringResource(r.name),
                    supporting = buildAnnotatedString {
                        r.phone?.let {
                            withStyle(MeasureStyle.Row.toSpanStyle()) { append(it) }
                            append(" · ")
                        }
                        append(desc)
                    },
                    leading = { RowIcon(if (r.phone != null) Icons.Outlined.Call else Icons.AutoMirrored.Outlined.OpenInNew) },
                    onClick = {
                        open(context, r.phone?.let { Target.Dial(it) } ?: Target.Web(r.url!!))
                    },
                )
            }
        }

        // 5. Mentors whose topics include online harassment.
        Column {
            SectionLabel(stringResource(R.string.online_mentors_title))
            ListTop()
            val topic = stringResource(R.string.topic_online)
            val matching = app.mentors.filter { topic in it.topics }
            if (matching.isEmpty()) {
                ListRow(
                    headline = stringResource(R.string.online_report_mentor),
                    leading = { RowIcon(Icons.Outlined.School) },
                    onClick = { onOpenMentor(null) },
                )
            }
            val rowTemplate = LocalContext.current.resources.getString(R.string.mentor_row)
            matching.forEach { m ->
                ListRow(
                    headline = m.name,
                    supporting = buildMeasured(rowTemplate.replace("%1\$s", m.role), arrayOf("", m.nextFree)),
                    leading = { Initials(m.name) },
                    onClick = { onOpenMentor(m.id) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (evidence) {
        ModalBottomSheet(onDismissRequest = { evidence = false }, containerColor = BlumenColors.Raised) {
            SheetColumn {
                Text(stringResource(R.string.online_evidence_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.online_evidence_steps), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    if (telling) {
        ModalBottomSheet(onDismissRequest = { telling = false }, containerColor = BlumenColors.Raised) {
            TellSheet(app, firstName, onSent = { telling = false })
        }
    }
    checks.firstOrNull { it.id == openCheck }?.let { c ->
        ModalBottomSheet(onDismissRequest = { openCheck = null }, containerColor = BlumenColors.Raised) {
            CheckSheet(
                check = c,
                done = c.id in app.checksDone,
                onOpen = { open(context, c.target) },
                onToggle = { app.toggleCheck(c.id); openCheck = null },
            )
        }
    }
    platforms.firstOrNull { it.name == openPlatform }?.let { p ->
        ModalBottomSheet(onDismissRequest = { openPlatform = null }, containerColor = BlumenColors.Raised) {
            SheetColumn {
                Text(p.name, style = MaterialTheme.typography.headlineSmall)
                // Evidence comes first: on some apps blocking hides the conversation.
                listOf(
                    R.string.online_step_evidence to p.evidence,
                    R.string.online_step_block to p.block,
                    R.string.online_step_report to p.report,
                ).forEach { (label, body) ->
                    Column {
                        SectionLabel(stringResource(label))
                        Text(stringResource(body), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                OutlinedButton(
                    onClick = { open(context, Target.Web(p.helpUrl)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text(stringResource(R.string.online_report_help, p.name))
                }
            }
        }
    }
}

@Composable
private fun TellSheet(app: AppState, firstName: String, onSent: () -> Unit) {
    // All circles start selected; she unticks any she doesn't want told.
    val chosen = remember { mutableStateListOf<String>().apply { addAll(app.circles.map { it.id }) } }
    SheetColumn {
        Text(stringResource(R.string.online_tell_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.online_tell_preview, firstName),
            style = MaterialTheme.typography.bodyLarge,
            color = BlumenColors.InkMuted,
        )
        Column {
            ListTop()
            app.circles.forEach { c ->
                val on = c.id in chosen
                ListRow(
                    headline = c.name,
                    leading = { },
                    onClick = { if (on) chosen.remove(c.id) else chosen.add(c.id) },
                    trailing = { Checkbox(checked = on, onCheckedChange = null) },
                )
            }
        }
        if (chosen.isEmpty()) Text(stringResource(R.string.online_tell_none), style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = {
                // DEMO: no messaging backend yet; records who would be told.
                app.onlineSentTo = app.circles.filter { it.id in chosen }.joinToString(", ") { it.name }
                onSent()
            },
            enabled = chosen.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = BlumenColors.Ink,
                contentColor = BlumenColors.Ground,
                disabledContainerColor = BlumenColors.Rule,
                disabledContentColor = BlumenColors.InkMuted,
            ),
        ) { Text(stringResource(R.string.online_tell_send), style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun CheckSheet(check: Check, done: Boolean, onOpen: () -> Unit, onToggle: () -> Unit) {
    SheetColumn {
        Text(stringResource(check.title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(check.body), style = MaterialTheme.typography.bodyLarge)
        if (check.target != Target.None) {
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(stringResource(if (check.target is Target.Web) R.string.online_check_open_account else R.string.online_check_open))
            }
        }
        Button(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(containerColor = BlumenColors.Ink, contentColor = BlumenColors.Ground),
        ) { Text(stringResource(if (done) R.string.online_check_undo else R.string.online_check_done), style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun SheetColumn(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BlumenSpace.Gutter)
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

private fun open(context: Context, target: Target) {
    val intent = when (target) {
        is Target.Setting -> Intent(target.action)
        is Target.Web -> Intent(Intent.ACTION_VIEW, Uri.parse(target.url))
        is Target.Dial -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + target.number.replace(" ", "")))
        Target.None -> return
    }
    // Some phones don't have every settings screen; fall back to the main Settings app.
    runCatching { context.startActivity(intent) }.onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
}
