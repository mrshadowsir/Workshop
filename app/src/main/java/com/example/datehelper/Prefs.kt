package com.example.datehelper

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("date_helper", Context.MODE_PRIVATE)

    var days: Int
        get() = sp.getInt("days", 1)
        set(v) = sp.edit().putInt("days", v).apply()

    var seconds: Int
        get() = sp.getInt("seconds", 10)
        set(v) = sp.edit().putInt("seconds", v).apply()

    var vibrate: Boolean
        get() = sp.getBoolean("vibrate", true)
        set(v) = sp.edit().putBoolean("vibrate", v).apply()

    var uses: Int
        get() = sp.getInt("uses", 0)
        set(v) = sp.edit().putInt("uses", v).apply()
}
