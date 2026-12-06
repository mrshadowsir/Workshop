package com.tanu.alarm.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private class Pal(
    val p: Color, val pc: Color, val s: Color, val sc: Color,
    val bg: Color, val sv: Color, val pDark: Color
)

private val pals = listOf(
    Pal(Color(0xFFE85D9B), Color(0xFFFFD9E8), Color(0xFFB07CE8), Color(0xFFF0E1FF), Color(0xFFFFF3F8), Color(0xFFFFE6F0), Color(0xFFFF8FBC)),
    Pal(Color(0xFF8E6BDB), Color(0xFFE6DAFF), Color(0xFFE85D9B), Color(0xFFFFD9E8), Color(0xFFF7F2FF), Color(0xFFEEE5FF), Color(0xFFC3A8FF)),
    Pal(Color(0xFFFF7F6B), Color(0xFFFFDDD2), Color(0xFFF2A65A), Color(0xFFFFE9CC), Color(0xFFFFF5EF), Color(0xFFFFE8DE), Color(0xFFFFA999)),
    // Cyber (sci-fi): neon cyan + violet
    Pal(Color(0xFF0097B2), Color(0xFFC8F3FA), Color(0xFF7C4DFF), Color(0xFFE4DBFF), Color(0xFFEEF9FC), Color(0xFFD9F1F6), Color(0xFF4DF0FF))
)

val ThemeNames = listOf("Rose 🌸", "Lavender 💜", "Peach 🍑", "Cyber 🌌")

fun accentOf(theme: Int): Color = pals[theme.coerceIn(0, pals.size - 1)].p

private val ink = Color(0xFF3E2432)

@Composable
fun TanuTheme(theme: Int, dark: Boolean, content: @Composable () -> Unit) {
    val pal = pals[theme.coerceIn(0, pals.size - 1)]
    val cyber = theme == 3
    val scheme = if (dark && cyber) {
        darkColorScheme(
            primary = Color(0xFF4DF0FF), onPrimary = Color(0xFF00252B),
            primaryContainer = Color(0xFF0B3B49), onPrimaryContainer = Color(0xFFD6FAFF),
            secondary = Color(0xFFB794FF), secondaryContainer = Color(0xFF2A2060),
            background = Color(0xFF070B1A), onBackground = Color(0xFFE3F4FF),
            surface = Color(0xFF0E1530), onSurface = Color(0xFFE3F4FF),
            surfaceVariant = Color(0xFF1A2447), onSurfaceVariant = Color(0xFFA9C4DA)
        )
    } else if (dark) {
        darkColorScheme(
            primary = pal.pDark, onPrimary = Color(0xFF3A0A22),
            primaryContainer = Color(0xFF5C2442), onPrimaryContainer = Color(0xFFFFE3EF),
            secondary = Color(0xFFD0B3FF), secondaryContainer = Color(0xFF45305F),
            background = Color(0xFF1B1420), onBackground = Color(0xFFF5E6EE),
            surface = Color(0xFF261C2D), onSurface = Color(0xFFF5E6EE),
            surfaceVariant = Color(0xFF3A2C42), onSurfaceVariant = Color(0xFFD9C3D0)
        )
    } else {
        lightColorScheme(
            primary = pal.p, onPrimary = Color.White,
            primaryContainer = pal.pc, onPrimaryContainer = ink,
            secondary = pal.s, secondaryContainer = pal.sc,
            background = pal.bg, onBackground = ink,
            surface = Color.White, onSurface = ink,
            surfaceVariant = pal.sv, onSurfaceVariant = Color(0xFF7A5568)
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        shapes = Shapes(
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(22.dp),
            large = RoundedCornerShape(30.dp)
        ),
        content = content
    )
}
