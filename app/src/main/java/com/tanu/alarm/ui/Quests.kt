package com.tanu.alarm.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanu.alarm.data.SettingsStore
import kotlinx.coroutines.delay
import kotlin.random.Random

class QuestDef(val id: String, val emoji: String, val title: String, val desc: String)

object Quests {
    val all = listOf(
        QuestDef("match", "🃏", "Jodi milao (Game)", "Card palto, same emoji ki jodi milao"),
        QuestDef("catch", "💗", "Dil pakdo (Game)", "Kudte hue dil ko 8 baar pakdo"),
        QuestDef("lights", "💡", "Sab dil jalao (Game)", "Puzzle: sab dil pink kar do"),
        QuestDef("react", "⚡", "Jaldi dabao (Game)", "Hara hote hi 3 baar tap karo"),
        QuestDef("add", "➕", "Jod (Addition)", "Do number jodo"),
        QuestDef("sub", "➖", "Ghatao (Subtraction)", "Bada number me se chhota ghatao"),
        QuestDef("mul", "✖️", "Guna (Multiply)", "Table yaad hai na? 😉"),
        QuestDef("pattern", "🔢", "Agla number", "Pattern pehchano, agla number likho"),
        QuestDef("phrase", "⌨️", "Likho", "Line bilkul sahi type karo"),
        QuestDef("reverse", "🔁", "Ulta likho", "Shabd ko ulta type karo"),
        QuestDef("unscramble", "🔤", "Shabd banao", "Bikhre akshar jodkar shabd likho"),
        QuestDef("count", "🧮", "Emoji ginti", "Dhyan se gino, kitne hain"),
        QuestDef("odd", "🧐", "Alag kaun?", "Jo emoji baaki se alag hai use dabao"),
        QuestDef("stroop", "🎨", "Rang pehchano", "Shabd nahi, dikhne wala rang chuno"),
        QuestDef("truefalse", "✅", "Sahi equation", "Jo equation sahi hai wo chuno"),
        QuestDef("riddle", "🧩", "Paheli / GK", "Sahi jawab chuno"),
        QuestDef("tap", "👆", "Number tap", "1 se 9 tak order me dabao"),
        QuestDef("memory", "🎵", "Yaad rakho", "Rang ka pattern dekho aur dohrao"),
        QuestDef("shake", "📳", "Phone hilao", "Phone ko 15 baar zor se hilao"),
        QuestDef("hold", "🤲", "Dabaye rakho", "Button ko 4 second dabaye rakho")
    )

    fun get(id: String): QuestDef {
        if (id == "daily") {
            val no = DailyQuests.todayIndex() + 1
            return QuestDef("daily", "🌅", "Aaj ka Morning Quest", "#$no / ${DailyQuests.TOTAL} • din me sirf ek baar")
        }
        return all.firstOrNull { it.id == id } ?: all[0]
    }

    fun enabledPool(st: SettingsStore): List<String> {
        val on = st.enabledQuests()
        val pool = all.map { it.id }.filter { it in on }
        return pool.ifEmpty { all.map { it.id } }
    }

    /** n alag-alag quests (bag shuffle => repeat kam) */
    fun pick(st: SettingsStore, n: Int): List<String> {
        val pool = enabledPool(st)
        val out = ArrayList<String>()
        var bag = pool.shuffled()
        while (out.size < n) {
            if (bag.isEmpty()) bag = pool.shuffled()
            out.add(bag.first())
            bag = bag.drop(1)
        }
        return out
    }
}

@Composable
fun QuestHost(id: String, onSolved: () -> Unit) {
    when (id) {
        "add", "sub", "mul", "pattern", "phrase", "reverse", "unscramble", "count" -> InputQuest(id, onSolved)
        "odd", "stroop", "truefalse", "riddle" -> ChoiceQuest(id, onSolved)
        "daily" -> DailyQuest(onSolved)
        "tap" -> TapQuest(onSolved)
        "memory" -> MemoryQuest(onSolved)
        "shake" -> ShakeQuest(onSolved)
        "hold" -> HoldQuest(onSolved)
        "catch" -> CatchGame(onSolved)
        "match" -> MatchGame(onSolved)
        "lights" -> LightsGame(onSolved)
        "react" -> ReactGame(onSolved)
        else -> InputQuest("add", onSolved)
    }
}

// ============================================================ INPUT QUESTS
private class QData(val prompt: String, val answer: String, val numeric: Boolean, val big: Boolean = false)

