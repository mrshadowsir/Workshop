package com.tanu.alarm.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.Perms
import com.tanu.alarm.data.SettingsStore
import kotlinx.coroutines.delay

/**
 * Pehli baar ye screen: permissions OPTIONAL (Skip hamesha milta hai). Baad me Settings me bhi mil jayengi.
 */
@Composable
fun PermGate(resumeTick: Int, critical: Boolean, onRefresh: () -> Unit, onSkip: () -> Unit) {
    val ctx = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onRefresh() }
    val s = remember(resumeTick) {
        listOf(Perms.notif(ctx), Perms.fullScreen(ctx), Perms.battery(ctx), Perms.dnd(ctx))
    }
    val doneCount = s.count { it }
    val shown = remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        for (i in 1..6) { delay(110); shown.intValue = i }
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
            )
        )
    ) {
        Backdrop()
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TanuLogo(96.dp)
            GradientTitle("ST", 48.sp)
            Text("Alarm aur pakka bajega ✨", fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                "Ye sab optional hain 💗 Jo chaho allow karo, ya seedha Skip karke app kholo. Baad me Settings me bhi mil jayengi.",
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val rows: List<Triple<String, String, () -> Unit>> = listOf(
                Triple("🔔 Notifications", "Alarm screen dikhane ke liye", {
                    if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else Perms.openNotifSettings(ctx)
                }),
                Triple("📱 Full-screen alarm", "Lock screen par alarm khulne ke liye (Android 14+)", { Perms.openFullScreen(ctx) }),
                Triple("🔋 Battery unrestricted", "List me Tanu dhundo > Unrestricted / Allow (ye background me battery nahi khata)", { Perms.openBattery(ctx) }),
                Triple("🔕 Do Not Disturb access", "DND / silent me bhi alarm bajne ke liye", { Perms.openDnd(ctx) })
            )
            rows.forEachIndexed { i, r ->
                AnimatedVisibility(
                    visible = shown.intValue > i,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 3 }
                ) {
                    PermRow(r.first, r.second, s[i], r.third)
                }
            }

            Text("$doneCount / 4 allow (optional)", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            androidx.compose.material3.Button(onClick = onSkip) {
                Text(if (doneCount == 4) "App kholo 💗" else "Skip, app kholo 💗")
            }
        }
    }
}

/** Menu > Quests: kitne quests, kaun kaun se, aur try karne ka button */
@Composable
fun QuestsScreen() {
    val ctx = LocalContext.current
    val view = LocalView.current
    val st = remember { SettingsStore(ctx) }
    var count by remember { mutableIntStateOf(st.questCount) }
    var on by remember { mutableStateOf(st.enabledQuests()) }
    var trying by remember { mutableStateOf<QuestDef?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎮 Alarm band karne ke games & quests", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text(
                        "Har alarm par itne quests random aayenge (jo ON hain unme se). Hamesha 3 quests ON rehte hain: ek OFF karo to agla apne aap ON, ek ON karo to sabse purana OFF. Sab solve karo tab alarm band hoga.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedButton(onClick = { Hx.tick(view); count = (count - 1).coerceAtLeast(1); st.questCount = count }) { Text("−") }
                        Text("$count", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        OutlinedButton(onClick = { Hx.tick(view); count = (count + 1).coerceAtMost(5); st.questCount = count }) { Text("+") }
                    }
                }
            }
        }
        items(Quests.all, key = { it.id }) { q ->
            Card(
                Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(q.emoji, fontSize = 28.sp)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(q.title, fontWeight = FontWeight.Medium)
                        Text(q.desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { Hx.tick(view); trying = q }) { Text("Try ▶") }
                    Switch(
                        checked = q.id in on,
                        onCheckedChange = { want ->
                            val before = st.enabledQuests()
                            st.toggleQuest(q.id, want, Quests.all.map { it.id })
                            on = st.enabledQuests()
                            Hx.tick(view)
                            val swapped = if (want) before - on else on - before
                            swapped.firstOrNull()?.let { sid ->
                                val d = Quests.get(sid)
                                Toast.makeText(
                                    ctx, if (want) "${d.emoji} ${d.title} OFF ho gaya (3 hi ON rehte hain)" else "${d.emoji} ${d.title} ON ho gaya",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }

    trying?.let { q ->
        AlertDialog(
            onDismissRequest = { trying = null },
            title = { Text("${q.emoji} ${q.title}") },
            text = {
                QuestHost(q.id) {
                    Hx.ok(view)
                    Toast.makeText(ctx, "Shabaash 💗", Toast.LENGTH_SHORT).show()
                    trying = null
                }
            },
            confirmButton = { TextButton(onClick = { trying = null }) { Text("Band karo") } }
        )
    }
}
