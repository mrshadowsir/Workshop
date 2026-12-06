package com.tanu.alarm.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/** Robotic teddy ke emotions */
enum class Emo { HAPPY, SAD, ANGRY, LOVE, WOW, OFF }

private val FUR = Color(0xFFB9824F)
private val FUR_D = Color(0xFF8E5E34)
private val MUZZLE = Color(0xFFF1D3A8)
private val METAL = Color(0xFFB8C2CC)
private val METAL_D = Color(0xFF7D8894)
private val SCREEN = Color(0xFF14202B)
private val INK = Color(0xFF3B2412)
private val DIM = Color(0xFF55606B)
private val GOLD = Color(0xFFFFD36B)

private fun heartPath(cx: Float, cy: Float, s: Float): Path {
    val p = Path()
    p.moveTo(cx, cy + s * 0.9f)
    p.cubicTo(cx - s * 1.6f, cy - s * 0.1f, cx - s * 0.8f, cy - s * 1.2f, cx, cy - s * 0.35f)
    p.cubicTo(cx + s * 0.8f, cy - s * 1.2f, cx + s * 1.6f, cy - s * 0.1f, cx, cy + s * 0.9f)
    p.close()
    return p
}

/** Robotic teddy: antenna, LED screen-eyes, bolts, chest heart. Emotion se eyes/mouth/arms badalte hain. */
@Composable
fun RoboTeddy(emo: Emo, modifier: Modifier = Modifier, width: Dp = 160.dp) {
    val t = rememberInfiniteTransition(label = "teddy")
    val bob by t.animateFloat(
        -3f, 3f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    val wave by t.animateFloat(
        -14f, 14f, infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "wave"
    )
    val glow by t.animateFloat(0.35f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "glow")
    val tear by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Restart), label = "tear")

    val led = when (emo) {
        Emo.HAPPY -> Color(0xFF4DF0FF)
        Emo.LOVE -> Color(0xFFFF5C93)
        Emo.SAD -> Color(0xFF6AA8FF)
        Emo.ANGRY -> Color(0xFFFF4B4B)
        Emo.WOW -> Color(0xFFFFE04D)
        Emo.OFF -> DIM
    }

    Canvas(modifier.size(width, width * 1.25f)) {
        val k = size.width / 200f
        fun o(x: Float, y: Float) = Offset(x * k, y * k)
        fun z(w: Float, h: Float) = Size(w * k, h * k)
        val off = emo == Emo.OFF

        withTransform({ translate(0f, bob * k) }) {
            // antenna
            drawLine(METAL_D, o(100f, 42f), o(100f, 20f), strokeWidth = 4f * k, cap = StrokeCap.Round)
            if (!off) drawCircle(led.copy(alpha = 0.3f * glow), 14f * k, o(100f, 14f))
            drawCircle(led, 7f * k, o(100f, 14f))

            // ears
            for (x in listOf(48f, 152f)) {
                drawCircle(FUR_D, 24f * k, o(x, 56f))
                drawCircle(MUZZLE, 13f * k, o(x, 58f))
            }

            // legs
            drawOval(FUR_D, o(66f, 222f), z(34f, 26f))
            drawOval(FUR_D, o(100f, 222f), z(34f, 26f))

            // body + chest heart panel
            drawRoundRect(FUR, o(60f, 158f), z(80f, 72f), CornerRadius(32f * k))
            drawRoundRect(SCREEN, o(80f, 174f), z(40f, 32f), CornerRadius(8f * k))
            val hs = if (off) 8f else 6.5f + 2f * glow
            drawPath(heartPath(100f * k, 190f * k, hs * k), led)

            // arms (emotion ke hisaab se)
            val (lRot, rRot) = when (emo) {
                Emo.HAPPY -> 6f to (-125f + wave)
                Emo.LOVE -> (110f - wave) to (-110f + wave)
                Emo.WOW -> (150f + wave) to (-150f - wave)
                Emo.SAD -> 4f to -4f
                Emo.ANGRY -> -25f to 25f
                Emo.OFF -> 0f to 0f
            }
            withTransform({ rotate(lRot, o(61f, 172f)) }) {
                drawRoundRect(FUR_D, o(50f, 166f), z(22f, 52f), CornerRadius(11f * k))
                drawCircle(MUZZLE, 8f * k, o(61f, 212f))
            }
            withTransform({ rotate(rRot, o(139f, 172f)) }) {
                drawRoundRect(FUR_D, o(128f, 166f), z(22f, 52f), CornerRadius(11f * k))
                drawCircle(MUZZLE, 8f * k, o(139f, 212f))
            }

            // head
            drawCircle(FUR, 62f * k, o(100f, 100f))
            drawCircle(FUR_D, 62f * k, o(100f, 100f), style = Stroke(3f * k))
            for (x in listOf(44f, 156f)) {
                drawCircle(METAL, 6f * k, o(x, 116f))
                drawCircle(METAL_D, 2.2f * k, o(x, 116f))
            }
            if (emo == Emo.LOVE || emo == Emo.HAPPY) {
                for (x in listOf(62f, 138f)) drawCircle(Color(0x55FF5C93), 8f * k, o(x, 126f))
            }

            // muzzle + nose
            drawOval(MUZZLE, o(72f, 112f), z(56f, 40f))
            drawOval(INK, o(92f, 116f), z(16f, 10f))

            // visor (LED screen)
            drawRoundRect(SCREEN, o(54f, 66f), z(92f, 42f), CornerRadius(20f * k))
            drawRoundRect(METAL, o(54f, 66f), z(92f, 42f), CornerRadius(20f * k), style = Stroke(3f * k))

            val lineStroke = Stroke(5f * k, cap = StrokeCap.Round)
            for ((i, ex) in listOf(78f, 122f).withIndex()) {
                val left = i == 0
                when (emo) {
                    Emo.HAPPY -> drawArc(
                        color = led, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                        topLeft = o(ex - 10f, 79f), size = z(20f, 16f), style = lineStroke
                    )
                    Emo.LOVE -> drawPath(heartPath(ex * k, 87f * k, (6.5f + 2f * glow) * k), led)
                    Emo.SAD -> {
                        drawCircle(led, 6f * k, o(ex, 91f))
                        if (left) drawLine(led, o(ex - 10f, 82f), o(ex + 8f, 76f), strokeWidth = 4f * k, cap = StrokeCap.Round)
                        else drawLine(led, o(ex + 10f, 82f), o(ex - 8f, 76f), strokeWidth = 4f * k, cap = StrokeCap.Round)
                        if (left) drawCircle(Color(0xFF8FD3FF).copy(alpha = 1f - tear), 3f * k, o(ex - 3f, 98f + tear * 10f))
                    }
                    Emo.ANGRY -> {
                        drawCircle(led, 5f * k, o(ex, 92f))
                        if (left) drawLine(led, o(ex - 10f, 76f), o(ex + 8f, 85f), strokeWidth = 4f * k, cap = StrokeCap.Round)
                        else drawLine(led, o(ex + 10f, 76f), o(ex - 8f, 85f), strokeWidth = 4f * k, cap = StrokeCap.Round)
                    }
                    Emo.WOW -> {
                        drawCircle(led, 9f * k, o(ex, 87f))
                        drawCircle(SCREEN, 3.5f * k, o(ex, 87f))
                    }
                    Emo.OFF -> drawLine(DIM, o(ex - 9f, 88f), o(ex + 9f, 88f), strokeWidth = 4f * k, cap = StrokeCap.Round)
                }
            }

            // mouth
            val mouthStroke = Stroke(3.5f * k, cap = StrokeCap.Round)
            when (emo) {
                Emo.HAPPY, Emo.LOVE -> drawArc(
                    color = INK, startAngle = 0f, sweepAngle = 180f, useCenter = false,
                    topLeft = o(90f, 130f), size = z(20f, 14f), style = mouthStroke
                )
                Emo.SAD, Emo.ANGRY -> drawArc(
                    color = INK, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = o(91f, 138f), size = z(18f, 12f), style = mouthStroke
                )
                Emo.WOW -> drawOval(INK, o(95f, 132f), z(10f, 13f))
                Emo.OFF -> drawLine(INK, o(92f, 138f), o(108f, 138f), strokeWidth = 3f * k, cap = StrokeCap.Round)
            }
        }
    }
}

