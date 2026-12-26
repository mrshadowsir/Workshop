package com.tanu.alarm.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/*
 * T46: Sci-fi / futuristic layer. Sab animations sirf DRAW phase me (recomposition nahi) aur sirf jab screen
 * foreground me ho => battery safe. Settings me ek switch se band ho sakta hai (SciFx.on).
 */
object SciFx {
    /** Settings > "Sci-fi effects". MainActivity start par SettingsStore se set hota hai. */
    var on by mutableStateOf(true)
}

// ============================================================ 1) NEON GRID BACKDROP
/** Neeche perspective neon grid (aage ki taraf behta hua), scan beam upar se neeche, udte data-dots. */
@Composable
fun SciFiBackdrop(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "scifi")
    val flow = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "flow"
    )
    val scan = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart), label = "scan"
    )
    val pulse = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse"
    )
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.secondary
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val px = density
        val horizon = h * 0.64f
        val gridA = 0.14f + 0.07f * pulse.value
        val vx = w / 2f

        // seedhi lines: horizon ke ek point se neeche failti hui
        for (i in -14..14) {
            drawLine(
                c1.copy(alpha = gridA),
                Offset(vx + i * (w / 70f), horizon),
                Offset(vx + i * (w / 7f), h),
                strokeWidth = 1f * px
            )
        }
        // aadi lines: perspective spacing, viewer ki taraf behti hui
        for (k in 0 until 9) {
            val f = (k + flow.value) / 9f
            val y = horizon + (h - horizon) * f * f
            drawLine(c2.copy(alpha = gridA * (0.4f + f)), Offset(0f, y), Offset(w, y), strokeWidth = 1f * px)
        }
        // horizon glow
        val gh = 46f * px
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, c1.copy(alpha = 0.12f + 0.06f * pulse.value), Color.Transparent),
                startY = horizon - gh, endY = horizon + gh
            ),
            topLeft = Offset(0f, horizon - gh), size = Size(w, gh * 2f)
        )
        // scan beam
        val sy = h * scan.value
        val sb = 70f * px
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, c1.copy(alpha = 0.13f), Color.Transparent),
                startY = sy - sb, endY = sy + sb
            ),
            topLeft = Offset(0f, sy - sb), size = Size(w, sb * 2f)
        )
        // udte data dots (neeche se upar)
        for (i in 0 until 18) {
            val x = ((i * 47 + 13) % 100) / 100f * w
            val spd = 0.4f + (i % 5) * 0.15f
            val y = h - ((flow.value * spd + i * 0.173f) % 1f) * h
            val a = 0.15f + 0.30f * ((i % 4) / 4f)
            drawCircle(c2.copy(alpha = a), (1.4f + (i % 3)) * px, Offset(x, y))
        }
    }
}

// ============================================================ 2) HOLO / HUD RING
/** Ghoomti dashed ring + arcs + radar sweep. diameter size ka. */
@Composable
fun HoloRing(diameter: Dp, modifier: Modifier = Modifier, color: Color = Color.White) {
    val t = rememberInfiniteTransition(label = "holo")
    val a = t.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "a")
    val b = t.animateFloat(360f, 0f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "b")
    val s = t.animateFloat(0f, 360f, infiniteRepeatable(tween(2800, easing = LinearEasing)), label = "s")
    Canvas(modifier.size(diameter)) {
        val d = size.minDimension
        val px = density
        val sw = 1.6f * px
        val c = Offset(d / 2f, d / 2f)

        rotate(a.value, c) {
            drawCircle(
                color.copy(alpha = 0.55f), d / 2f - sw, c,
                style = Stroke(sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * px, 8f * px)))
            )
        }
        rotate(b.value, c) {
            for (k in 0 until 3) {
                drawArc(
                    color.copy(alpha = 0.85f), startAngle = k * 120f, sweepAngle = 62f, useCenter = false,
                    topLeft = Offset(d * 0.13f, d * 0.13f), size = Size(d * 0.74f, d * 0.74f),
                    style = Stroke(sw * 1.5f, cap = StrokeCap.Round)
                )
            }
        }
        // radar sweep (wedge)
        rotate(s.value, c) {
            drawArc(
                color.copy(alpha = 0.28f), startAngle = -50f, sweepAngle = 50f, useCenter = true,
                topLeft = Offset(d * 0.22f, d * 0.22f), size = Size(d * 0.56f, d * 0.56f)
            )
        }
        // cross-hair ticks
        val tick = d * 0.08f
        drawLine(color.copy(alpha = 0.6f), Offset(c.x, 0f), Offset(c.x, tick), strokeWidth = sw)
        drawLine(color.copy(alpha = 0.6f), Offset(c.x, d), Offset(c.x, d - tick), strokeWidth = sw)
        drawLine(color.copy(alpha = 0.6f), Offset(0f, c.y), Offset(tick, c.y), strokeWidth = sw)
        drawLine(color.copy(alpha = 0.6f), Offset(d, c.y), Offset(d - tick, c.y), strokeWidth = sw)
    }
}

