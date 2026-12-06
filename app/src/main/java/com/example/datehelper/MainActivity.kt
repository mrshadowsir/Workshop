package com.example.datehelper

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { HomeScreen() } }
    }
}

private val Purple = Color(0xFF6A1B9A)
private val Pink = Color(0xFFE91E63)
private val Orange = Color(0xFFFF6F00)
private val Teal = Color(0xFF00BFA5)
private val Blue = Color(0xFF2979FF)

@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }

    var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(ctx)) }
    var days by remember { mutableStateOf(prefs.days) }
    var seconds by remember { mutableStateOf(prefs.seconds) }
    var uses by remember { mutableStateOf(prefs.uses) }
    val running by ServiceState.running

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                hasOverlay = Settings.canDrawOverlays(ctx)
                uses = prefs.uses
            }
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun toggleBubble() {
        if (!hasOverlay) {
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
            )
            return
        }
        val i = Intent(ctx, FloatingService::class.java)
        if (running) ctx.stopService(i) else {
            if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            ctx.startForegroundService(i)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Purple, Pink, Orange)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📅", fontSize = 56.sp)
                Text("Date Helper", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Text("Floating bubble + 10 second timer", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            }

            // Status card
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (running) Teal else Color.Gray)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (running) "Bubble chalu hai" else "Bubble band hai",
                            fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                        Text(
                            if (hasOverlay) "Permission mil gayi ✅" else "Overlay permission chahiye ⚠️",
                            fontSize = 13.sp, color = Color.DarkGray
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$uses", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                        Text("use", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            // Auto mode (Accessibility) card
            val accOn by Automation.connected
            GlassCard {
                Text(
                    if (accOn) "🤖 Auto mode ON ✅" else "🤖 Auto mode OFF ⚠️",
                    fontWeight = FontWeight.Bold, fontSize = 18.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (accOn) "Assistant date khud badal dega aur Settings screen parde ke peeche rahegi."
                    else "Date khud badalne ke liye: Accessibility → Installed apps → Date Helper → ON. Agar ON nahi ho raha to 'App info' → ⋮ → Allow restricted settings.",
                    fontSize = 13.sp, color = Color.DarkGray
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("⚙ Accessibility", selected = !accOn) {
                        ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                    Pill("ℹ App info", selected = false) {
                        ctx.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                        )
                    }
                }
            }

            // Big start button
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (running) listOf(Color(0xFFD50000), Pink) else listOf(Teal, Blue)
                        )
                    )
                    .clickable { toggleBubble() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when {
                        !hasOverlay -> "🔓 Permission do"
                        running -> "⏹ Bubble band karo"
                        else -> "▶ Bubble chalu karo"
                    },
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold
                )
            }

            // Settings card
            GlassCard {
                Text("⚙️ Settings", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(12.dp))

                Text("Date kitne din aage?", fontSize = 14.sp, color = Color.DarkGray)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3, 7, 30).forEach { d ->
                        Pill("+$d", selected = days == d) {
                            days = d; prefs.days = d
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Timer: $seconds second", fontSize = 14.sp, color = Color.DarkGray)
                Slider(
                    value = seconds.toFloat(),
                    onValueChange = { seconds = it.toInt(); prefs.seconds = seconds },
                    valueRange = 5f..60f,
                    colors = SliderDefaults.colors(thumbColor = Pink, activeTrackColor = Pink)
                )

            }

            // Quick actions
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("🕒", "Date & Time\nkholo", Blue, Modifier.weight(1f)) {
                    ctx.startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
                }
                ActionTile("🔄", "Counter\nreset", Teal, Modifier.weight(1f)) {
                    prefs.uses = 0; uses = 0
                }
            }

            // How it works
            GlassCard {
                Text("📖 Kaise kaam karta hai", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "1️⃣  Auto mode ON karo (ek baar) aur bubble chalu karo",
                    "2️⃣  Kisi bhi app me bubble tap karo, chhota menu khulega",
                    "3️⃣  ▶ Date +$days dabao: assistant khud Auto-set OFF karke date set karega (parda dikhega, koi settings nahi)",
                    "4️⃣  Bubble me $seconds sec countdown, phir bubble green 🔄 ho jata hai",
                    "5️⃣  🔄 Auto-set time ON dabao: date wapas asli ho jayegi",
                    "6️⃣  ❌ Assistant band: bubble yahin se close karo"
                )).forEach { Text(it, fontSize = 14.sp, modifier = Modifier.padding(vertical = 3.dp)) }
            }

            Text(
                "⚠️ Kuch apps (banking, UPI, Play Store) date badalne par issue de sakte hain.",
                color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.93f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Brush.horizontalGradient(listOf(Pink, Orange)) else Brush.horizontalGradient(listOf(Color(0xFFEEEEEE), Color(0xFFEEEEEE))))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) Color.White else Color.DarkGray, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActionTile(emoji: String, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(color)
            .clickable { onClick() }
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 30.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 14.sp)
    }
}
