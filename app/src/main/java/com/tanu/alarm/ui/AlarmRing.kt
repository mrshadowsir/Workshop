package com.tanu.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun AlarmRingScreen(
    label: String,
    sweetMessage: String,
    picks: List<String>,
    swapPool: List<String>,
    onSolvedAll: () -> Unit,
    onFinished: () -> Unit
) {
    val view = LocalView.current
    val ids = remember { mutableStateListOf<String>().also { it.addAll(picks) } }
    var step by remember { mutableIntStateOf(0) }
    var swaps by remember { mutableIntStateOf(0) }
    // Jawab nahi pata? Sorry button: quest 1 ke liye 10, quest 2 ke liye 20, quest 3 ke liye 30 baar...
    var sorry by remember(step) { mutableIntStateOf(0) }
    val sorryNeed = 10 * (step + 1)
    var done by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    // Time label ke liye 5 sec kaafi hai (battery friendly)
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(5000) } }
    LaunchedEffect(done) { if (done) Hx.party(view) }
    BackHandler(enabled = !done) { }

    val bg = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
    )

    if (done) {
        Box(Modifier.fillMaxSize().background(bg)) {
            Backdrop()
            FallingHearts(18)
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                TanuLogo(96.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Good Morning Tanvi 💗", fontSize = 34.sp, fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(sweetMessage, fontSize = 17.sp, textAlign = TextAlign.Center, lineHeight = 24.sp)
                Spacer(Modifier.height(32.dp))
                BouncyButton(onClick = onFinished, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Din shuru karo 💗", fontSize = 17.sp)
                }
            }
        }
        return
    }

    val t = rememberInfiniteTransition(label = "ring")
    val bell = t.animateFloat(
        -14f, 14f, infiniteRepeatable(tween(260, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bell"
    )
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val (tm, ap) = timeParts(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    val cur = ids[step.coerceAtMost(ids.size - 1)]

    Box(Modifier.fillMaxSize().background(bg)) {
        Backdrop()
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("⏰", fontSize = 56.sp, modifier = Modifier.graphicsLayer { rotationZ = bell.value })
            Text("$tm $ap", fontSize = 52.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.primary)
            Text(
                "Good Morning Tanvi 💗", fontSize = 28.sp, fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            if (label.isNotBlank()) Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Alarm band karne ke liye ${ids.size} quests solve karo",
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0 until ids.size) Text(if (i < step) "💗" else "🤍", fontSize = 26.sp)
            }

            AnimatedContent(
                targetState = step to cur,
                transitionSpec = {
                    (slideInHorizontally(tween(350)) { it } + fadeIn(tween(350))) togetherWith
                        (slideOutHorizontally(tween(350)) { -it } + fadeOut(tween(200)))
                },
                label = "quest"
            ) { (s, id) ->
                val def = Quests.get(id)
                Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                    Column(
                        Modifier.padding(18.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Quest ${s + 1} / ${ids.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${def.emoji} ${def.title}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            def.desc, fontSize = 13.sp, textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        QuestHost(id) {
                            Hx.ok(view)
                            if (s + 1 >= ids.size) {
                                done = true
                                onSolvedAll()
                            } else {
                                step = s + 1
                            }
                        }
                    }
                }
            }

            Text(
                "Jawab nahi pata? Sorry button $sorryNeed baar dabao 🥺",
                fontSize = 13.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BouncyButton(
                onClick = {
                    sorry++
                    if (sorry >= sorryNeed) {
                        Hx.ok(view)
                        if (step + 1 >= ids.size) {
                            done = true
                            onSolvedAll()
                        } else {
                            step += 1
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Sorry 🥺  ($sorry / $sorryNeed)", fontSize = 16.sp) }

            if (swaps < 2) {
                TextButton(onClick = {
                    val pool = swapPool.filter { it != ids[step] }
                    if (pool.isNotEmpty()) {
                        ids[step] = pool.random()
                        swaps++
                        Hx.tick(view)
                    }
                }) { Text("🔄 Dusra quest (${2 - swaps} baaki)") }
            }
        }
    }
}
