package com.tanu.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/*
 * Morning games (T45). Sab ek-do minute ke, keyboard nahi chahiye.
 * Quests.kt ke QuestHost se bulaye jaate hain: id = catch / match / lights / react
 */

// ============================================================ 1) DIL PAKDO (heart catch)
@Composable
fun CatchGame(onSolved: () -> Unit) {
    val view = LocalView.current
    val need = 8
    val cells = 12
    var caught by remember { mutableIntStateOf(0) }
    var cell by remember { mutableIntStateOf(Random.nextInt(cells)) }

    // Dil 1.1 sec me nahi pakda to dusri jagah kood jata hai
    LaunchedEffect(cell) {
        delay(1100)
        cell = (cell + 1 + Random.nextInt(cells - 1)) % cells
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Dil pakdo 💗  $caught / $need", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        for (r in 0 until 4) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0 until 3) {
                    val i = r * 3 + c
                    Box(
                        Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                if (i == cell) {
                                    Hx.tick(view)
                                    val n = caught + 1
                                    caught = n
                                    if (n >= need) {
                                        onSolved()
                                    } else {
                                        cell = (cell + 1 + Random.nextInt(cells - 1)) % cells
                                    }
                                } else {
                                    Hx.bad(view)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (i == cell) Text("💗", fontSize = 30.sp)
                    }
                }
            }
        }
    }
}

// ============================================================ 2) JODI MILAO (memory cards)
private val matchEmojis = listOf("💗", "🌸", "🍓", "🦋", "⭐", "🍫", "🌙", "🎀")

@Composable
fun MatchGame(onSolved: () -> Unit) {
    val view = LocalView.current
    val pairs = 6
    val cards = remember { matchEmojis.shuffled().take(pairs).let { (it + it).shuffled() } }
    var faceUp by remember { mutableStateOf(listOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(faceUp) {
        if (faceUp.size == 2) {
            busy = true
            val a = faceUp[0]
            val b = faceUp[1]
            moves++
            if (cards[a] == cards[b]) {
                delay(300)
                val m = matched + a + b
                matched = m
                Hx.ok(view)
                if (m.size >= cards.size) onSolved()
            } else {
                delay(800)
                Hx.bad(view)
            }
            faceUp = emptyList()
            busy = false
        }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Jodi milao 🃏  chaal: $moves", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        for (r in 0 until 4) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0 until 3) {
                    val i = r * 3 + c
                    val up = i in faceUp || i in matched
                    val bg = when {
                        i in matched -> MaterialTheme.colorScheme.primaryContainer
                        up -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .clickable(enabled = !busy && !up) {
                                Hx.tick(view)
                                faceUp = faceUp + i
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (up) cards[i] else "❔", fontSize = 28.sp)
                    }
                }
            }
        }
    }
}

// ============================================================ 3) SAB LIGHT JALAO (lights out 3x3)
private fun lightsPress(g: List<Boolean>, i: Int): List<Boolean> {
    val r = i / 3
    val c = i % 3
    val m = g.toMutableList()
    val d = listOf(0 to 0, 1 to 0, -1 to 0, 0 to 1, 0 to -1)
    for (p in d) {
        val nr = r + p.first
        val nc = c + p.second
        if (nr in 0..2 && nc in 0..2) m[nr * 3 + nc] = !m[nr * 3 + nc]
    }
    return m
}

@Composable
fun LightsGame(onSolved: () -> Unit) {
    val view = LocalView.current
    // Sab ON se shuru karke kuch random presses => hamesha solvable
    var grid by remember {
        mutableStateOf(
            run {
                var g = List(9) { true }
                repeat(4 + Random.nextInt(3)) { g = lightsPress(g, Random.nextInt(9)) }
                if (g.all { it }) g = lightsPress(g, 4)
                g
            }
        )
    }
    var moves by remember { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Sab dil jalao 💡  chaal: $moves", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            "Ek dabane se wo aur uske paas wale badal jate hain",
            fontSize = 12.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        for (r in 0 until 3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0 until 3) {
                    val i = r * 3 + c
                    val on = grid[i]
                    Box(
                        Modifier
                            .weight(1f)
                            .height(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                Hx.tick(view)
                                val ng = lightsPress(grid, i)
                                grid = ng
                                moves++
                                if (ng.all { it }) onSolved()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (on) "💗" else "🤍", fontSize = 28.sp)
                    }
                }
            }
        }
    }
}

// ============================================================ 4) JALDI DABAO (reaction)
@Composable
fun ReactGame(onSolved: () -> Unit) {
    val view = LocalView.current
    val need = 3
    var hits by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var go by remember { mutableStateOf(false) }
    var early by remember { mutableStateOf(false) }

    LaunchedEffect(round) {
        go = false
        delay(1200L + Random.nextLong(1800L))
        go = true
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Jaldi dabao ⚡  $hits / $need", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            if (go) "ABHI DABAO! 💚" else "Ruko... hara hone ka wait ⏳",
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            Modifier
                .size(170.dp)
                .clip(CircleShape)
                .background(if (go) Color(0xFF43C06B) else Color(0xFFE5737F))
                .clickable {
                    if (go) {
                        Hx.ok(view)
                        val h = hits + 1
                        hits = h
                        early = false
                        if (h >= need) onSolved() else round++
                    } else {
                        Hx.bad(view)
                        early = true
                        round++
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(if (go) "TAP!" else "…", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        if (early) Text("Bahut jaldi 🙈 hara hone par dabao", color = MaterialTheme.colorScheme.error)
    }
}
