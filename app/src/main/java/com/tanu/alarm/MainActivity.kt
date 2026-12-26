package com.tanu.alarm

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.AlarmStore
import com.tanu.alarm.data.SettingsStore
import com.tanu.alarm.ui.AppRoot
import com.tanu.alarm.ui.Hx
import java.io.File

class MainActivity : ComponentActivity() {
    private val resumeTick = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Alarm baj raha hai to pehle quest screen, app baad me
        if (openQuestIfRinging()) return

        // Pichli baar crash hua tha? Error dikhao (copy karke bhej sakte ho)
        val crash = File(filesDir, "crash.txt")
        if (crash.exists()) {
            showCrash(crash)
            return
        }

        try {
            val ss = SettingsStore(this)
            ss.ensureHapticsOn()
            ss.ensureNewLook()
            Hx.enabled = ss.haptics
            com.tanu.alarm.ui.SciFx.on = ss.scifi
            // Default: 7:00 AM roz (sab din) alarm, pehli baar. Phir sab alarms schedule.
            AlarmStore(this).ensureDefaults()
            AlarmScheduler.rescheduleAll(this)
        } catch (e: Exception) {
            File(filesDir, "crash.txt").writeText(android.util.Log.getStackTraceString(e).take(7000))
            recreate()
            return
        }
        enableEdgeToEdge()
        setContent { AppRoot(resumeTick.intValue) { resumeTick.intValue++ } }
    }

    private fun openQuestIfRinging(): Boolean {
        if (!com.tanu.alarm.alarm.RingService.ringing) return false
        try {
            startActivity(
                Intent(this, com.tanu.alarm.alarm.AlarmActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        } catch (e: Exception) { return false }
        finish()
        return true
    }

    private fun showCrash(f: File) {
        val text = try { f.readText() } catch (e: Exception) { "crash file padh nahi paya" }
        val tv = TextView(this).apply {
            this.text = text
            textSize = 11f
            setTextIsSelectable(true)
            setPadding(24, 24, 24, 24)
        }
        val copy = Button(this).apply {
            this.text = "Error copy karo"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("crash", text))
                Toast.makeText(this@MainActivity, "Copy ho gaya", Toast.LENGTH_SHORT).show()
            }
        }
        val retry = Button(this).apply {
            this.text = "Dobara try karo"
            setOnClickListener { f.delete(); recreate() }
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 80, 24, 24)
            addView(copy)
            addView(retry)
            addView(
                ScrollView(this@MainActivity).apply { addView(tv) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            )
        }
        setContentView(col)
    }

    override fun onResume() {
        super.onResume()
        if (openQuestIfRinging()) return
        resumeTick.intValue++
        Praise.sayIfPending(this)
    }
}
