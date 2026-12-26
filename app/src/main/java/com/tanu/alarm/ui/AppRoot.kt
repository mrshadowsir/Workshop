package com.tanu.alarm.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.platform.LocalView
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
    "timer" to "⏳  Timer",
    "quests" to "🎮  Games & Quests",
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
    val view = LocalView.current
    val st = remember { SettingsStore(ctx) }
    val store = remember { AlarmStore(ctx) }
    var theme by remember { mutableIntStateOf(st.theme) }
    var darkMode by remember { mutableIntStateOf(st.dark) }
    var alarms by remember { mutableStateOf(store.all()) }
    LaunchedEffect(resumeTick) { alarms = store.all() }
    var screen by remember { mutableStateOf("home") }
    var editing by remember { mutableStateOf<Alarm?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var togetherTick by remember { mutableIntStateOf(0) }
    var skipGate by remember { mutableStateOf(false) }
    var permHide by remember { mutableStateOf(st.permHintHidden) }
    var booting by remember { mutableStateOf(SciFx.on) }

    // Foreground me hi chalta hai; app band/background => koi kaam nahi (battery safe)
    LaunchedEffect(Unit) {
        while (true) { nowMs = System.currentTimeMillis(); delay(20_000) }
    }

    val critical = remember(resumeTick) { Perms.critical(ctx) }
    val allOk = remember(resumeTick) { Perms.all(ctx) }
    val showGate = !st.gateSeen && !allOk && !skipGate

    val dark = when (darkMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    TanuTheme(theme, dark) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            if (showGate) {
                // Pehli baar: optional settings screen (Skip hamesha milta hai)
                PermGate(resumeTick, critical, onRefresh) { st.gateSeen = true; skipGate = true }
            } else {
                val drawer = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val go: (String) -> Unit = { s -> Hx.tick(view); screen = s; scope.launch { drawer.close() } }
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
                                    TanuLogo(64.dp)
                                    Text("ST", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GradientTitle("ST", 30.sp)
                                        Text(" 💗", fontSize = 22.sp)
                                    }
                                },
                                navigationIcon = {
                                    IconButton(onClick = { Hx.tick(view); scope.launch { drawer.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                            )
                        },
                        bottomBar = {
                            if (screen != "editor") {
                                NavigationBar(modifier = Modifier.neonTopLine(), containerColor = MaterialTheme.colorScheme.surface) {
                                    listOf(
                                        Triple("home", "⏰", "Alarms"),
                                        Triple("timer", "⏳", "Timer"),
                                        Triple("quests", "🎮", "Games"),
                                        Triple("notes", "💌", "Notes"),
                                        Triple("settings", "⚙️", "Settings")
                                    ).forEach { (key, em, lb) ->
                                        NavigationBarItem(
                                            selected = screen == key,
                                            onClick = { go(key) },
                                            icon = { Text(em, fontSize = 22.sp) },
                                            label = { Text(lb, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            if (screen == "home") PulseFab { Hx.ok(view); editing = null; screen = "editor" }
                        }
                    ) { pad ->
                        Box(Modifier.padding(pad).fillMaxSize()) {
                            Backdrop()
                            if (SciFx.on) SciFiBackdrop()
                            if (screen == "home") FallingHearts(6)
                            AnimatedContent(
                                targetState = screen,
                                transitionSpec = {
                                    (fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 10 } +
                                        androidx.compose.animation.scaleIn(tween(350), initialScale = 0.92f)) togetherWith fadeOut(tween(120))
                                },
                                label = "screen"
                            ) { sc ->
                                when (sc) {
                                    "home" -> {
                                        val daily = remember { Messages.forToday() }
                                        val streak = remember(resumeTick, screen) { st.streak }
                                        val qDone = remember(resumeTick, screen) { st.questsDone }
                                        val together = remember(resumeTick, togetherTick) { st.togetherDays() }
                                        val needPerm = remember(resumeTick, permHide) { Perms.missingCritical(ctx) && !permHide }
                                        HomeScreen(
                                            alarms = alarms, nowMs = nowMs, daily = daily, together = together,
                                            streak = streak, questsDone = qDone, needPerm = needPerm,
                                            onPerm = { screen = "settings" },
                                            onHidePerm = { st.permHintHidden = true; permHide = true },
                                            onEdit = { editing = it; screen = "editor" },
                                            onToggle = toggle@{ a, on ->
                                                if (a.lock == 2) return@toggle
                                                val n = a.copy(enabled = on)
                                                store.save(n)
                                                if (on) {
                                                    AlarmScheduler.schedule(ctx, n)
                                                    val t = AlarmScheduler.nextTrigger(n)
                                                    Toast.makeText(ctx, "Alarm ${countdown(t - System.currentTimeMillis())} me bajega 💗", Toast.LENGTH_SHORT).show()
                                                } else AlarmScheduler.cancel(ctx, n.id)
                                                AlarmScheduler.rescheduleAll(ctx)
                                                if (n.lock == 1 && !on) Toast.makeText(ctx, "Sirf ek baar 8 baje bajega, uske baad 7 baje apne aap ON 💗", Toast.LENGTH_SHORT).show()
                                                refresh()
                                            },
                                            onDelete = del@{ a ->
                                                if (a.lock != 0) return@del
                                                AlarmScheduler.cancel(ctx, a.id)
                                                store.delete(a.id)
                                                com.tanu.alarm.widget.NextAlarmWidget.update(ctx)
                                                refresh()
                                            }
                                        )
                                    }
                                    "editor" -> key(editing?.id ?: -1) {
                                        EditorScreen(
                                            initial = editing,
                                            onSave = { h, m, days, label ->
                                                val ed = editing
                                                val a = Alarm(
                                                    ed?.id ?: store.newId(), h, m, days, label,
                                                    if (ed != null && ed.lock != 0) ed.enabled else true, ed?.lock ?: 0
                                                )
                                                store.save(a)
                                                AlarmScheduler.rescheduleAll(ctx)
                                                refresh()
                                                screen = "home"
                                                val t = AlarmScheduler.nextTrigger(a)
                                                Toast.makeText(ctx, "Alarm ${countdown(t - System.currentTimeMillis())} me bajega 💗", Toast.LENGTH_LONG).show()
                                            },
                                            onCancel = { screen = "home" }
                                        )
                                    }
                                    "timer" -> TimerScreen()
                                    "quests" -> QuestsScreen()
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
                            RoamingTeddy(Modifier.fillMaxSize())
                        }
                    }
                }
            }
            if (booting && !showGate) BootOverlay { booting = false }
        }
    }
}
