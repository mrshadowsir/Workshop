package com.tanu.alarm

import android.app.Application
import android.util.Log
import java.io.File

/** Crash hone par stack trace file me likhta hai; agli baar app kholne par screen par dikhta hai. */
class TanuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                File(filesDir, "crash.txt").writeText(Log.getStackTraceString(e).take(7000))
            } catch (x: Throwable) { }
            prev?.uncaughtException(t, e)
        }
    }
}
