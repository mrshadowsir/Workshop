package com.tanu.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.timer.TimerReceiver
import kotlinx.coroutines.delay

@Composable
fun TimerScreen() {
    val ctx = LocalContext.current
    var end by remember { mutableLongStateOf(TimerReceiver.endAt(ctx)) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var min by remember { mutableIntStateOf(5) }
    var total by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            end = TimerReceiver.endAt(ctx)
            delay(300)
        }
    }
    val left = (end - now).coerceAtLeast(0L)
    val running = left > 0
    val sec = if (running) (left + 999) / 1000 else min * 60L
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { if (running && total > 0) (left.toFloat() / total).coerceIn(0f, 1f) else 1f },
                modifier = Modifier.size(240.dp), strokeWidth = 12.dp
            )
            Text("%02d:%02d".format(sec / 60, sec % 60), fontSize = 48.sp, color = MaterialTheme.colorScheme.onBackground)
        }
        if (running) {
            Button(onClick = { TimerReceiver.stop(ctx); end = 0L }) { Text("Stop") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (m in listOf(5, 10, 30)) OutlinedButton(onClick = { min = m }) { Text("$m min") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(onClick = { if (min > 1) min-- }) { Text("−1") }
                OutlinedButton(onClick = { if (min < 180) min++ }) { Text("+1") }
            }
            Button(onClick = {
                total = min * 60_000L
                TimerReceiver.start(ctx, min)
                end = TimerReceiver.endAt(ctx)
                now = System.currentTimeMillis()
            }) { Text("Start ⏳") }
        }
    }
}

@Composable
fun TimerDoneScreen(onStop: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFF4A1F78)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically)
    ) {
        Text("Timer khatam ⏳", fontSize = 32.sp, color = Color.White)
        Button(onClick = onStop, modifier = Modifier.size(width = 200.dp, height = 64.dp)) { Text("Band karo", fontSize = 20.sp) }
    }
}
