package com.tanu.alarm.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tanu.alarm.MainActivity
import com.tanu.alarm.alarm.RingService

/** T51: countdown timer (app + widget dono yahi use karte hain) */
class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            START -> start(ctx, intent.getIntExtra("min", 5))
            STOP -> stop(ctx)
            FIRE -> {
                prefs(ctx).edit().remove("endAt").apply()
                TimerWidget.update(ctx)
                ContextCompat.startForegroundService(
                    ctx, Intent(ctx, RingService::class.java).putExtra("timer", true)
                )
            }
        }
    }

    companion object {
        const val START = "com.tanu.alarm.TIMER_START"
        const val STOP = "com.tanu.alarm.TIMER_STOP"
        const val FIRE = "com.tanu.alarm.TIMER_FIRE"

        private fun prefs(ctx: Context) = ctx.getSharedPreferences("tanu_timer", Context.MODE_PRIVATE)

        /** 0 = timer band */
        fun endAt(ctx: Context): Long = prefs(ctx).getLong("endAt", 0L)

        fun pi(ctx: Context, action: String, code: Int, min: Int = 0): PendingIntent =
            PendingIntent.getBroadcast(
                ctx, code, Intent(ctx, TimerReceiver::class.java).setAction(action).putExtra("min", min),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        fun start(ctx: Context, min: Int) {
            val at = System.currentTimeMillis() + min.coerceIn(1, 180) * 60_000L
            prefs(ctx).edit().putLong("endAt", at).apply()
            schedule(ctx, at)
            TimerWidget.update(ctx)
        }

        private fun schedule(ctx: Context, at: Long) {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val show = PendingIntent.getActivity(
                ctx, 30000, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val fire = pi(ctx, FIRE, 30001)
            try {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), fire)
            } catch (e: SecurityException) {
                try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, fire) } catch (x: Exception) { }
            }
        }

        fun stop(ctx: Context) {
            (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(ctx, FIRE, 30001))
            prefs(ctx).edit().remove("endAt").apply()
            TimerWidget.update(ctx)
        }

        /** Phone restart ke baad */
        fun restore(ctx: Context) {
            val at = endAt(ctx)
            if (at > System.currentTimeMillis()) schedule(ctx, at) else if (at != 0L) stop(ctx)
        }
    }
}
