package com.tanu.alarm.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Haptics: system haptic engine use karta hai (alarm vibration ko cancel nahi karta, bina permission). */
object Hx {
    @Volatile
    var enabled = true

    private fun go(v: View, c: Int) {
        if (enabled) v.performHapticFeedback(c, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }

    fun tick(v: View) = go(v, HapticFeedbackConstants.KEYBOARD_TAP)

    fun ok(v: View) = go(
        v, if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
    )

    fun bad(v: View) = go(
        v, if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
    )

    fun big(v: View) = go(v, HapticFeedbackConstants.LONG_PRESS)

    /** Jeet ka celebration: teen quick buzz */
    fun party(v: View) {
        ok(v)
        v.postDelayed({ big(v) }, 150)
        v.postDelayed({ ok(v) }, 320)
    }
}

/** Chamakta 4-point sitara (8 points polygon) */
private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path()
    for (i in 0 until 8) {
        val ang = (PI / 4.0 * i - PI / 2.0).toFloat()
        val rad = if (i % 2 == 0) r else r * 0.28f
        val x = c.x + cos(ang) * rad
        val y = c.y + sin(ang) * rad
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
}

/** Dheere behte rang-birange blobs + jhilmil karte sitare. Sirf draw phase me redraw hota hai (recomposition nahi). */
@Composable
fun Backdrop(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "backdrop")
    val a = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse), label = "a"
    )
    val b = t.animateFloat(
        1f, 0f, infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Reverse), label = "b"
    )
    val tw = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart), label = "tw"
    )
    val c1 = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    val c2 = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)
    val star = MaterialTheme.colorScheme.primary
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val r = w * 0.75f
        val p1 = Offset(w * (0.15f + 0.6f * a.value), h * (0.10f + 0.25f * b.value))
        val p2 = Offset(w * (0.85f - 0.6f * b.value), h * (0.75f + 0.2f * a.value))
        drawCircle(
            brush = Brush.radialGradient(listOf(c1, Color.Transparent), center = p1, radius = r),
            radius = r, center = p1
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(c2, Color.Transparent), center = p2, radius = r),
            radius = r, center = p2
        )
        val phase = tw.value * 2f * PI.toFloat()
        for (i in 0 until 14) {
            val x = (((i * 53 + 7) % 100) / 100f) * w
            val y = (((i * 37 + 19) % 100) / 100f) * h
            val glow = (sin(phase + i * 1.7f) + 1f) / 2f
            sparkle(Offset(x, y), (3f + (i % 3) * 2.5f) * density, star.copy(alpha = 0.10f + 0.50f * glow))
        }
    }
}

/**
 * ST ka logo: gradient tile par bada "T", glow halo, chamakti shine, sitare, ghoomte dots, dil.
 * Tap karo to pop + haptic party.
 */
