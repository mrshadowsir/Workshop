package com.tanu.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.random.Random

class Quiz(val text: String, val answer: Int)

/** type: 0 = add, 1 = subtract, 2 = multiply */
fun makeQuiz(type: Int): Quiz = when (type) {
    0 -> {
        val a = Random.nextInt(10, 100); val b = Random.nextInt(10, 100)
        Quiz("$a + $b", a + b)
    }
    1 -> {
        val a = Random.nextInt(30, 100); val b = Random.nextInt(10, a)
        Quiz("$a − $b", a - b)
    }
    else -> {
        val a = Random.nextInt(3, 13); val b = Random.nextInt(3, 10)
        Quiz("$a × $b", a * b)
    }
}

@Composable
fun AlarmRingScreen(
    label: String,
    sweetMessage: String,
    checkPassword: (String) -> Boolean,
    onSolvedAll: () -> Unit,
    onFinished: () -> Unit
) {
    val order = remember { listOf(0, 1, 2).shuffled() }
    var step by remember { mutableIntStateOf(0) }
    var quiz by remember { mutableStateOf(makeQuiz(order[0])) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var showPw by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    LaunchedEffect(quiz) { try { focus.requestFocus() } catch (e: Exception) { } }
    BackHandler(enabled = !done) { }

    fun finishAll() {
        done = true
        onSolvedAll()
    }

    fun check() {
        if (input.trim().toIntOrNull() == quiz.answer) {
            wrong = false; input = ""
            val s = step + 1
            step = s
            if (s >= 3) finishAll() else quiz = makeQuiz(order[s])
        } else {
            wrong = true; input = ""
            quiz = makeQuiz(order[step])
        }
    }

    val bg = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
    )

    if (done) {
        Box(Modifier.fillMaxSize().background(bg)) {
            FallingHearts(16)
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🌸", fontSize = 70.sp)
                Text(
                    "Good Morning Tanvi 💗", fontSize = 34.sp, fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(sweetMessage, fontSize = 17.sp, textAlign = TextAlign.Center, lineHeight = 24.sp)
                Spacer(Modifier.height(32.dp))
                Button(onClick = onFinished, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Din shuru karo 💗", fontSize = 17.sp)
                }
            }
        }
        return
    }

    val pulse = rememberInfiniteTransition(label = "bell").animateFloat(
        initialValue = 1f, targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val (tm, ap) = timeParts(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))

    Box(Modifier.fillMaxSize().background(bg)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("⏰", fontSize = 60.sp, modifier = Modifier.graphicsLayer { scaleX = pulse.value; scaleY = pulse.value })
            Text("$tm $ap", fontSize = 56.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.primary)
            Text(
                "Good Morning Tanvi 💗", fontSize = 30.sp, fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            if (label.isNotBlank()) Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Alarm band karne ke liye 3 sawaal solve karo",
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0 until 3) Text(if (i < step) "💗" else "🤍", fontSize = 28.sp)
            }
            Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                Column(
                    Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Sawaal ${step + 1} / 3", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${quiz.text} = ?", fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = input, onValueChange = { input = it.filter { c -> c.isDigit() }.take(5); wrong = false },
                        singleLine = true, isError = wrong,
                        label = { Text("Jawab") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { check() }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                    )
                    if (wrong) Text("Galat 🙈 naya sawaal try karo", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { check() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Check ✅", fontSize = 17.sp)
                    }
                }
            }
            TextButton(onClick = { showPw = true }) { Text("Emergency unlock (password)", fontSize = 12.sp) }
        }
    }

    if (showPw) {
        var pw by remember { mutableStateOf("") }
        var bad by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPw = false },
            title = { Text("Emergency unlock") },
            text = {
                OutlinedTextField(
                    value = pw, onValueChange = { pw = it; bad = false }, singleLine = true, isError = bad,
                    label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (checkPassword(pw)) { showPw = false; finishAll() } else bad = true
                }) { Text("Unlock") }
            },
            dismissButton = { TextButton(onClick = { showPw = false }) { Text("Cancel") } }
        )
    }
}
