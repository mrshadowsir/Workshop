package com.tanu.alarm.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.Alarm
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    alarms: List<Alarm>,
    nowMs: Long,
    daily: String,
    together: Long?,
    streak: Int,
    questsDone: Int,
    needPerm: Boolean,
    onPerm: () -> Unit,
    onHidePerm: () -> Unit,
    onEdit: (Alarm) -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
    onDelete: (Alarm) -> Unit
) {
    val next = AlarmScheduler.nextOverall(alarms, nowMs)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Header(nowMs, next?.second, daily, together, streak, questsDone) }
        if (needPerm) item { PermBanner(onPerm, onHidePerm) }
        if (alarms.isEmpty()) item { EmptyState() }
        itemsIndexed(alarms, key = { _, a -> a.id }) { i, a ->
            AlarmCard(a, i, onEdit, onToggle, onDelete, Modifier.animateItemPlacement())
        }
    }
}

@Composable
private fun Header(nowMs: Long, nextMs: Long?, daily: String, together: Long?, streak: Int, questsDone: Int) {
    val hour = remember(nowMs) { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greet = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        hour < 21 -> "Good Evening"
        else -> "Good Night"
    }
    val badge = when {
        streak >= 30 -> " 👑"
        streak >= 7 -> " 🌷"
        else -> ""
    }
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.secondary
    val t = rememberInfiniteTransition(label = "header")
    val shift = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse), label = "shift"
    )
    val bell = t.animateFloat(
        -10f, 10f, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bell"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(c1, c2, c1),
                        start = Offset(size.width * shift.value, 0f),
                        end = Offset(size.width * (shift.value + 1f), size.height),
                        tileMode = TileMode.Mirror
                    ),
                    cornerRadius = CornerRadius(32.dp.toPx())
                )
                if (SciFx.on) hudOverlay(Color.White, shift.value)
                // chamakti shine patti
                val sx = size.width * (-0.3f + 1.6f * shift.value)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
                        start = Offset(sx - size.width * 0.18f, 0f),
                        end = Offset(sx + size.width * 0.18f, size.height)
                    ),
                    cornerRadius = CornerRadius(32.dp.toPx())
                )
            }
            .padding(22.dp)
    ) {
        Box(Modifier.align(Alignment.TopEnd), contentAlignment = Alignment.Center) {
            if (SciFx.on) HoloRing(58.dp, color = Color.White)
            Text("⏰", fontSize = 26.sp, modifier = Modifier.graphicsLayer { rotationZ = bell.value })
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "$greet Tanvi 💗", color = Color.White,
                fontFamily = FontFamily.Cursive, fontSize = 34.sp, fontWeight = FontWeight.Bold
            )
            Text(
                if (nextMs != null) "Next alarm: ${countdown(nextMs - nowMs)} me" else "Koi alarm set nahi",
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium
            )
            Text(daily, color = Color.White.copy(alpha = 0.92f), fontSize = 14.sp, lineHeight = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("🔥 $streak din$badge")
                if (questsDone > 0) Chip("🎯 $questsDone quests")
            }
            if (together != null && together >= 0) Chip("💞 $together din saath")
        }
    }
}

@Composable
private fun Chip(text: String) {
    Box(
        Modifier
            .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
}

@Composable
private fun PermBanner(onPerm: () -> Unit, onHide: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onPerm() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(Modifier.padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "💡 Optional: kuch settings allow karoge to alarm aur pakka bajega. Dabao →",
                modifier = Modifier.weight(1f), fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            TextButton(onClick = onHide) { Text("Baad me", fontSize = 12.sp) }
        }
    }
}

/** Mon..Sun chips: jo din ON hain wo gulabi */
@Composable
private fun DayChips(days: Set<Int>) {
    val order = listOf(2 to "M", 3 to "T", 4 to "W", 5 to "T", 6 to "F", 7 to "S", 1 to "S")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        order.forEach { (d, l) ->
            val on = days.isEmpty() || d in days
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(l, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("🌸", fontSize = 56.sp)
        Text("Koi alarm nahi", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Neeche + dabao aur subah ka pyaara alarm lagao",
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AlarmCard(
    a: Alarm,
    index: Int,
    onEdit: (Alarm) -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
    onDelete: (Alarm) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val (t, ap) = timeParts(a.hour, a.minute)
    var confirmDel by remember { mutableStateOf(false) }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 90L)
        appear.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = appear.value.coerceIn(0f, 1f)
                translationY = (1f - appear.value) * 60f
            }
            .clickable { Hx.tick(view); onEdit(a) }
            .neonBorder(30.dp, a.enabled),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).alpha(if (a.enabled) 1f else 0.45f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(t, fontSize = 44.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.primary)
                    Text(" $ap", fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.primary)
                }
                DayChips(a.days)
                Text(
                    buildString {
                        if (a.days.isEmpty()) append("Ek baar")
                        if (a.label.isNotBlank()) { if (isNotEmpty()) append("  •  "); append(a.label) }
                        if (a.lock == 2) { if (isNotEmpty()) append("  •  "); append("7 baje wala pause ho to apne aap ON") }
                    },
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (a.lock == 0) IconButton(onClick = { Hx.tick(view); confirmDel = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = a.enabled, enabled = a.lock != 2,
                onCheckedChange = { Hx.tick(view); onToggle(a, it) }
            )
        }
    }
    if (confirmDel) {
        AlertDialog(
            onDismissRequest = { confirmDel = false },
            title = { Text("Alarm delete karein? 🗑️") },
            text = { Text("${timeParts(a.hour, a.minute).first} ${timeParts(a.hour, a.minute).second} ka alarm hamesha ke liye hat jayega.") },
            confirmButton = { TextButton(onClick = { Hx.ok(view); confirmDel = false; onDelete(a) }) { Text("Haan, delete") } },
            dismissButton = { TextButton(onClick = { Hx.tick(view); confirmDel = false }) { Text("Nahi") } }
        )
    }
}
