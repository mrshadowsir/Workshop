package com.tanu.alarm.timer

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.tanu.alarm.R

class TimerWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, manager: AppWidgetManager, ids: IntArray) {
        update(ctx)
    }

    companion object {
        fun update(ctx: Context) {
            try {
                val manager = AppWidgetManager.getInstance(ctx)
                val ids = manager.getAppWidgetIds(ComponentName(ctx, TimerWidget::class.java))
                if (ids.isEmpty()) return
                val left = TimerReceiver.endAt(ctx) - System.currentTimeMillis()
                val on = left > 0
                val v = RemoteViews(ctx.packageName, R.layout.widget_timer)
                v.setViewVisibility(R.id.timer_presets, if (on) View.GONE else View.VISIBLE)
                v.setViewVisibility(R.id.timer_count, if (on) View.VISIBLE else View.GONE)
                v.setViewVisibility(R.id.timer_stop, if (on) View.VISIBLE else View.GONE)
                v.setChronometerCountDown(R.id.timer_count, true)
                v.setChronometer(R.id.timer_count, SystemClock.elapsedRealtime() + left, null, on)
                val buttons = listOf(R.id.timer_5 to 5, R.id.timer_10 to 10, R.id.timer_30 to 30)
                for ((view, min) in buttons) {
                    v.setOnClickPendingIntent(view, TimerReceiver.pi(ctx, TimerReceiver.START, 30010 + min, min))
                }
                v.setOnClickPendingIntent(R.id.timer_stop, TimerReceiver.pi(ctx, TimerReceiver.STOP, 30002))
                manager.updateAppWidget(ids, v)
            } catch (e: Exception) {
            }
        }
    }
}
