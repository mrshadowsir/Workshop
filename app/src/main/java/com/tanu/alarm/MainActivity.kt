package com.tanu.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import com.tanu.alarm.ui.AppRoot

class MainActivity : ComponentActivity() {
    private val resumeTick = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppRoot(resumeTick.intValue) { resumeTick.intValue++ } }
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }
}
