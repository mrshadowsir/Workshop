package com.tanu.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tanu.alarm.data.AlarmStore

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getIntExtra("id", -1)
        val store = AlarmStore(ctx)
        val all = store.all()
        val a = all.firstOrNull { it.id == id }
        if (a == null) { AlarmScheduler.cancel(ctx, id); return }
        // Main 7 OFF => 7 nahi bajega. Backup 8 => sirf tab jab main 7 OFF ho.
        if (!AlarmScheduler.shouldRing(all, a)) {
            AlarmScheduler.cancel(ctx, a.id)
            return
        }
        if (a.days.isEmpty()) store.save(a.copy(enabled = false)) else AlarmScheduler.schedule(ctx, a)
        com.tanu.alarm.widget.NextAlarmWidget.update(ctx)
        ContextCompat.startForegroundService(
            ctx, Intent(ctx, RingService::class.java).putExtra("id", id)
        )
        // T47: backup baj gaya => 7:00 agle din ke liye wapas ON (1 min early fire bhi chalega)
        if (a.lock == 2) AlarmScheduler.rescheduleAll(ctx, grace = -60_000L)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        AlarmScheduler.rescheduleAll(ctx)
        com.tanu.alarm.timer.TimerReceiver.restore(ctx)
    }
}
