package com.blumen.app

import android.content.Intent
import com.blumen.app.ui.online.OnlineScreen
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.blumen.app.net.AlertReporter
import com.blumen.app.ui.AppState
import com.blumen.app.ui.alert.AlertPhase
import com.blumen.app.ui.alert.AlertState
import com.blumen.app.ui.alert.CountdownScreen
import com.blumen.app.ui.alert.SentScreen
import com.blumen.app.ui.circles.CirclesScreen
import com.blumen.app.ui.home.DemoHome
import com.blumen.app.ui.home.HomeScreen
import com.blumen.app.ui.me.MeScreen
import com.blumen.app.ui.mentors.MentorsScreen
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenTheme

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(Language.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Disguised: keep b.lumen out of the recent-apps thumbnail and screenshots.
        if (Prefs.disguised(this)) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        // Debug builds only, for screenshots:
        //   adb shell am start -n com.blumen.app/.MainActivity --es demo empty
        //   (typical, empty, bt_off, paused, discreet)  and  --es tab mentors|circles|me
        val demo = if (BuildConfig.DEBUG) intent.getStringExtra("demo") else null
        val startTab = if (BuildConfig.DEBUG) intent.getStringExtra("tab") else null
        setContent { BlumenTheme { BlumenApp(demo, startTab) } }
    }
}

private enum class Tab(@StringRes val label: Int, val icon: ImageVector) {
    Home(R.string.tab_home, Icons.Outlined.Home),
    Mentors(R.string.tab_mentors, Icons.Outlined.School),
    Circles(R.string.tab_circles, Icons.Outlined.Groups),
    Me(R.string.tab_me, Icons.Outlined.AccountCircle),
}

@Composable
private fun BlumenApp(demo: String? = null, startTab: String? = null) {
    val base = when (demo) {
        "empty" -> DemoHome.Empty
        "bt_off" -> DemoHome.BluetoothOff
        "paused" -> DemoHome.Paused
        "discreet" -> DemoHome.Discreet
        else -> DemoHome.Typical
    }
    val context = LocalContext.current
    val app = remember {
        AppState(context).apply {
            helping = base.helping
            discreet = base.discreet
        }
    }
    var tab by rememberSaveable {
        mutableStateOf(Tab.entries.firstOrNull { it.name.equals(startTab, ignoreCase = true) } ?: Tab.Home)
    }
    val alert = remember { AlertState() }
    var online by rememberSaveable { mutableStateOf(false) }
    // A mentor to open when the Mentors tab next shows, e.g. from Safe online.
    var mentorToOpen by rememberSaveable { mutableStateOf<String?>(null) }

    // The team's log copy of the alert follows the counts. AlertReporter never blocks or
    // shows anything: the nearby alert does not wait for, or depend on, the server.
    val alertId = alert.alertId
    LaunchedEffect(alertId) {
        if (alertId == null) return@LaunchedEffect
        snapshotFlow { alert.reached to alert.responders.size }
            .collect { (reached, responders) -> AlertReporter.counts(alertId, reached, responders) }
    }

    // The alert flow takes the whole screen: no navigation bar, nothing else competing.
    // Surface sets white as the default text colour (Scaffold does this for the tabs).
    if (alert.phase != AlertPhase.None) {
        Surface(color = BlumenColors.Ground, contentColor = BlumenColors.Ink) {
            when (alert.phase) {
                AlertPhase.Countdown -> CountdownScreen(
                    helpersNearby = base.helpersNearby,
                    checkPin = { app.checkPin(it) },
                    onSend = {
                        alert.send()
                        AlertReporter.sent(context, alert.alertId!!, alert.pseudonym, alert.reached)
                    },
                    onCancelled = { alert.end() },
                )
                AlertPhase.Sent -> SentScreen(
                    alert = alert,
                    checkPin = { app.checkPin(it) },
                    onEnded = {
                        alert.alertId?.let(AlertReporter::ended)
                        alert.end()
                    },
                )
                AlertPhase.None -> Unit
            }
        }
        return
    }

    Scaffold(
        containerColor = BlumenColors.Ground,
        bottomBar = {
            Column {
                HorizontalDivider(color = BlumenColors.Rule)
                NavigationBar(containerColor = BlumenColors.Ground) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(stringResource(t.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BlumenColors.Ground,
                                indicatorColor = BlumenColors.Ink,
                                selectedTextColor = BlumenColors.Ink,
                                unselectedIconColor = BlumenColors.InkMuted,
                                unselectedTextColor = BlumenColors.InkMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        when (tab) {
            Tab.Home -> if (online) OnlineScreen(
                app = app,
                firstName = base.firstName,
                onBack = { online = false },
                onOpenMentor = { id -> mentorToOpen = id; online = false; tab = Tab.Mentors },
                contentPadding = padding,
            ) else HomeScreen(
                state = base.copy(helping = app.helping, discreet = app.discreet),
                onSendAlert = { alert.start() },
                onTogglePause = { app.helping = !app.helping },
                onTurnOnBluetooth = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                onOpenSession = { tab = Tab.Mentors },
                onWalkMeHome = {},
                onFakeCall = {},
                onSafeOnline = { online = true },
                contentPadding = padding,
            )
            Tab.Mentors -> MentorsScreen(app, padding, openMentorId = mentorToOpen, onMentorOpened = { mentorToOpen = null })
            Tab.Circles -> CirclesScreen(app, padding)
            Tab.Me -> MeScreen(app, firstName = base.firstName, contentPadding = padding)
        }
    }
}
