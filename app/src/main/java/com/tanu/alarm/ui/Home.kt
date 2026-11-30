package com.tanu.alarm.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.Alarm
import java.util.Calendar

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    alarms: List<Alarm>,
    nowMs: Long,
    daily: String,
    together: Long?,
    streak: Int,
    needPerm: Boolean,
    onPerm: () -> Unit,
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
        item { Header(nowMs, next?.second, daily, together, streak) }
        if (needPerm) item { PermBanner(onPerm) }
        if (alarms.isEmpty()) item { EmptyState() }
        items(alarms, key = { it.id }) { a ->
            AlarmCard(a, onEdit, onToggle, onDelete, Modifier.animateItemPlacement())
        }
    }
}

@Composable
private fun Header(nowMs: Long, nextMs: Long?, daily: String, together: Long?, streak: Int) {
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
                RoundedCornerShape(32.dp)
            )
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "$greet Tanvi 💗", color = Color.White,
                fontFamily = FontFamily.Cursive, fontSize = 34.sp, fontWeight = FontWeight.Bold
            )
            Text(
                if (nextMs != null) "⏰ Next alarm: ${countdown(nextMs - nowMs)} me" else "⏰ Koi alarm set nahi",
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium
            )
            Text(daily, color = Color.White.copy(alpha = 0.92f), fontSize = 14.sp, lineHeight = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("🔥 $streak din$badge")
                if (together != null && together >= 0) Chip("💞 $together din saath")
            }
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
private fun PermBanner(onPerm: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onPerm() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            "⚠️ Alarm pakka bajne ke liye kuch permissions baaki hain. Yahan dabao →",
            modifier = Modifier.padding(16.dp), fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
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
    onEdit: (Alarm) -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
    onDelete: (Alarm) -> Unit,
    modifier: Modifier = Modifier
) {
    val (t, ap) = timeParts(a.hour, a.minute)
    Card(
        modifier = modifier.fillMaxWidth().clickable { onEdit(a) },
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
                Text(
                    buildString {
                        append(daysText(a.days))
                        if (a.label.isNotBlank()) append("  •  ").append(a.label)
                    },
                    fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onDelete(a) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = a.enabled, onCheckedChange = { onToggle(a, it) })
        }
    }
}
