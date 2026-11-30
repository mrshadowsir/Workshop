package com.tanu.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import com.tanu.alarm.alarm.AlarmScheduler
import com.tanu.alarm.data.AlarmStore
import com.tanu.alarm.data.SettingsStore
import com.tanu.alarm.ui.AppRoot
import com.tanu.alarm.ui.Hx

class MainActivity : ComponentActivity() {
    private val resumeTick = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Hx.enabled = SettingsStore(this).haptics
        // Default: 7:00 AM roz (sab din) alarm, pehli baar. Phir sab alarms schedule.
        AlarmStore(this).seedDefault(this)
        AlarmScheduler.rescheduleAll(this)
        enableEdgeToEdge()
        setContent { AppRoot(resumeTick.intValue) { resumeTick.intValue++ } }
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }
}
