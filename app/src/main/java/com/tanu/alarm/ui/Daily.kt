package com.tanu.alarm.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

class DQ(val prompt: String, val answer: String, val numeric: Boolean)

/**
 * 1000 alag-alag Morning Quests (8 type x 125). Roz ek hi: din ka number (epoch day) % 1000.
 * Din me alarm kitni bhi baar baje, solve hone ke baad dobara nahi aata.
 */
object DailyQuests {
    const val TOTAL = 1000

    private val days = listOf("somvar", "mangalvar", "budhvar", "guruvar", "shukravar", "shanivar", "ravivar")
    private val adjs = listOf("pyaari", "mithi", "sunehri", "sukoon bhari", "khushnuma")
    private val nouns = listOf(
        "suraj", "chidiya", "gulab", "chai", "muskaan", "hawa", "phool", "titli", "badal", "kiran",
        "sapne", "ummeed", "dhoop", "hansi", "khushi", "pyaar", "roshni", "mithaas", "jharna", "kamal",
        "chandni", "tara", "bagiya", "shabnam", "pankh"
    )

    fun todayIndex(): Int = (LocalDate.now().toEpochDay() % TOTAL).toInt()

    fun forIndex(i: Int): DQ {
        val n = i / 8
        return when (i % 8) {
            0 -> {
                val a = 100 + n * 13; val b = 37 + (n * 29) % 90
                DQ("$a + $b = ?", "${a + b}", true)
            }
            1 -> {
                val a = 12 + n / 10; val b = 3 + n % 10
                DQ("$a × $b = ?", "${a * b}", true)
            }
            2 -> {
                val a = 200 + n * 8; val b = 17 + (n * 13) % 90
                DQ("$a − $b = ?", "${a - b}", true)
            }
            3 -> {
                val s = 2 + n % 20; val d = 2 + n / 20
                DQ("Agla number kya?\n" + (0..3).joinToString(", ") { "${s + d * it}" } + ", ?", "${s + d * 4}", true)
            }
            4 -> {
                val a = 1 + n % 11; val b = 2 + n / 11
                val t3 = a + b; val t4 = b + t3; val t5 = t3 + t4
                DQ("Har number pichle do ka jod hai. Agla?\n$a, $b, $t3, $t4, $t5, ?", "${t4 + t5}", true)
            }
            5 -> if (n % 2 == 0) {
                val h = 2 + n / 2
                DQ("$h ghante me kitne minute?", "${60 * h}", true)
            } else {
                val m = 3 + n / 2
                DQ("$m meter me kitne centimeter?", "${100 * m}", true)
            }
            6 -> {
                val p = "${adjs[n % 5]} subah ${nouns[n / 5]} ke saath"
                DQ("Ye bilkul aise likho:\n\"$p\"", p, false)
            }
            else -> {
                val start = n % 7; val off = 2 + n / 7
                DQ(
                    "Agar aaj ${days[start]} hai, to $off din baad kaunsa din hoga?\n(${days.joinToString(", ")})",
                    days[(start + off) % 7], false
                )
            }
        }
    }
}

private fun norm(s: String) = s.trim().lowercase().replace(Regex("\\s+"), " ")

@Composable
fun DailyQuest(onSolved: () -> Unit) {
    val view = LocalView.current
    val q = remember { DailyQuests.forIndex(DailyQuests.todayIndex()) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { try { focus.requestFocus() } catch (e: Exception) { } }

    fun check() {
        if (norm(input) == norm(q.answer)) onSolved()
        else { Hx.bad(view); wrong = true; input = "" }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            q.prompt, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, lineHeight = 30.sp
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = if (q.numeric) it.filter { c -> c.isDigit() }.take(7) else it.take(60); wrong = false },
            singleLine = true, isError = wrong,
            label = { Text("Jawab") },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (q.numeric) KeyboardType.Number else KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { check() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus)
        )
        if (wrong) Text("Galat 🙈 dobara try karo", color = MaterialTheme.colorScheme.error)
        BouncyButton(onClick = { check() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Check ✅", fontSize = 17.sp)
        }
    }
}
