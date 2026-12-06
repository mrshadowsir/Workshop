package com.example.datehelper

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Icon
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ServiceState {
    val running = mutableStateOf(false)
}

class FloatingService : Service() {

    companion object {
        const val ACTION_STOP = "com.example.datehelper.STOP"
    }

    private lateinit var wm: WindowManager
    private lateinit var bubble: TextView
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var panel: LinearLayout
    private lateinit var panelParams: WindowManager.LayoutParams
    private lateinit var headerText: TextView
    private lateinit var startBtn: TextView
    private lateinit var prefs: Prefs

    private var timer: CountDownTimer? = null
    private var counting = false
    private var finished = false
    private var menuOpen = false
    private var bubbleAdded = false

    private val d by lazy { resources.displayMetrics.density }
    private fun dp(v: Int) = (v * d).toInt()
    private val screenW get() = resources.displayMetrics.widthPixels

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        startForeground(1, buildNotification())
        ServiceState.running.value = true
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        buildBubble()
        buildPanel()
    }

    // ---------- Bubble ----------
    private fun gradient(c1: String, c2: String, oval: Boolean = false, radiusDp: Int = 0) =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor(c1), Color.parseColor(c2))
        ).apply {
            if (oval) { shape = GradientDrawable.OVAL } else { cornerRadius = dp(radiusDp).toFloat() }
        }

    private fun buildBubble() {
        bubble = TextView(this).apply {
            text = "📅"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            background = gradient("#FF4081", "#7C4DFF", oval = true)
            alpha = 0.92f
        }
        bubbleParams = WindowManager.LayoutParams(
            dp(52), dp(52),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = screenW - dp(52); y = dp(220)
        }
        setupBubbleTouch()
        wm.addView(bubble, bubbleParams)
        bubbleAdded = true
    }

    private fun setupBubbleTouch() {
        var startX = 0; var startY = 0
        var touchX = 0f; var touchY = 0f
        var moved = false

        bubble.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = bubbleParams.x; startY = bubbleParams.y
                    touchX = e.rawX; touchY = e.rawY
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - touchX).toInt()
                    val dy = (e.rawY - touchY).toInt()
                    if (Math.abs(dx) > dp(6) || Math.abs(dy) > dp(6)) {
                        if (!moved) hideMenu()
                        moved = true
                    }
                    if (moved) {
                        bubbleParams.x = startX + dx
                        bubbleParams.y = startY + dy
                        wm.updateViewLayout(bubble, bubbleParams)
                    }
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) snapToEdge() else toggleMenu()
                }
            }
            true
        }
    }

    private fun snapToEdge() {
        val center = bubbleParams.x + dp(26)
        bubbleParams.x = if (center < screenW / 2) 0 else screenW - dp(52)
        wm.updateViewLayout(bubble, bubbleParams)
    }

    // ---------- Side menu ----------
    private fun menuButton(label: String, c1: String, c2: String, onClick: () -> Unit) =
        TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = gradient(c1, c2, radiusDp = 14)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
            setOnClickListener { onClick() }
        }

    private fun buildPanel() {
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F01E1233"))
                cornerRadius = dp(20).toFloat()
            }
            visibility = View.GONE
        }

        headerText = TextView(this).apply {
            setTextColor(Color.parseColor("#FFD54F"))
            textSize = 12f
            gravity = Gravity.CENTER
        }
        panel.addView(headerText)

        startBtn = menuButton("", "#FF4081", "#FF6F00") { startFlow() }
        panel.addView(startBtn)
        panel.addView(menuButton("🔄  Auto-set time ON", "#00BFA5", "#2979FF") { autoOn() })
        panel.addView(menuButton("🕒  Date settings", "#7C4DFF", "#448AFF") {
            hideMenu(); openDateSettings()
        })
        panel.addView(menuButton("❌  Assistant band", "#D50000", "#E91E63") { stopSelf() })

        panelParams = WindowManager.LayoutParams(
            dp(200),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }

        panel.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_OUTSIDE) hideMenu()
            false
        }
    }

    private fun toggleMenu() = if (menuOpen) hideMenu() else showMenu()

    private fun showMenu() {
        headerText.text = if (finished) "⏰ Timer khatam!\nAuto-set ON dabao" else "Aaj → +${prefs.days} din\n${targetDateText()}"
        startBtn.text = if (counting) "⏳  Timer chal raha hai" else "▶  Date +${prefs.days} (${prefs.seconds}s)"

        val bubbleOnLeft = bubbleParams.x + dp(26) < screenW / 2
        panelParams.x = if (bubbleOnLeft) bubbleParams.x + dp(56) else bubbleParams.x - dp(200) - dp(4)
        panelParams.y = bubbleParams.y

        if (!menuOpen) {
            panel.visibility = View.VISIBLE
            wm.addView(panel, panelParams)
            menuOpen = true
        } else wm.updateViewLayout(panel, panelParams)
    }

    private fun hideMenu() {
        if (menuOpen) {
            wm.removeView(panel)
            menuOpen = false
        }
    }

    // ---------- Actions ----------
    private fun targetDateText(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, prefs.days)
        return SimpleDateFormat("d MMM yyyy, EEEE", Locale.getDefault()).format(cal.time)
    }

    private fun startFlow() {
        hideMenu()
        if (counting) return
        counting = true
        prefs.uses = prefs.uses + 1

        Toast.makeText(
            this,
            "1) Auto-set time OFF karo\n2) Date set karo: ${targetDateText()}",
            Toast.LENGTH_LONG
        ).show()
        openDateSettings()

        bubble.background = gradient("#FF6F00", "#FFC107", oval = true)
        timer?.cancel()
        timer = object : CountDownTimer(prefs.seconds * 1000L, 1000L) {
            override fun onTick(ms: Long) {
                bubble.text = ((ms / 1000) + 1).toString()
            }

            override fun onFinish() {
                counting = false
                finished = true
                bubble.text = "🔄"
                bubble.background = gradient("#00BFA5", "#2979FF", oval = true)
            }
        }.start()
    }

    private fun autoOn() {
        hideMenu()
        timer?.cancel()
        resetBubble()
        Toast.makeText(this, "Auto-set time ON karo", Toast.LENGTH_LONG).show()
        openDateSettings()
    }

    private fun resetBubble() {
        counting = false
        finished = false
        bubble.text = "📅"
        bubble.background = gradient("#FF4081", "#7C4DFF", oval = true)
    }

    private fun openDateSettings() {
        startActivity(Intent(Settings.ACTION_DATE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun buildNotification(): Notification {
        val channelId = "date_helper"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channelId, "Date Helper", NotificationManager.IMPORTANCE_LOW)
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, FloatingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, channelId)
            .setContentTitle("Date Helper assistant chalu hai")
            .setContentText("Bubble tap karo menu ke liye")
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .addAction(Notification.Action.Builder(
                Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                "Band karo", stop
            ).build())
            .build()
    }

    override fun onDestroy() {
        timer?.cancel()
        hideMenu()
        if (bubbleAdded) wm.removeView(bubble)
        ServiceState.running.value = false
        super.onDestroy()
    }
}