private val phrases = listOf(
    "good morning tanvi", "main uth gayi", "aaj ka din mera hai", "subah ho gayi hai", "main sabse pyaari hoon"
)
private val reverseWords = listOf("tanvi", "subah", "pyaar", "sapne", "suraj", "muskaan", "gulab")
private val scrambleWords = listOf("pyaar", "subah", "gulab", "suraj", "mithai", "chandni", "sapna")
private val countEmojis = listOf("💗", "🌸", "⭐", "🍓", "🦋")

private fun genInput(id: String): QData = when (id) {
    "add" -> {
        val a = Random.nextInt(12, 90); val b = Random.nextInt(12, 90)
        QData("$a + $b = ?", "${a + b}", true, true)
    }
    "sub" -> {
        val a = Random.nextInt(40, 100); val b = Random.nextInt(11, a - 5)
        QData("$a − $b = ?", "${a - b}", true, true)
    }
    "mul" -> {
        val a = Random.nextInt(3, 13); val b = Random.nextInt(3, 10)
        QData("$a × $b = ?", "${a * b}", true, true)
    }
    "pattern" -> {
        val s = Random.nextInt(2, 10)
        if (Random.nextBoolean()) {
            val d = Random.nextInt(2, 8)
            val seq = (0..3).map { s + d * it }
            QData(seq.joinToString(", ") + ", ?", "${s + d * 4}", true, true)
        } else {
            val seq = (0..3).map { s shl it }
            QData(seq.joinToString(", ") + ", ?", "${s shl 4}", true, true)
        }
    }
    "phrase" -> {
        val p = phrases.random()
        QData("Ye bilkul aise likho:\n\"$p\"", p, false)
    }
    "reverse" -> {
        val w = reverseWords.random()
        QData("\"$w\" ko ULTA likho", w.reversed(), false)
    }
    "unscramble" -> {
        val w = scrambleWords.random()
        var s = w.toList().shuffled().joinToString("")
        var guard = 0
        while (s == w && guard < 20) { s = w.toList().shuffled().joinToString(""); guard++ }
        QData("Bikhre akshar:\n${s.uppercase()}\nSahi shabd likho", w, false)
    }
    else -> { // count
        val target = countEmojis.random()
        val others = countEmojis.filter { it != target }
        val n = Random.nextInt(3, 9)
        val items = (List(n) { target } + List(15 - n) { others.random() }).shuffled()
        val grid = items.chunked(5).joinToString("\n") { it.joinToString(" ") }
        QData("Kitne $target hain?\n\n$grid", "$n", true)
    }
}

@Composable
private fun InputQuest(id: String, onSolved: () -> Unit) {
    val view = LocalView.current
    var gen by remember { mutableIntStateOf(0) }
    val q = remember(gen) { genInput(id) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(gen) { try { focus.requestFocus() } catch (e: Exception) { } }

    fun check() {
        val ok = if (q.numeric) input.trim() == q.answer else input.trim().equals(q.answer, ignoreCase = true)
        if (ok) {
            onSolved()
        } else {
            Hx.bad(view); wrong = true; input = ""; gen++
        }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            q.prompt,
            fontSize = if (q.big) 36.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = if (q.big) 42.sp else 30.sp
        )
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = if (q.numeric) it.filter { c -> c.isDigit() }.take(5) else it.take(30)
                wrong = false
            },
            singleLine = true, isError = wrong,
            label = { Text("Jawab") },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (q.numeric) KeyboardType.Number else KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { check() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus)
        )
        if (wrong) Text("Galat 🙈 naya sawaal try karo", color = MaterialTheme.colorScheme.error)
        BouncyButton(onClick = { check() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Check ✅", fontSize = 17.sp)
        }
    }
}

// ============================================================ CHOICE QUESTS
private class CData(
    val title: String,
    val prompt: String,
    val options: List<String>,
    val correct: Int,
    val cols: Int = 1,
    val promptColor: Color? = null
)

private val oddPairs = listOf(
    "🌸" to "🌺", "💗" to "💖", "🍎" to "🍅", "🌙" to "🌛",
    "🐶" to "🐕", "⭐" to "🌟", "🍓" to "🍒", "😊" to "😄"
)

private class Riddle(val q: String, val ans: String, val wrong: List<String>)

