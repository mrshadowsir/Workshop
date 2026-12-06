package com.example.datehelper

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import java.util.Calendar

object Automation {
    enum class Task { DATE_FORWARD, AUTO_ON }

    val connected = mutableStateOf(false)

    var task: Task? = null
    var target: Calendar = Calendar.getInstance()
    var callback: ((Boolean) -> Unit)? = null

    /** false = Accessibility service chalu nahi hai */
    fun start(ctx: Context, t: Task, days: Int, cb: (Boolean) -> Unit): Boolean {
        val svc = DateAutomationService.instance ?: return false
        if (task != null) return true
        task = t
        target = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
        callback = cb
        ctx.startActivity(Intent(Settings.ACTION_DATE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        svc.begin()
        return true
    }

    fun finish(ok: Boolean) {
        val cb = callback
        task = null
        callback = null
        cb?.invoke(ok)
    }

    fun cancel() {
        task = null
        callback = null
    }
}
