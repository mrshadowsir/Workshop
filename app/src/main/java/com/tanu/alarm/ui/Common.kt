package com.tanu.alarm.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp

@Composable
fun FallingHearts(count: Int = 14, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "hearts")
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        for (i in 0 until count) {
            val p = t.animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 4200 + (i * 397) % 3000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = StartOffset((i * 350) % 3000)
                ),
                label = "heart$i"
            )
            val x = (((i * 137) % 100) / 100f * (w - 90).coerceAtLeast(1)).toInt()
            Text(
                "💗", fontSize = (18 + (i % 4) * 6).sp,
                modifier = Modifier.offset { IntOffset(x, (p.value * (h + 140) - 90).toInt()) }
            )
        }
    }
}

fun countdown(ms: Long): String {
    val m = ms / 60000
    if (m < 1) return "1 minute se kam"
    val d = m / 1440
    val h = (m % 1440) / 60
    val mi = m % 60
    return buildString {
        if (d > 0) append("${d}d ")
        if (h > 0) append("${h}h ")
        append("${mi}m")
    }
}

fun timeParts(hour: Int, minute: Int): Pair<String, String> {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    return String.format("%d:%02d", h12, minute) to (if (hour < 12) "AM" else "PM")
}

private val dayNames = mapOf(1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed", 5 to "Thu", 6 to "Fri", 7 to "Sat")
val dayOrder = listOf(2, 3, 4, 5, 6, 7, 1)

fun daysText(days: Set<Int>): String = when {
    days.isEmpty() -> "Ek baar"
    days.size == 7 -> "Roz"
    else -> dayOrder.filter { days.contains(it) }.joinToString(" ") { dayNames[it] ?: "" }
}