private val riddles = listOf(
    Riddle("Ek saal me kitne mahine hote hain?", "12", listOf("10", "11", "13")),
    Riddle("Suraj kis disha me nikalta hai?", "Poorv (East)", listOf("Pashchim (West)", "Uttar (North)", "Dakshin (South)")),
    Riddle("Bharat ki rajdhani kya hai?", "New Delhi", listOf("Mumbai", "Kolkata", "Jaipur")),
    Riddle("Roz subah uthkar sabse pehle kya karna chahiye?", "Muskurana 😊", listOf("Dobara sona", "Snooze dabana", "Phone me kho jana")),
    Riddle("Paani ka rang kaisa hota hai?", "Rangheen", listOf("Neela", "Hara", "Laal")),
    Riddle("Kaunsa jaanwar 'meow' bolta hai?", "Billi 🐱", listOf("Kutta", "Gaay", "Sher")),
    Riddle("Ek din me kitne ghante hote hain?", "24", listOf("12", "20", "60")),
    Riddle("Taj Mahal kis shehar me hai?", "Agra", listOf("Delhi", "Jaipur", "Lucknow")),
    Riddle("Indradhanush me kitne rang hote hain?", "7", listOf("5", "6", "9")),
    Riddle("Raat ko aasmaan me kya chamakta hai?", "Chand aur taare", listOf("Suraj", "Badal", "Indradhanush"))
)

private val inkColors = listOf(
    "Laal" to Color(0xFFE53935),
    "Neela" to Color(0xFF1E88E5),
    "Hara" to Color(0xFF43A047),
    "Peela" to Color(0xFFF9A825)
)

private fun genChoice(id: String): CData = when (id) {
    "odd" -> {
        val p = oddPairs.random()
        val flip = Random.nextBoolean()
        val base = if (flip) p.first else p.second
        val odd = if (flip) p.second else p.first
        val idx = Random.nextInt(9)
        CData("Alag wala emoji dabao 🧐", "", List(9) { if (it == idx) odd else base }, idx, 3)
    }
    "stroop" -> {
        val word = inkColors.random()
        var ink = inkColors.random()
        while (ink.first == word.first) ink = inkColors.random()
        val opts = inkColors.map { it.first }.shuffled()
        CData("Shabd padho mat, uska RANG chuno!", word.first, opts, opts.indexOf(ink.first), 2, ink.second)
    }
    "truefalse" -> {
        val a = Random.nextInt(11, 60); val b = Random.nextInt(11, 40)
        val right = a + b
        val wrongs = HashSet<Int>()
        while (wrongs.size < 3) {
            val w = right + Random.nextInt(-9, 10)
            if (w != right && w > 0) wrongs.add(w)
        }
        val vals = (wrongs.toList() + right).shuffled()
        CData("Sahi equation chuno", "", vals.map { "$a + $b = $it" }, vals.indexOf(right), 1)
    }
    else -> { // riddle
        val r = riddles.random()
        val opts = (r.wrong + r.ans).shuffled()
        CData(r.q, "", opts, opts.indexOf(r.ans), 1)
    }
}

@Composable
private fun ChoiceQuest(id: String, onSolved: () -> Unit) {
    val view = LocalView.current
    var gen by remember { mutableIntStateOf(0) }
    val q = remember(gen) { genChoice(id) }
    var wrong by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(q.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (q.prompt.isNotBlank()) {
            Text(
                q.prompt, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                color = q.promptColor ?: MaterialTheme.colorScheme.onSurface
            )
        }
        q.options.chunked(q.cols).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { c, opt ->
                    val idx = r * q.cols + c
                    FilledTonalButton(
                        onClick = {
                            if (idx == q.correct) {
                                onSolved()
                            } else {
                                Hx.bad(view); wrong = true; gen++
                            }
                        },
                        modifier = Modifier.weight(1f).height(if (q.cols > 1) 64.dp else 54.dp)
                    ) {
                        Text(opt, fontSize = if (id == "odd") 28.sp else 16.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        if (wrong) Text("Galat 🙈 naya sawaal", color = MaterialTheme.colorScheme.error)
    }
}

// ============================================================ TAP ORDER
@Composable
private fun TapQuest(onSolved: () -> Unit) {
    val view = LocalView.current
    var round by remember { mutableIntStateOf(0) }
    val nums = remember(round) { (1..9).shuffled() }
    var next by remember(round) { mutableIntStateOf(1) }
    var wrong by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ab dabao: $next", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        nums.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { n ->
                    val done = n < next
                    FilledTonalButton(
                        onClick = {
                            if (n == next) {
                                Hx.tick(view)
                                wrong = false
                                if (n == 9) {
                                    onSolved()
                                } else {
                                    next++
                                }
                            } else {
                                Hx.bad(view); wrong = true; round++
                            }
                        },
                        enabled = !done,
                        modifier = Modifier.weight(1f).height(64.dp)
                    ) { Text(if (done) "💗" else "$n", fontSize = 24.sp) }
                }
            }
        }
        if (wrong) Text("Galat 🙈 phir se 1 se shuru karo", color = MaterialTheme.colorScheme.error)
    }
}

