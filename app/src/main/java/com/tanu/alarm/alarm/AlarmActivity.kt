package com.tanu.alarm.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import com.tanu.alarm.data.SettingsStore
import com.tanu.alarm.ui.AlarmRingScreen
import com.tanu.alarm.ui.Hx
import com.tanu.alarm.ui.Messages
import com.tanu.alarm.ui.Quests
import com.tanu.alarm.ui.TanuTheme

class AlarmActivity : ComponentActivity() {
    private var showingTimer = false
    private var openedWhatsApp = false

    override fun onResume() {
        super.onResume()
        if (openedWhatsApp && !RingService.ringing && com.tanu.alarm.Praise.sayIfPending(this)) {
            window.decorView.postDelayed({ finishAndRemoveTask() }, 3000)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (openedWhatsApp || showingTimer != RingService.timerMode) recreate()
    }

    override fun onStart() {
        super.onStart()
        RingService.uiVisible = true
    }

    override fun onStop() {
        RingService.uiVisible = false
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (!RingService.ringing) {
            finishAndRemoveTask()
            return
        }
        enableEdgeToEdge()
        showingTimer = RingService.timerMode
        if (showingTimer) {
            setContent {
                com.tanu.alarm.ui.TimerDoneScreen {
                    RingService.stop(this)
                    finishAndRemoveTask()
                }
            }
            return
        }
        val st = SettingsStore(this)
        Hx.enabled = st.haptics
        com.tanu.alarm.ui.SciFx.on = st.scifi
        val base = Quests.pick(st, st.questCount)
        // Roz sirf ek Morning Quest (pehle alarm par); solve ho gaya to din me dobara nahi
        val picks = if (st.dailyPending()) listOf("daily") + base else base
        val pool = Quests.enabledPool(st)
        val label = intent.getStringExtra("label") ?: ""
        val notes = st.notes()
        val sweet = if (notes.isNotEmpty() && (0..1).random() == 0) "💌 " + notes.random() else Messages.sweet.random()

        setContent {
            val dark = when (st.dark) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            TanuTheme(st.theme, dark) {
                val msg = remember { sweet }
                AlarmRingScreen(
                    label = label,
                    sweetMessage = msg,
                    picks = picks,
                    swapPool = pool,
                    onSolvedAll = {
                        st.recordWake()
                        st.questsDone = st.questsDone + picks.size
                        if ("daily" in picks) st.dailyDone = java.time.LocalDate.now().toString()
                    },
                    onSongOff = { RingService.stop(this) },
                    onInstagram = {
                        openedWhatsApp = com.tanu.alarm.Praise.openWhatsApp(this)
                        if (!openedWhatsApp) finishAndRemoveTask()
                    },
                    onSkip = { finishAndRemoveTask() }
                )
            }
        }
    }
}
