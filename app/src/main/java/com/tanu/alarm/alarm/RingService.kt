package com.tanu.alarm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.tanu.alarm.data.AlarmStore
import com.tanu.alarm.tone.TonePlayer

class RingService : Service() {

    companion object {
        const val CHANNEL = "tanu_alarm"
        const val NOTIF_ID = 4242
        @Volatile
        var ringing = false

        /** Abhi timer baj raha hai (alarm nahi) */
        @Volatile
        var timerMode = false

        /** AlarmActivity abhi screen par dikh rahi hai? */
        @Volatile
        var uiVisible = false

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, RingService::class.java))
        }
    }

    private var player: TonePlayer? = null
    private var wl: PowerManager.WakeLock? = null
    private var savedFilter = -1
    private val handler = Handler(Looper.getMainLooper())
    private var notif: android.app.Notification? = null

    private fun repost() {
        try {
            notif?.let { (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, it) }
        } catch (e: Exception) { }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isTimer = intent?.getBooleanExtra("timer", false) == true
        if (ringing) {
            // Notification swipe/dismiss hui to turant wapas laga do
            if (intent?.action == "repost") {
                repost()
                return START_NOT_STICKY
            }
            // Timer bajte waqt asli alarm aaye to alarm (quest wala) le le
            if (!timerMode || isTimer) return START_NOT_STICKY
            cleanup()
        }
        ringing = true
        timerMode = isTimer
        val id = intent?.getIntExtra("id", -1) ?: -1
        val label = AlarmStore(this).get(id)?.label ?: ""

        createChannel()
        val open = Intent(this, AlarmActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("label", label)
        val pi = PendingIntent.getActivity(
            this, 1, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (isTimer) "Timer khatam ⏳" else "Good Morning Tanvi 💗")
            .setContentText(if (isTimer) "Band karne ke liye yahan dabao" else if (label.isBlank()) "Band karne ke liye pehle quest solve karo 👉 yahan dabao" else "$label • quest solve karo 👉")
            .addAction(android.R.drawable.ic_menu_edit, if (isTimer) "Timer band karo" else "Quest solve karo", pi)
            .setAutoCancel(false)
            .setDeleteIntent(
                PendingIntent.getService(
                    this, 2, Intent(this, RingService::class.java).setAction("repost"),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .build()
        notif = n
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIF_ID, n)
        }

        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tanu:ring")
            wl?.acquire() // T53: jab tak user band na kare; cleanup() me release
        } catch (e: Exception) { }

        // DND "Total silence" ho to (permission mili ho tab) temporarily alarms allow
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                savedFilter = nm.currentInterruptionFilter
                if (savedFilter == NotificationManager.INTERRUPTION_FILTER_NONE) {
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
                } else savedFilter = -1
            }
        } catch (e: Exception) { }

        // T48: ringing ke dauran alarm volume hamesha full (button se kam kare to bhi wapas full)
        val volumeGuard = object : Runnable {
            override fun run() {
                if (!ringing) return
                forceFullVolume()
                handler.postDelayed(this, 500)
            }
        }
        volumeGuard.run()

        // Vibration (alarm usage => silent mode me bhi)
        try {
            @Suppress("DEPRECATION")
            val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            @Suppress("DEPRECATION")
            v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 350, 120, 350, 900), 0), attrs)
        } catch (e: Exception) { }

        player = TonePlayer(this).also { it.start(false, voice = !isTimer) }

        // Screen open karne ki koshish (full-screen intent fail ho to)
        try { startActivity(open) } catch (e: Exception) { }

        // Jab tak quest solve nahi: agar screen par nahi hai to har 8 sec me wapas lane ki koshish
        var tick = 0
        val retry = object : Runnable {
            override fun run() {
                if (!ringing) return
                tick++
                // Har 2 sec: notification gayab ho gayi to wapas
                try {
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (nm.activeNotifications.none { it.id == NOTIF_ID }) repost()
                } catch (e: Exception) { }
                // Har 8 sec: screen par nahi hai to quest screen wapas
                if (tick % 4 == 0 && !uiVisible) { try { startActivity(open) } catch (e: Exception) { } }
                handler.postDelayed(this, 2000)
            }
        }
        handler.postDelayed(retry, 2000)

        // T53: auto-band nahi. System service ko kill kare to dobara shuru ho
        return START_REDELIVER_INTENT
    }

    private fun forceFullVolume() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            if (am.getStreamVolume(AudioManager.STREAM_ALARM) < max) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, max, 0)
            }
        } catch (e: Exception) { }
    }

    private fun createChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel(CHANNEL, "ST Alarm", NotificationManager.IMPORTANCE_HIGH)
        ch.setSound(null, null)
        ch.enableVibration(false)
        ch.lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        nm.createNotificationChannel(ch)
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun cleanup() {
        ringing = false
        uiVisible = false
        handler.removeCallbacksAndMessages(null)
        player?.stop(); player = null
        try {
            @Suppress("DEPRECATION")
            (getSystemService(Context.VIBRATOR_SERVICE) as Vibrator).cancel()
        } catch (e: Exception) { }
        try { wl?.let { if (it.isHeld) it.release() } } catch (e: Exception) { }
        try {
            if (savedFilter != -1) {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.setInterruptionFilter(savedFilter)
            }
        } catch (e: Exception) { }
        savedFilter = -1
    }
}