// ============================================================ 3) NEON BORDER
/** Chalta hua neon gradient border (Card par lagao). enabled=false ya SciFx off => kuch nahi. */
@Composable
fun Modifier.neonBorder(radius: Dp = 30.dp, enabled: Boolean = true): Modifier {
    if (!enabled || !SciFx.on) return this
    val t = rememberInfiniteTransition(label = "neon")
    val shift = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Reverse), label = "shift"
    )
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.secondary
    return this.drawWithContent {
        drawContent()
        val sw = 1.8f * density
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(c1, c2, c1.copy(alpha = 0.25f), c2),
                start = Offset(size.width * shift.value, 0f),
                end = Offset(size.width * (shift.value + 1f), size.height),
                tileMode = TileMode.Mirror
            ),
            topLeft = Offset(sw / 2f, sw / 2f),
            size = Size(size.width - sw, size.height - sw),
            cornerRadius = CornerRadius(radius.toPx()),
            style = Stroke(sw)
        )
    }
}

/** Bottom bar ke upar chalti neon line */
@Composable
fun Modifier.neonTopLine(): Modifier {
    if (!SciFx.on) return this
    val t = rememberInfiniteTransition(label = "topline")
    val x = t.animateFloat(
        -0.3f, 1.3f, infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart), label = "x"
    )
    val c1 = MaterialTheme.colorScheme.primary
    return this.drawBehind {
        val h = 2f * density
        drawRect(c1.copy(alpha = 0.25f), Offset(0f, 0f), Size(size.width, h))
        val cx = size.width * x.value
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, c1, Color.Transparent),
                startX = cx - size.width * 0.25f, endX = cx + size.width * 0.25f
            ),
            topLeft = Offset(0f, 0f), size = Size(size.width, h)
        )
    }
}

// ============================================================ 4) HUD helpers (Header ke liye)
/** Halka grid + corner brackets, kisi bhi DrawScope me */
fun DrawScope.hudOverlay(color: Color, scanFrac: Float) {
    val px = density
    val step = 26f * px
    var x = step
    while (x < size.width) {
        drawLine(color.copy(alpha = 0.10f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f * px)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(color.copy(alpha = 0.10f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f * px)
        y += step
    }
    // scan line
    val sx = size.width * scanFrac
    drawLine(color.copy(alpha = 0.35f), Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 1.5f * px)
    // corner brackets
    val l = 16f * px
    val i = 12f * px
    val sw = 2f * px
    val ca = color.copy(alpha = 0.85f)
    drawLine(ca, Offset(i, i), Offset(i + l, i), sw); drawLine(ca, Offset(i, i), Offset(i, i + l), sw)
    drawLine(ca, Offset(size.width - i, i), Offset(size.width - i - l, i), sw)
    drawLine(ca, Offset(size.width - i, i), Offset(size.width - i, i + l), sw)
    drawLine(ca, Offset(i, size.height - i), Offset(i + l, size.height - i), sw)
    drawLine(ca, Offset(i, size.height - i), Offset(i, size.height - i - l), sw)
    drawLine(ca, Offset(size.width - i, size.height - i), Offset(size.width - i - l, size.height - i), sw)
    drawLine(ca, Offset(size.width - i, size.height - i), Offset(size.width - i, size.height - i - l), sw)
}

// ============================================================ 5) BOOT SCREEN
/** App khulte hi ~1.6 sec ka "system online" intro. Khatam hone par onDone(). */
@Composable
fun BootOverlay(onDone: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    var leaving by remember { mutableStateOf(false) }
    val fade by animateFloatAsState(if (leaving) 0f else 1f, tween(380), label = "bootA")
    val lines = listOf("INITIALIZING  ST  CORE", "LINKING  HEARTBEAT", "SYSTEM  ONLINE  💗")

    LaunchedEffect(Unit) {
        delay(380); step = 1
        delay(380); step = 2
        delay(420); step = 3
        delay(380); leaving = true
        delay(400); onDone()
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fade }
            .background(Color(0xF2070B1A)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(18.dp)
        ) {
            HoloRing(170.dp, color = Color(0xFF4DF0FF))
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0 until step.coerceAtMost(lines.size)) {
                    Text(
                        "> " + lines[i], color = Color(0xFF4DF0FF), fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp, fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
