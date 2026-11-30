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
        val a = store.get(id) ?: return
        if (!a.enabled) return
        if (a.days.isEmpty()) store.save(a.copy(enabled = false)) else AlarmScheduler.schedule(ctx, a)
        ContextCompat.startForegroundService(
            ctx, Intent(ctx, RingService::class.java).putExtra("id", id)
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        AlarmScheduler.rescheduleAll(ctx)
    }
}