@Composable
fun TanuLogo(size: Dp, modifier: Modifier = Modifier, animated: Boolean = true) {
    val view = LocalView.current
    val heart = remember { PathParser().parsePathString(HEART).toPath() }
    val t = rememberInfiniteTransition(label = "logo")
    val glow = t.animateFloat(
        0.25f, 0.85f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
    )
    val shine = t.animateFloat(
        -0.25f, 1.25f, infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart), label = "shine"
    )
    val spin = t.animateFloat(
        0f, 360f, infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart), label = "spin"
    )
    val tw = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse), label = "tw"
    )
    val breathe = t.animateFloat(
        1f, 1.05f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe"
    )
    var pop by remember { mutableStateOf(false) }
    val popScale by animateFloatAsState(
        if (pop) 1.18f else 1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessLow), label = "pop"
    )
    LaunchedEffect(pop) { if (pop) { delay(170); pop = false } }

    Box(
        modifier
            .size(size)
            .graphicsLayer {
                val s = (if (animated) breathe.value else 1f) * popScale
                scaleX = s
                scaleY = s
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                Hx.party(view); pop = true
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = this.size.width
            val k = s / 108f
            val corner = s * 0.28f
            fun c(x: Float, y: Float) = Offset(x * k, y * k)
            val mid = Offset(s / 2f, s / 2f)

            // glow halo
            if (animated) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFF6FB5).copy(alpha = 0.55f * glow.value), Color.Transparent),
                        center = mid, radius = s * 0.80f
                    ),
                    radius = s * 0.80f, center = mid
                )
            }
            // tile
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFFF8FBF), Color(0xFFE07CE0), Color(0xFF8E6BFF)),
                    start = Offset.Zero, end = Offset(s, s)
                ),
                cornerRadius = CornerRadius(corner)
            )
            // glossy top
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent), 0f, s * 0.5f),
                size = Size(s, s * 0.5f), cornerRadius = CornerRadius(corner)
            )
            // T shadow
            drawLine(Color(0x33000000), c(33f, 36f), c(75f, 36f), strokeWidth = 13f * k, cap = StrokeCap.Round)
            drawLine(Color(0x33000000), c(54f, 36f), c(54f, 78f), strokeWidth = 15f * k, cap = StrokeCap.Round)
            // T
            drawLine(Color.White, c(33f, 33f), c(75f, 33f), strokeWidth = 13f * k, cap = StrokeCap.Round)
            drawLine(Color.White, c(54f, 33f), c(54f, 75f), strokeWidth = 15f * k, cap = StrokeCap.Round)
            // dil
            withTransform({
                translate(66f * k, 62f * k)
                val hs = (0.80f + 0.12f * tw.value) * k
                scale(hs, hs, Offset.Zero)
            }) { drawPath(heart, Color(0xFFFFE3EE)) }
            // sitare
            sparkle(c(88f, 20f), (6f + 3f * tw.value) * k, Color.White)
            sparkle(c(19f, 86f), (4f + 2.5f * (1f - tw.value)) * k, Color.White.copy(alpha = 0.85f))
            // shine sweep (tile ke andar hi)
            if (animated) {
                val clip = Path().apply { addRoundRect(RoundRect(0f, 0f, s, s, CornerRadius(corner))) }
                clipPath(clip) {
                    val p = s * shine.value
                    drawRect(
                        Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent),
                            start = Offset(p - 0.18f * s, p - 0.18f * s),
                            end = Offset(p + 0.18f * s, p + 0.18f * s)
                        )
                    )
                }
                // ghoomte dots
                for (i in 0 until 3) {
                    val ang = (spin.value * PI / 180.0 + i * 2.0 * PI / 3.0).toFloat()
                    val pt = Offset(mid.x + cos(ang) * s * 0.66f, mid.y + sin(ang) * s * 0.66f)
                    drawCircle(Color(0xFFFF8FBF).copy(alpha = 0.9f), s * 0.028f, pt)
                }
            }
        }
    }
}

private const val HEART =
    "M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z"

/** "ST" jaise bade gradient + glow wale title */
@Composable
fun GradientTitle(text: String, size: TextUnit, modifier: Modifier = Modifier) {
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.secondary
    Text(
        text, modifier = modifier,
        style = TextStyle(
            brush = Brush.linearGradient(listOf(c1, c2, c1)),
            fontSize = size, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp,
            shadow = Shadow(color = c1.copy(alpha = 0.40f), offset = Offset(0f, 4f), blurRadius = 16f)
        )
    )
}

/** Dhadakta "+" button: halka pulse + failti ring */
@Composable
fun PulseFab(onClick: () -> Unit) {
    val t = rememberInfiniteTransition(label = "fab")
    val p = t.animateFloat(
        1f, 1.09f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p"
    )
    val ring = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Restart), label = "ring"
    )
    val col = MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(56.dp)) {
            val r = this.size.minDimension / 2f * (1f + 0.8f * ring.value)
            drawCircle(col.copy(alpha = 0.35f * (1f - ring.value)), r)
        }
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.graphicsLayer { scaleX = p.value; scaleY = p.value },
            containerColor = col,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Add, contentDescription = "Add alarm") }
    }
}

/** Dabane par chhota sa bounce + haptic tick */
@Composable
fun BouncyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val view = LocalView.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "bounce"
    )
    Button(
        onClick = { Hx.tick(view); onClick() },
        enabled = enabled,
        interactionSource = src,
        modifier = modifier.graphicsLayer { scaleX = sc; scaleY = sc },
        content = content
    )
}
