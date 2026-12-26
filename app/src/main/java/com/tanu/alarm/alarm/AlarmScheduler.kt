package com.tanu.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.tanu.alarm.MainActivity
import com.tanu.alarm.data.Alarm
import com.tanu.alarm.data.AlarmStore
import com.tanu.alarm.widget.NextAlarmWidget
import java.util.Calendar

object AlarmScheduler {

    fun nextTrigger(a: Alarm, now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = now
        c.set(Calendar.HOUR_OF_DAY, a.hour)
        c.set(Calendar.MINUTE, a.minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        for (i in 0..8) {
            val dayOk = a.days.isEmpty() || a.days.contains(c.get(Calendar.DAY_OF_WEEK))
            if (c.timeInMillis > now && dayOk) return c.timeInMillis
            c.add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    /** (alarm, triggerMillis) of the soonest enabled alarm */
    fun nextOverall(list: List<Alarm>, now: Long = System.currentTimeMillis()): Pair<Alarm, Long>? =
        list.filter { it.enabled }.map { it to nextTrigger(it, now) }.minByOrNull { it.second }

    private fun firePi(ctx: Context, id: Int, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            ctx, id, Intent(ctx, AlarmReceiver::class.java).putExtra("id", id),
            flags or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(ctx: Context, a: Alarm) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val show = PendingIntent.getActivity(
            ctx, 10000 + a.id, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val fire = firePi(ctx, a.id, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val at = nextTrigger(a)
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), fire)
        } catch (e: SecurityException) {
            // Exact permission na mile to bhi crash nahi; inexact (Doze me bhi chalne wala) fallback
            try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, fire) } catch (x: Exception) { }
        }
    }

    fun cancel(ctx: Context, id: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = firePi(ctx, id, PendingIntent.FLAG_NO_CREATE)
        if (pi != null) {
            am.cancel(pi)
            pi.cancel()
        }
    }

    /**
     * Ring hone ka FINAL rule (alarm bajte waqt check hota hai, flag par bharosa nahi):
     *  - main 7:00 (lock=1): tabhi bajega jab ON ho
     *  - backup 8:00 (lock=2): tabhi bajega jab main 7:00 OFF ho
     *  - baaki: ON ho to
     */
    fun shouldRing(all: List<Alarm>, a: Alarm): Boolean {
        if (a.lock == 2) {
            val main = all.firstOrNull { it.lock == 1 }
            return if (main != null) !main.enabled else a.enabled
        }
        return a.enabled
    }

    /** Backup (lock=2) tabhi ON jab main (lock=1) pause ho */
    fun syncBackup(ctx: Context) {
        val store = AlarmStore(ctx)
        val all = store.all()
        val main = all.firstOrNull { it.lock == 1 } ?: return
        val bk = all.firstOrNull { it.lock == 2 } ?: return
        val want = !main.enabled
        if (bk.enabled != want) {
            val n = bk.copy(enabled = want)
            store.save(n)
            if (want) schedule(ctx, n) else cancel(ctx, n.id)
        }
    }

    /**
     * T47: main OFF sirf ek din ke liye. Skip hone wale 7:00 ke baad wala backup baj jaye to main wapas ON.
     * `grace`: itna time beetne par hi ON karo, taaki baj-ne wala backup cancel na ho.
     */
    fun restoreMain(ctx: Context, grace: Long, now: Long = System.currentTimeMillis()) {
        val store = AlarmStore(ctx)
        val all = store.all()
        val main = all.firstOrNull { it.lock == 1 } ?: return
        val bk = all.firstOrNull { it.lock == 2 } ?: return
        when {
            main.enabled -> store.resumeAt = 0L
            store.resumeAt == 0L -> store.resumeAt = nextTrigger(bk, nextTrigger(main, now))
            now >= store.resumeAt + grace -> {
                store.save(main.copy(enabled = true))
                store.resumeAt = 0L
            }
        }
    }

    fun rescheduleAll(ctx: Context, grace: Long = 10 * 60_000L) {
        restoreMain(ctx, grace)
        syncBackup(ctx)
        val all = AlarmStore(ctx).all()
        for (a in all) {
            if (shouldRing(all, a)) schedule(ctx, a) else cancel(ctx, a.id)
        }
        // Purane/delete hue alarms ke bache hue system alarms bhi saaf (stale alarm bajne se bachao)
        val known = all.map { it.id }.toSet()
        val top = (known.maxOrNull() ?: 0) + 30
        for (id in 1..top) if (id !in known) cancel(ctx, id)
        NextAlarmWidget.update(ctx)
    }
}
