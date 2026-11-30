package com.tanu.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.tanu.alarm.data.Alarm

private val dayLetters = mapOf(1 to "S", 2 to "M", 3 to "T", 4 to "W", 5 to "T", 6 to "F", 7 to "S")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initial: Alarm?,
    onSave: (hour: Int, minute: Int, days: Set<Int>, label: String) -> Unit,
    onCancel: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initial?.hour ?: 7, initialMinute = initial?.minute ?: 0, is24Hour = false
    )
    val view = LocalView.current
    var days by remember { mutableStateOf(initial?.days ?: (1..7).toSet()) }
    var label by remember { mutableStateOf(initial?.label ?: "") }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TimePicker(state = state)
        Text("Repeat (default: roz, khali = ek baar)", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (d in dayOrder) {
                val sel = days.contains(d)
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { Hx.tick(view); days = if (sel) days - d else days + d },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        dayLetters[d] ?: "",
                        color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        OutlinedTextField(
            value = label, onValueChange = { label = it.take(40) },
            label = { Text("Label (optional)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(
                onClick = { Hx.ok(view); onSave(state.hour, state.minute, days, label.trim()) },
                modifier = Modifier.weight(1f)
            ) { Text("Save 💗") }
        }
    }
}
