package com.tanu.alarm.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.Perms
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.Alarm
import com.tanu.alarm.data.AlarmStore
import com.tanu.alarm.data.SettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val menu = listOf(
    "home" to "⏰  Alarms",
    "tone" to "🎵  Tone & Voice",
    "notes" to "💌  Love Notes",
    "theme" to "🎨  Theme",
    "settings" to "⚙️  Settings",
    "about" to "💗  About"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(resumeTick: Int, onRefresh: () -> Unit) {
    val ctx = LocalContext.current
    val st = remember { SettingsStore(ctx) }
    val store = remember { AlarmStore(ctx) }
    var theme by remember { mutableIntStateOf(st.theme) }
    var darkMode by remember { mutableIntStateOf(st.dark) }
    var unlocked by remember { mutableStateOf(false) }
    var alarms by remember { mutableStateOf(store.all()) }
    var screen by remember { mutableStateOf("home") }
    var editing by remember { mutableStateOf<Alarm?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var togetherTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) { nowMs = System.currentTimeMillis(); delay(20_000) }
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onRefresh() }
    LaunchedEffect(unlocked) {
        if (unlocked) {
            AlarmScheduler.rescheduleAll(ctx)
            if (Build.VERSION.SDK_INT >= 33 && !Perms.notif(ctx)) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val dark = when (darkMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    TanuTheme(theme, dark) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            if (!unlocked) {
                LockScreen { unlocked = true }
            } else {
                val drawer = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val go: (String) -> Unit = { s -> screen = s; scope.launch { drawer.close() } }
                BackHandler(enabled = screen != "home" || drawer.isOpen) {
                    if (drawer.isOpen) scope.launch { drawer.close() } else screen = "home"
                }

                fun refresh() { alarms = store.all() }

                ModalNavigationDrawer(
                    drawerState = drawer,
                    drawerContent = {
                        ModalDrawerSheet {
                            Box(
                                Modifier.fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                                    .padding(24.dp)
                            ) {
                                Column {
                                    Text("💗", fontSize = 40.sp)
                                    Text("Tanu", color = Color.White, fontSize = 34.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold)
                                    Text("Tanvi ke liye, pyaar se", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                                }
                            }
                            Column(Modifier.padding(top = 12.dp)) {
                                menu.forEach { (key, label) ->
                                    NavigationDrawerItem(
                                        label = { Text(label, fontSize = 16.sp) },
                                        selected = screen == key,
                                        onClick = { go(key) },
                                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text("Tanu 💗", fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = MaterialTheme.colorScheme.primary)
                                },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawer.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                            )
                        },
                        floatingActionButton = {
                            if (screen == "home") FloatingActionButton(
                                onClick = { editing = null; screen = "editor" },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) { Icon(Icons.Default.Add, contentDescription = "Add alarm") }
                        }
                    ) { pad ->
                        Box(Modifier.padding(pad).fillMaxSize()) {
                            when (screen) {
                                "home" -> {
                                    val daily = remember { Messages.forToday() }
                                    val streak = remember(resumeTick, screen) { st.streak }
                                    val together = remember(resumeTick, togetherTick) { st.togetherDays() }
                                    val needPerm = remember(resumeTick) { Perms.missingCritical(ctx) }
                                    HomeScreen(
                                        alarms = alarms, nowMs = nowMs, daily = daily, together = together,
                                        streak = streak, needPerm = needPerm, onPerm = { screen = "settings" },
                                        onEdit = { editing = it; screen = "editor" },
                                        onToggle = { a, on ->
                                            val n = a.copy(enabled = on)
                                            store.save(n)
                                            if (on) {
                                                AlarmScheduler.schedule(ctx, n)
                                                val t = AlarmScheduler.nextTrigger(n)
                                                Toast.makeText(ctx, "Alarm ${countdown(t - System.currentTimeMillis())} me bajega 💗", Toast.LENGTH_SHORT).show()
                                            } else AlarmScheduler.cancel(ctx, n.id)
                                            refresh()
                                        },
                                        onDelete = { a ->
                                            AlarmScheduler.cancel(ctx, a.id)
                                            store.delete(a.id)
                                            refresh()
                                        }
                                    )
                                }
                                "editor" -> key(editing?.id ?: -1) {
                                    EditorScreen(
                                        initial = editing,
                                        onSave = { h, m, days, label ->
                                            val a = Alarm(editing?.id ?: store.newId(), h, m, days, label, true)
                                            store.save(a)
                                            AlarmScheduler.schedule(ctx, a)
                                            refresh()
                                            screen = "home"
                                            val t = AlarmScheduler.nextTrigger(a)
                                            Toast.makeText(ctx, "Alarm ${countdown(t - System.currentTimeMillis())} me bajega 💗", Toast.LENGTH_LONG).show()
                                        },
                                        onCancel = { screen = "home" }
                                    )
                                }
                                "tone" -> ToneScreen()
                                "notes" -> NotesScreen()
                                "theme" -> ThemeScreen(
                                    theme, darkMode,
                                    onTheme = { theme = it; st.theme = it },
                                    onDark = { darkMode = it; st.dark = it }
                                )
                                "settings" -> SettingsScreen(resumeTick, onRefresh) { togetherTick++ }
                                "about" -> AboutScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
