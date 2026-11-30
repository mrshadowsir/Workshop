package com.tanu.alarm.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.Perms
import com.tanu.alarm.data.SettingsStore
import com.tanu.alarm.security.PasswordStore
import com.tanu.alarm.tone.TonePlayer
import java.time.LocalDate

// ---------------------------------------------------------------- LOCK
@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf(false) }
    val tryUnlock = {
        if (PasswordStore.verify(pw)) onUnlocked() else err = true
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
            )
        )
    ) {
        FallingHearts(9)
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("💗", fontSize = 72.sp)
            Text(
                "Tanu", fontSize = 52.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Sirf Tanvi ke liye 🌸", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = pw, onValueChange = { pw = it; err = false },
                label = { Text("Password") }, singleLine = true, isError = err,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tryUnlock() }),
                modifier = Modifier.fillMaxWidth()
            )
            if (err) Text("Galat password 🙈", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(16.dp))
            Button(onClick = { tryUnlock() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Unlock 💗", fontSize = 17.sp)
            }
            if (PasswordStore.isDefault()) {
                Text(
                    "Default password: CHANGE_ME\n(secrets/password.txt ya GitHub Secret APP_PASSWORD me badlo)",
                    fontSize = 12.sp, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------- TONE
@Composable
fun ToneScreen() {
    val ctx = LocalContext.current
    val st = remember { SettingsStore(ctx) }
    var uri by remember { mutableStateOf(st.toneUri) }
    var voice by remember { mutableStateOf(st.voice) }
    var playing by remember { mutableStateOf(false) }
    val holder = remember { arrayOfNulls<TonePlayer>(1) }
    DisposableEffect(Unit) { onDispose { holder[0]?.stop() } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) { }
            st.toneUri = u.toString(); uri = u.toString()
        }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎵 Current tone", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Text(
                    if (uri.isBlank()) "Default: Tanvi voice \"Good Morning Tanvi, uth jao, subah ho gayi\" + alarm tune"
                    else "Custom file chuni hui hai ✅",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Tip: apni recording res/raw/tanvi_wakeup.mp3 me daalo to wahi default ban jayegi.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Button(onClick = { picker.launch(arrayOf("audio/*")) }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("📂 Apni ringtone chuno (file)")
        }
        if (uri.isNotBlank()) OutlinedButton(
            onClick = { st.toneUri = ""; uri = "" }, modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("↩️ Default par wapas") }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Tanvi voice (default tune ke saath)", Modifier.weight(1f))
            Switch(checked = voice, onCheckedChange = { voice = it; st.voice = it })
        }
        Button(
            onClick = {
                if (playing) {
                    holder[0]?.stop(); playing = false
                } else {
                    holder[0] = TonePlayer(ctx).also { it.start(false) }; playing = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text(if (playing) "⏹ Stop" else "▶️ Preview sunao") }
    }
}

// ---------------------------------------------------------------- NOTES
@Composable
fun NotesScreen() {
    val ctx = LocalContext.current
    val st = remember { SettingsStore(ctx) }
    var notes by remember { mutableStateOf(st.notes()) }
    var text by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Love notes alarm band hone ke baad kabhi kabhi dikhenge 💌", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = text, onValueChange = { text = it.take(140) }, label = { Text("Ek pyaara note likho") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                if (text.isNotBlank()) {
                    notes = notes + text.trim(); st.setNotes(notes); text = ""
                }
            }) { Text("Add") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notes.size) { i ->
                Card(
                    Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("💗 " + notes[i], Modifier.weight(1f).padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                        IconButton(onClick = {
                            notes = notes.filterIndexed { idx, _ -> idx != i }; st.setNotes(notes)
                        }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- THEME
@Composable
fun ThemeScreen(theme: Int, darkMode: Int, onTheme: (Int) -> Unit, onDark: (Int) -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Colour theme", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        ThemeNames.forEachIndexed { i, name ->
            Card(
                Modifier.fillMaxWidth().clickable { onTheme(i) }, shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = if (theme == i) 6.dp else 1.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(accentOf(i)))
                    Text(name, Modifier.weight(1f).padding(start = 14.dp), fontSize = 17.sp)
                    if (theme == i) Text("✓", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Mode", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        listOf("Phone ke hisaab se", "Light", "Dark 🌙").forEachIndexed { i, n ->
            Row(Modifier.fillMaxWidth().clickable { onDark(i) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = darkMode == i, onClick = { onDark(i) })
                Text(n)
            }
        }
    }
}

// ---------------------------------------------------------------- SETTINGS
@Composable
fun SettingsScreen(resumeTick: Int, onRefresh: () -> Unit, onTogetherChanged: () -> Unit) {
    val ctx = LocalContext.current
    val st = remember { SettingsStore(ctx) }
    var gentle by remember { mutableStateOf(st.gentle) }
    var together by remember { mutableStateOf(st.together) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onRefresh() }

    // resumeTick change hone par recompose => status refresh
    val tick = resumeTick
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp).also { tick },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Alarm ke liye permissions", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        PermRow("🔔 Notifications", "Alarm screen dikhane ke liye", Perms.notif(ctx)) {
            if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else Perms.openNotifSettings(ctx)
        }
        PermRow("📱 Full-screen alarm", "Lock screen par alarm khulne ke liye (Android 14+)", Perms.fullScreen(ctx)) { Perms.openFullScreen(ctx) }
        PermRow("🔋 Battery unrestricted", "Taaki phone alarm ko kill na kare", Perms.battery(ctx)) { Perms.openBattery(ctx) }
        PermRow("🔕 Do Not Disturb access", "DND 'Total silence' me bhi alarm bajne ke liye", Perms.dnd(ctx)) { Perms.openDnd(ctx) }
        PermRow("🪟 Display over other apps", "Backup: alarm screen zabardasti kholne ke liye", Perms.overlay(ctx)) { Perms.openOverlay(ctx) }

        Spacer(Modifier.height(6.dp))
        Text("Alarm sound", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Gentle rise")
                Text("Awaaz dheere dheere badhe (default: seedha full)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = gentle, onCheckedChange = { gentle = it; st.gentle = it })
        }

        Spacer(Modifier.height(6.dp))
        Text("Hum saath hain 💞", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        OutlinedTextField(
            value = together,
            onValueChange = { v ->
                together = v.take(10)
                val ok = v.isBlank() || try { LocalDate.parse(v); true } catch (e: Exception) { false }
                if (ok) { st.together = v; onTogetherChanged() }
            },
            label = { Text("Date (YYYY-MM-DD)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PermRow(title: String, desc: String, ok: Boolean, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium)
                Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (ok) Text("✅", fontSize = 22.sp) else Button(onClick = onClick) { Text("Allow") }
        }
    }
}

// ---------------------------------------------------------------- ABOUT
@Composable
fun AboutScreen() {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("💗", fontSize = 80.sp)
        Text("Tanu", fontSize = 48.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("v1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text(
            "Tanvi ke liye, bahut saare pyaar se banaya gaya alarm 🌸\n\nSilent ho ya mute — alarm bajega.\nMath solve karo, tab uthna 😄",
            textAlign = TextAlign.Center, lineHeight = 22.sp
        )
    }
}