/** Gift box: dabane par dhakkan uchhalta hai. */
@Composable
fun GiftBox(opened: Boolean, onTap: () -> Unit, modifier: Modifier = Modifier, width: Dp = 130.dp) {
    val lift by animateFloatAsState(if (opened) 1f else 0f, tween(550, easing = FastOutSlowInEasing), label = "lid")
    val t = rememberInfiniteTransition(label = "gift")
    val shake by t.animateFloat(-5f, 5f, infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "shake")
    val src = remember { MutableInteractionSource() }

    Canvas(
        modifier.size(width, width * 1.08f)
            .graphicsLayer { rotationZ = if (opened) 0f else shake }
            .clickable(interactionSource = src, indication = null, enabled = !opened) { onTap() }
    ) {
        val k = size.width / 160f
        fun o(x: Float, y: Float) = Offset(x * k, (y + 16f) * k)
        fun z(w: Float, h: Float) = Size(w * k, h * k)

        if (lift > 0f) {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xCCFFF2A8), Color.Transparent), o(80f, 70f), 70f * k),
                radius = 70f * k, center = o(80f, 70f), alpha = lift
            )
        }
        // body + ribbon
        drawRoundRect(Color(0xFFFF6FA5), o(28f, 86f), z(104f, 70f), CornerRadius(8f * k))
        drawRect(GOLD, o(70f, 86f), z(20f, 70f))
        // lid + bow (khulte waqt upar uthke ludhakta hai)
        withTransform({
            translate(0f, -lift * 34f * k)
            rotate(-lift * 18f, o(132f, 86f))
        }) {
            drawRoundRect(Color(0xFFFF4F93), o(20f, 62f), z(120f, 26f), CornerRadius(8f * k))
            drawRect(GOLD, o(70f, 62f), z(20f, 26f))
            drawCircle(GOLD, 11f * k, o(66f, 52f), style = Stroke(5f * k))
            drawCircle(GOLD, 11f * k, o(94f, 52f), style = Stroke(5f * k))
            drawCircle(GOLD, 6f * k, o(80f, 58f))
        }
    }
}

