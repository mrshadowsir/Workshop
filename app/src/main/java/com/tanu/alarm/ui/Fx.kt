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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.tanu.alarm.R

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

/** Dheere behte rang-birange blobs. Sirf draw phase me redraw hota hai (recomposition nahi). */
@Composable
fun Backdrop(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "backdrop")
    val a = t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse), label = "a"
    )
    val b = t.animateFloat(
        1f, 0f, infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Reverse), label = "b"
    )
    val c1 = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    val c2 = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)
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
    }
}

/** App ka naya logo (launcher icon wala hi), halka sa hilta hua. */
@Composable
fun TanuLogo(size: Dp, modifier: Modifier = Modifier, animated: Boolean = true) {
    val t = rememberInfiniteTransition(label = "logo")
    val sway = t.animateFloat(
        -7f, 7f, infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway"
    )
    val breathe = t.animateFloat(
        1f, 1.06f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe"
    )
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                if (animated) {
                    scaleX = breathe.value
                    scaleY = breathe.value
                }
            }
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Brush.linearGradient(listOf(Color(0xFFFF8FBF), Color(0xFFA98BFF)))),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "Tanu logo",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { if (animated) rotationZ = sway.value }
        )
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