// ============================================================ MEMORY (Simon)
private val padColors = listOf(Color(0xFFE85D9B), Color(0xFF7C4DFF), Color(0xFF29B6F6), Color(0xFFFFB300))

@Composable
private fun MemoryQuest(onSolved: () -> Unit) {
    val view = LocalView.current
    var round by remember { mutableIntStateOf(0) }
    val seq = remember(round) { List(4) { Random.nextInt(4) } }
    var pos by remember(round) { mutableIntStateOf(0) }
    var showing by remember(round) { mutableStateOf(true) }
    var lit by remember(round) { mutableIntStateOf(-1) }
    var wrong by remember { mutableStateOf(false) }

    LaunchedEffect(round) {
        delay(600)
        for (s in seq) {
            lit = s; Hx.tick(view)
            delay(550)
            lit = -1
            delay(250)
        }
        showing = false
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            if (showing) "Dhyan se dekho 👀" else "Ab dohrao! (${pos}/${seq.size})",
            fontSize = 20.sp, fontWeight = FontWeight.Bold
        )
        for (r in 0..1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in 0..1) {
                    val i = r * 2 + c
                    val a by animateFloatAsState(if (lit == i) 1f else 0.35f, tween(150), label = "pad$i")
                    Box(
                        Modifier
                            .weight(1f)
                            .height(88.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(padColors[i].copy(alpha = a))
                            .clickable(enabled = !showing) {
                                if (i == seq[pos]) {
                                    Hx.tick(view)
                                    wrong = false
                                    pos++
                                    if (pos >= seq.size) onSolved()
                                } else {
                                    Hx.bad(view); wrong = true; round++
                                }
                            }
                    )
                }
            }
        }
        if (wrong) Text("Galat 🙈 naya pattern", color = MaterialTheme.colorScheme.error)
    }
}

// ============================================================ SHAKE
@Composable
private fun ProgressBar(frac: Float) {
    val f by animateFloatAsState(frac.coerceIn(0f, 1f), tween(200), label = "bar")
    Box(
        Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun ShakeQuest(onSolved: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val need = 15
    var count by remember { mutableIntStateOf(0) }
    val cb = rememberUpdatedState(onSolved)
    val sm = remember { ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember { sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    val t = rememberInfiniteTransition(label = "shake")
    val rot = t.animateFloat(
        -14f, 14f, infiniteRepeatable(tween(130), RepeatMode.Reverse), label = "rot"
    )

    DisposableEffect(Unit) {
        var last = 0L
        var fired = false
        val l = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val x = e.values[0]; val y = e.values[1]; val z = e.values[2]
                val g = Math.sqrt((x * x + y * y + z * z).toDouble())
                val now = System.currentTimeMillis()
                if (g > 20.0 && now - last > 300) {
                    last = now
                    count++
                    Hx.tick(view)
                    if (count >= need && !fired) {
                        fired = true
                        cb.value()
                    }
                }
            }

            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) sm.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(l) }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("📳", fontSize = 64.sp, modifier = Modifier.graphicsLayer { rotationZ = rot.value })
        Text("$count / $need", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        ProgressBar(count / need.toFloat())
        if (sensor == null) {
            Text("Sensor nahi mila, isliye button dabao:", color = MaterialTheme.colorScheme.onSurfaceVariant)
            BouncyButton(
                onClick = { count++; if (count >= need) onSolved() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Tap! 👆") }
        }
    }
}

// ============================================================ HOLD
@Composable
private fun HoldQuest(onSolved: () -> Unit) {
    val view = LocalView.current
    var holding by remember { mutableStateOf(false) }
    var prog by remember { mutableStateOf(0f) }
    val cb = rememberUpdatedState(onSolved)

    LaunchedEffect(holding) {
        if (holding) {
            var ms = 0L
            while (ms < 4000L) {
                delay(50)
                ms += 50
                prog = ms / 4000f
                if (ms % 500L == 0L) Hx.tick(view)
            }
            cb.value()
        } else {
            prog = 0f
        }
    }
    val scale by animateFloatAsState(if (holding) 1.12f else 1f, tween(200), label = "holdScale")

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier
                .size(130.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            Text("💗", fontSize = 52.sp)
        }
        ProgressBar(prog)
        Text(
            if (holding) "Bas thoda aur... chhodna mat 🥺" else "Dabao aur dabaye rakho",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
