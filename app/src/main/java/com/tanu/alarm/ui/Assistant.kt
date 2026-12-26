package com.tanu.alarm.ui

import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.tanu.alarm.tone.TonePlayer
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun hintFor(id: String): String = when (id) {
    "add", "sub" -> "Pehle tens ka hisaab karo, phir units ka."
    "mul" -> "Bade number ko do hisson me todo, phir jodo."
    "pattern" -> "Paas wale numbers ke beech ka farak dekho."
    "reverse" -> "Aakhri akshar se shuru karke ek ek likho."
    "unscramble" -> "Pehle socho word kis akshar se shuru ho sakta hai."
    "match" -> "Jo card khule, uski jagah yaad rakho."
    "memory" -> "Order ko man me bolte jao."
    "catch" -> "Nazar target par rakho, jaldbazi mat karo."
    "react" -> "Signal aane se pehle mat dabao."
    "riddle", "truefalse", "odd", "stroop", "daily" -> "Sawaal ek baar aur dhyan se padho, phir galat options hatao."
    else -> "Upar likha tareeka dhyan se padho. Aaram se karo, ho jayega."
}

private enum class Act { WALK, SIT, ANGRY }

/**
 * T57: ghoomne wala teddy assistant. Sirf bolta hai (likhta nahi).
 * questId != null => alarm screen: quest samjhata, tap par hint, der ho to gussa.
 */
@Composable
fun RoamingTeddy(modifier: Modifier, questId: String? = null, step: Int = 0, questDesc: String = "") {
    val ctx = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("en", "IN")
                engine?.setPitch(1.5f)
                engine?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (questId != null) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
                )
                ready = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }
    fun say(text: String) {
        if (!ready) return
        TonePlayer.hush(text.length * 90L)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "teddy")
    }

    var act by remember { mutableStateOf(Act.WALK) }
    var taps by remember { mutableIntStateOf(0) }
    var angryNow by remember { mutableStateOf(false) }

    LaunchedEffect(questId, step, ready) {
        if (questId == null || !ready) return@LaunchedEffect
        say("Tanu, $questDesc")
        delay(45_000)
        angryNow = true
        say("Tanu! Itni der? Jaldi solve karo, warna main gussa ho jaunga!")
        delay(4000)
        angryNow = false
    }

    BoxWithConstraints(modifier) {
        val size = with(LocalDensity.current) { 76.dp.toPx() }
        val maxX = (constraints.maxWidth - size).coerceAtLeast(0f)
        val maxY = (constraints.maxHeight - size * 1.3f).coerceAtLeast(0f)
        val x = remember { Animatable(0f) }
        val y = remember { Animatable(maxY) }
        val tilt = remember { Animatable(0f) }

        LaunchedEffect(maxX, maxY) {
            while (true) {
                act = Act.WALK
                coroutineScope {
                    val time = Random.nextInt(2200, 3800)
                    launch { x.animateTo(Random.nextFloat() * maxX, tween(time, easing = FastOutSlowInEasing)) }
                    launch { y.animateTo(Random.nextFloat() * maxY, tween(time, easing = FastOutSlowInEasing)) }
                    // chalte waqt dagmag
                    launch {
                        repeat(time / 440) {
                            tilt.animateTo(10f, tween(220))
                            tilt.animateTo(-10f, tween(220))
                        }
                        tilt.animateTo(0f, tween(150))
                    }
                }
                act = if (Random.nextInt(5) == 0) Act.ANGRY else Act.SIT
                delay(Random.nextLong(2000, 4500))
            }
        }

        val angry = angryNow || taps >= 3 || act == Act.ANGRY
        val sitting = !angry && act == Act.SIT
        LaunchedEffect(taps) {
            if (taps > 0) {
                delay(3000)
                taps = 0
            }
        }
        RoboTeddy(
            emo = if (angry) Emo.ANGRY else if (sitting) Emo.LOVE else Emo.HAPPY,
            width = 76.dp,
            modifier = Modifier
                .offset { IntOffset(x.value.toInt(), y.value.toInt()) }
                .graphicsLayer {
                    rotationZ = tilt.value
                    scaleY = if (sitting) 0.78f else 1f
                    scaleX = if (angry) 1.15f else 1f
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                }
                .clickable(remember { MutableInteractionSource() }, indication = null) {
                    taps++
                    if (questId != null) say(hintFor(questId))
                    else if (taps >= 3) say("Uff! Mujhe tang mat karo!")
                    else say("Hello Tanu! Main tumhara teddy hoon.")
                }
        )
    }
}
