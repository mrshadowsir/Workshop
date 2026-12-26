package com.tanu.alarm.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.tanu.alarm.MainActivity
import com.tanu.alarm.R
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.AlarmStore
import java.util.Date

/** T50: home screen widget - agla alarm + live countdown */
class NextAlarmWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, manager: AppWidgetManager, ids: IntArray) {
        update(ctx)
    }

    companion object {
        fun update(ctx: Context) {
            try {
                val manager = AppWidgetManager.getInstance(ctx)
                val ids = manager.getAppWidgetIds(ComponentName(ctx, NextAlarmWidget::class.java))
                if (ids.isEmpty()) return
                val all = AlarmStore(ctx).all()
                val now = System.currentTimeMillis()
                val next = all.filter { AlarmScheduler.shouldRing(all, it) }
                    .map { AlarmScheduler.nextTrigger(it, now) }
                    .minOrNull()
                val v = RemoteViews(ctx.packageName, R.layout.widget_next_alarm)
                if (next == null) {
                    v.setTextViewText(R.id.widget_time, "Koi alarm nahi")
                    v.setViewVisibility(R.id.widget_countdown, View.GONE)
                } else {
                    val pattern = if (DateFormat.is24HourFormat(ctx)) "EEE HH:mm" else "EEE h:mm a"
                    v.setTextViewText(R.id.widget_time, DateFormat.format(pattern, Date(next)))
                    v.setViewVisibility(R.id.widget_countdown, View.VISIBLE)
                    v.setChronometerCountDown(R.id.widget_countdown, true)
                    v.setChronometer(R.id.widget_countdown, SystemClock.elapsedRealtime() + (next - now), "%s baaki", true)
                }
                v.setOnClickPendingIntent(
                    R.id.widget_root,
                    PendingIntent.getActivity(
                        ctx, 20000, Intent(ctx, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                manager.updateAppWidget(ids, v)
            } catch (e: Exception) {
            }
        }
    }
}