/** Teddy ki awaaz: song band hone ke baad "Thank you Tanvi" / "Bewakoof ladki". Fail ho to timer se aage badhta hai. */
class TeddyVoice(ctx: Context) {
    private val h = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var hindi = false
    private var wantHi = ""
    private var wantEn = ""
    private var cb: (() -> Unit)? = null
    private var asked = false

    init {
        try {
            tts = TextToSpeech(ctx.applicationContext) { status ->
                val t = tts
                if (t == null || status != TextToSpeech.SUCCESS) {
                    if (asked) fire()
                    return@TextToSpeech
                }
                hindi = t.setLanguage(Locale("hi", "IN")) >= TextToSpeech.LANG_AVAILABLE
                if (!hindi) t.setLanguage(Locale.US)
                t.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { }

                    override fun onDone(utteranceId: String?) {
                        h.post { fire() }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        h.post { fire() }
                    }
                })
                ready = true
                if (asked) say()
            }
        } catch (e: Exception) { }
    }

    fun speak(hi: String, en: String, done: () -> Unit) {
        wantHi = hi
        wantEn = en
        cb = done
        asked = true
        h.postDelayed({ fire() }, 6000)
        if (ready) say()
    }

    private fun say() {
        val b = Bundle()
        b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
        try {
            tts?.speak(if (hindi) wantHi else wantEn, TextToSpeech.QUEUE_FLUSH, b, "teddy")
        } catch (e: Exception) {
            fire()
        }
    }

    private fun fire() {
        val c = cb
        cb = null
        h.removeCallbacksAndMessages(null)
        c?.invoke()
    }

    fun release() {
        cb = null
        h.removeCallbacksAndMessages(null)
        try { tts?.stop(); tts?.shutdown() } catch (e: Exception) { }
        tts = null
    }
}

