package com.tanu.alarm.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** days: Calendar.SUNDAY(1)..SATURDAY(7). Empty = ek baar. */
data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val days: Set<Int> = emptySet(),
    val label: String = "",
    val enabled: Boolean = true
)

class AlarmStore(ctx: Context) {
    private val prefs = ctx.applicationContext.getSharedPreferences("tanu_alarms", Context.MODE_PRIVATE)

    fun all(): List<Alarm> {
        val raw = prefs.getString("list", "[]") ?: "[]"
        val out = ArrayList<Alarm>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val d = HashSet<Int>()
                val da = o.optJSONArray("days")
                if (da != null) for (j in 0 until da.length()) d.add(da.getInt(j))
                out.add(
                    Alarm(
                        o.getInt("id"), o.getInt("hour"), o.getInt("minute"), d,
                        o.optString("label", ""), o.optBoolean("enabled", true)
                    )
                )
            }
        } catch (e: Exception) {
        }
        return out.sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    fun get(id: Int): Alarm? = all().firstOrNull { it.id == id }

    private fun write(list: List<Alarm>) {
        val arr = JSONArray()
        for (a in list) {
            arr.put(
                JSONObject()
                    .put("id", a.id).put("hour", a.hour).put("minute", a.minute)
                    .put("days", JSONArray(a.days.toList()))
                    .put("label", a.label).put("enabled", a.enabled)
            )
        }
        prefs.edit().putString("list", arr.toString()).apply()
    }

    fun save(a: Alarm) {
        write(all().filter { it.id != a.id } + a)
    }

    fun delete(id: Int) {
        write(all().filter { it.id != id })
    }

    fun newId(): Int = (all().maxOfOrNull { it.id } ?: 0) + 1

    /** Default: 7:00 AM roz (sab din). Sirf ek baar, aur agar pehle se na ho. */
    fun seedDefault(ctx: Context) {
        val st = SettingsStore(ctx)
        if (st.seeded) return
        st.seeded = true
        val has = all().any { it.hour == 7 && it.minute == 0 && it.days.size == 7 }
        if (!has) save(Alarm(newId(), 7, 0, (1..7).toSet(), "Good Morning Tanvi 💗", true))
    }
}

val DEFAULT_QUESTS = setOf("add", "pattern", "riddle")

class SettingsStore(ctx: Context) {
    private val p = ctx.applicationContext.getSharedPreferences("tanu_settings", Context.MODE_PRIVATE)

    var theme: Int
        get() = p.getInt("theme", 0)
        set(v) = p.edit().putInt("theme", v).apply()

    /** 0 = system, 1 = light, 2 = dark */
    var dark: Int
        get() = p.getInt("dark", 0)
        set(v) = p.edit().putInt("dark", v).apply()

    var seeded: Boolean
        get() = p.getBoolean("seeded", false)
        set(v) = p.edit().putBoolean("seeded", v).apply()

    var haptics: Boolean
        get() = p.getBoolean("haptics", true)
        set(v) = p.edit().putBoolean("haptics", v).apply()

    /** v1.2: haptics default ON. Is update par ek baar ON kar do (baad me user chahe to Settings me band kare). */
    fun ensureHapticsOn() {
        if (!p.getBoolean("hapOnV12", false)) p.edit().putBoolean("haptics", true).putBoolean("hapOnV12", true).apply()
    }

    /** Ek alarm band karne ke liye kitne quests (1..5) */
    var questCount: Int
        get() = p.getInt("questCount", 3).coerceIn(1, 5)
        set(v) = p.edit().putInt("questCount", v.coerceIn(1, 5)).apply()

    var questsDone: Int
        get() = p.getInt("questsDone", 0)
        set(v) = p.edit().putInt("questsDone", v).apply()

    /** Default sirf 3 quests ON. Kam se kam 3 hamesha ON (naya key "qOn" => purani galat state hat jati hai). */
    fun enabledQuests(): Set<String> {
        val s = p.getStringSet("qOn", null)
        return if (s == null || s.size < 3) HashSet(DEFAULT_QUESTS) else HashSet(s)
    }

    /** false return = 3 se kam ho jate, isliye change nahi hua */
    fun setQuestOn(id: String, on: Boolean): Boolean {
        val s = HashSet(enabledQuests())
        if (on) s.add(id) else {
            if (s.size <= 3) return false
            s.remove(id)
        }
        p.edit().putStringSet("qOn", s).apply()
        return true
    }

    var gentle: Boolean
        get() = p.getBoolean("gentle", false)
        set(v) = p.edit().putBoolean("gentle", v).apply()

    var voice: Boolean
        get() = p.getBoolean("voice", true)
        set(v) = p.edit().putBoolean("voice", v).apply()

    var toneUri: String
        get() = p.getString("toneUri", "") ?: ""
        set(v) = p.edit().putString("toneUri", v).apply()

    /** yyyy-MM-dd */
    var together: String
        get() = p.getString("together", "") ?: ""
        set(v) = p.edit().putString("together", v).apply()

    var streak: Int
        get() = p.getInt("streak", 0)
        set(v) = p.edit().putInt("streak", v).apply()

    var lastWake: String
        get() = p.getString("lastWake", "") ?: ""
        set(v) = p.edit().putString("lastWake", v).apply()

    fun notes(): List<String> {
        val out = ArrayList<String>()
        try {
            val arr = JSONArray(p.getString("notes", "[]") ?: "[]")
            for (i in 0 until arr.length()) out.add(arr.getString(i))
        } catch (e: Exception) {
        }
        return out
    }

    fun setNotes(list: List<String>) {
        p.edit().putString("notes", JSONArray(list).toString()).apply()
    }

    fun recordWake() {
        val today = LocalDate.now().toString()
        if (lastWake == today) return
        streak = if (lastWake == LocalDate.now().minusDays(1).toString()) streak + 1 else 1
        lastWake = today
    }

    fun togetherDays(): Long? = try {
        if (together.isBlank()) null
        else ChronoUnit.DAYS.between(LocalDate.parse(together), LocalDate.now())
    } catch (e: Exception) {
        null
    }
}
