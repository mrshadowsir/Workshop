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
    val enabled: Boolean = true,
    /** 0 = normal, 1 = main default (delete nahi, pause ho sakta hai), 2 = backup (delete/pause nahi; main pause ho to apne aap ON) */
    val lock: Int = 0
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
                        o.optString("label", ""), o.optBoolean("enabled", true), o.optInt("lock", 0)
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
                    .put("label", a.label).put("enabled", a.enabled).put("lock", a.lock)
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

    /** T47: main 7:00 kab apne aap wapas ON hoga (millis). 0 = koi skip nahi. */
    var resumeAt: Long
        get() = prefs.getLong("resumeAt", 0L)
        set(v) = prefs.edit().putLong("resumeAt", v).apply()

    fun newId(): Int = (all().maxOfOrNull { it.id } ?: 0) + 1

    /**
     * Do default alarms (roz): 7:00 main (delete nahi, pause ho sakta hai) aur 8:00 backup (delete/pause nahi,
     * main pause ho tabhi ON). Har app start par check hota hai.
     */
    fun ensureDefaults() {
        var list = all()
        val main = (list.firstOrNull { it.lock == 1 }
            ?: list.firstOrNull { it.hour == 7 && it.minute == 0 && it.days.size == 7 && it.lock == 0 }?.copy(lock = 1)
            ?: Alarm(newId(), 7, 0, (1..7).toSet(), "Good Morning Tanvi 💗", true, 1))
        save(main)
        list = all()
        val bk = (list.firstOrNull { it.lock == 2 }
            ?: list.firstOrNull { it.hour == 8 && it.minute == 0 && it.days.size == 7 && it.lock == 0 }?.copy(lock = 2)
            ?: Alarm(newId(), 8, 0, (1..7).toSet(), "Backup 🔒", !main.enabled, 2))
        save(bk.copy(enabled = !main.enabled))
    }
}

/** Default 3 quests (sabse upar ke) */
val DEFAULT_QUESTS = listOf("match", "catch", "add")

class SettingsStore(ctx: Context) {
    private val p = ctx.applicationContext.getSharedPreferences("tanu_settings", Context.MODE_PRIVATE)

    var theme: Int
        get() = p.getInt("theme", 0)
        set(v) = p.edit().putInt("theme", v).apply()

    /** 0 = system, 1 = light, 2 = dark */
    var dark: Int
        get() = p.getInt("dark", 0)
        set(v) = p.edit().putInt("dark", v).apply()

    /** Permission screen sirf pehli baar dikhti hai (optional) */
    var gateSeen: Boolean
        get() = p.getBoolean("gateSeen", false)
        set(v) = p.edit().putBoolean("gateSeen", v).apply()

    /** Home ka "optional permissions" hint chhupa diya? */
    var permHintHidden: Boolean
        get() = p.getBoolean("permHintHidden", false)
        set(v) = p.edit().putBoolean("permHintHidden", v).apply()

    /** T46: sci-fi animations ON/OFF (default ON) */
    var scifi: Boolean
        get() = p.getBoolean("scifi", true)
        set(v) = p.edit().putBoolean("scifi", v).apply()

    /** T52: naya look ek baar apply (baad me Theme/Settings se badal sakte ho) */
    fun ensureNewLook() {
        if (!p.getBoolean("newLookT52", false)) {
            p.edit().putInt("theme", 0).putBoolean("scifi", false).putBoolean("newLookT52", true).apply()
        }
    }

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

    /** Hamesha exactly 3 quests ON (order me). Default: sabse upar ke 3. Naya key => purani state hat jati hai. */
    fun enabledList(): List<String> {
        val l = p.getString("qOn4", null)?.split(",")?.filter { it.isNotBlank() }
        return if (l == null || l.size != 3) DEFAULT_QUESTS else l
    }

    fun enabledQuests(): Set<String> = enabledList().toSet()

    /**
     * OFF karo => list me agla OFF quest apne aap ON. ON karo => sabse purana ON wala OFF.
     * Hamesha 3 hi ON rehte hain.
     */
    fun toggleQuest(id: String, on: Boolean, allIds: List<String>) {
        val l = enabledList().toMutableList()
        if (on) {
            if (id in l) return
            l.add(id); l.removeAt(0)
        } else {
            val pos = l.indexOf(id)
            if (pos < 0) return
            val start = allIds.indexOf(id)
            var repl: String? = null
            for (k in 1..allIds.size) {
                val c = allIds[(start + k) % allIds.size]
                if (c !in l) { repl = c; break }
            }
            if (repl != null) l[pos] = repl
        }
        p.edit().putString("qOn4", l.joinToString(",")).apply()
    }

    /** yyyy-MM-dd: us din ka Morning Quest solve ho chuka */
    var dailyDone: String
        get() = p.getString("dailyDone", "") ?: ""
        set(v) = p.edit().putString("dailyDone", v).apply()

    fun dailyPending(): Boolean = dailyDone != LocalDate.now().toString()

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
