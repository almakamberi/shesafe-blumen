package com.blumen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import com.blumen.app.ui.home.DemoHome
import com.blumen.app.ui.home.HomeScreen
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Debug builds only: `adb shell am start -n com.blumen.app/.MainActivity --es demo empty`
        // picks a synthetic Home state for screenshots (typical, empty, bt_off, paused, discreet).
        val demo = if (BuildConfig.DEBUG) intent.getStringExtra("demo") else null
        setContent { BlumenTheme { BlumenApp(demo) } }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Outlined.Home),
    Mentors("Mentors", Icons.Outlined.School),
    Circles("Circles", Icons.Outlined.Groups),
    Me("Me", Icons.Outlined.AccountCircle),
}

@Composable
private fun BlumenApp(demo: String? = null) {
    val base = when (demo) {
        "empty" -> DemoHome.Empty
        "bt_off" -> DemoHome.BluetoothOff
        "paused" -> DemoHome.Paused
        "discreet" -> DemoHome.Discreet
        else -> DemoHome.Typical
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var helping by rememberSaveable { mutableStateOf(base.helping) }
    var discreet by rememberSaveable { mutableStateOf(base.discreet) }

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
                            label = { Text(t.label) },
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
            Tab.Home -> HomeScreen(
                state = base.copy(helping = helping, discreet = discreet),
                // TODO(next step): navigate to the Countdown screen (7 s + Cancel with PIN).
                onSendAlert = {},
                onTogglePause = { helping = !helping },
                onTurnOnBluetooth = {},
                onOpenSession = {},
                onWalkMeHome = {},
                onFakeCall = {},
                contentPadding = padding,
            )
            Tab.Me -> MeScreen(discreet = discreet, onDiscreetChange = { discreet = it }, modifier = Modifier.padding(padding))
            else -> Placeholder(tab.label, Modifier.padding(padding))
        }
    }
}

/** Minimal Me screen so the Discreet Home toggle is reachable in the demo. */
@Composable
private fun MeScreen(discreet: Boolean, onDiscreetChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Me", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = discreet, role = Role.Switch, onValueChange = onDiscreetChange)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Discreet Home", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Send alert shows as a normal list row",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BlumenColors.InkMuted,
                )
            }
            Switch(checked = discreet, onCheckedChange = null)
        }
    }
}

@Composable
private fun Placeholder(title: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$title is coming next", color = BlumenColors.InkMuted)
    }
}