private val BEFORE_OPEN = listOf(
    Emo.WOW to "Arre! Tum jaag gayi? 😲",
    Emo.HAPPY to "Good Morning Tanvi! 🥰",
    Emo.LOVE to "Tumhare liye ek gift hai 🎁",
    Emo.SAD to "Gift kholo na... 🥺",
    Emo.ANGRY to "Jaldi kholo, warna gussa ho jaunga 😤"
)

private val AFTER_OPEN = listOf(
    Emo.HAPPY to "Wooh! Gift khul gaya 🎉",
    Emo.LOVE to "Instagram kholo aur pehle Good Morning kaho 💗",
    Emo.SAD to "Please bolo na... main wait kar raha hoon 🥺",
    Emo.LOVE to "Tumhare Good Morning se meri battery full hoti hai 🔋"
)

/**
 * Sab quests ke baad ka screen: robotic teddy + gift box.
 * Gift kholo -> Instagram button. Song (alarm) tab tak chalta hai jab tak Instagram ya Skip na dabe.
 * Instagram: song off -> teddy "Thank you Tanvi" -> teddy off -> Instagram khulta hai.
 * Skip: song off -> teddy "Bewakoof ladki" -> teddy off -> screen band.
 */
@Composable
fun GiftFinale(
    sweetMessage: String,
    onSongOff: () -> Unit,
    onInstagram: () -> Unit,
    onSkip: () -> Unit
) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val voice = remember { TeddyVoice(ctx) }
    DisposableEffect(Unit) { onDispose { voice.release() } }

    var opened by remember { mutableStateOf(false) }
    var stage by remember { mutableIntStateOf(0) } // 0 wait, 1 instagram/thanks, 2 skip
    var emo by remember { mutableStateOf(Emo.WOW) }
    var line by remember { mutableStateOf(BEFORE_OPEN[0].second) }

    LaunchedEffect(opened, stage) {
        if (stage != 0) return@LaunchedEffect
        val seq = if (opened) AFTER_OPEN else BEFORE_OPEN
        var i = 0
        while (true) {
            val s = seq[i % seq.size]
            emo = s.first
            line = s.second
            i++
            delay(2400)
        }
    }

    fun end(skip: Boolean) {
        if (stage != 0) return
        stage = if (skip) 2 else 1
        onSongOff()
        Hx.big(view)
        emo = if (skip) Emo.ANGRY else Emo.LOVE
        line = if (skip) "Bewakoof ladki! 😤" else "Thank you Tanvi 💗"
        val hi = if (skip) "बेवकूफ लड़की" else "थैंक यू तनवी"
        val en = if (skip) "Bewakoof ladki" else "Thank you Tanvi"
        voice.speak(hi, en) {
            scope.launch {
                emo = Emo.OFF
                line = "Zzz... 💤"
                delay(900)
                if (skip) onSkip() else onInstagram()
            }
        }
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Good Morning Tanvi 💗", fontSize = 30.sp, fontFamily = FontFamily.Cursive,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center
        )
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Text(
                line, fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        RoboTeddy(emo, width = 150.dp)
        Box(contentAlignment = Alignment.Center) {
            GiftBox(opened = opened, onTap = {
                if (!opened) {
                    opened = true
                    Hx.party(view)
                }
            })
        }
        if (!opened) {
            Text("🎁 Gift ko dabao", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedVisibility(visible = opened, enter = scaleIn(tween(400)) + fadeIn(tween(400))) {
            BouncyButton(
                onClick = { end(false) },
                enabled = stage == 0,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("📩 Instagram kholo — pehle Good Morning kaho", fontSize = 15.sp, textAlign = TextAlign.Center)
            }
        }
        Text(
            sweetMessage, fontSize = 14.sp, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = { end(true) }, enabled = stage == 0) { Text("Skip ⏭️") }
    }
}
