package com.tanu.alarm

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/** T54: WhatsApp par Good Morning, wapas aane par app "Good Girl" bole */
object Praise {
    private const val NUMBER = "918604880166"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("tanu_praise", Context.MODE_PRIVATE)

    fun openWhatsApp(ctx: Context): Boolean {
        val uri = Uri.parse("https://wa.me/$NUMBER?text=" + Uri.encode("Good Morning 💗"))
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b", null)) {
            try {
                prefs(ctx).edit().putLong("at", System.currentTimeMillis()).apply()
                ctx.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage(pkg))
                return true
            } catch (e: Exception) { }
        }
        prefs(ctx).edit().remove("at").apply()
        Toast.makeText(ctx, "WhatsApp nahi khula", Toast.LENGTH_LONG).show()
        return false
    }

    /** WhatsApp se wapas aaye? To ek baar praise karo. */
    fun sayIfPending(ctx: Context): Boolean {
        val at = prefs(ctx).getLong("at", 0L)
        if (at == 0L) return false
        prefs(ctx).edit().remove("at").apply()
        if (System.currentTimeMillis() - at > 30 * 60_000L) return false
        val app = ctx.applicationContext
        Toast.makeText(app, "Good Girl 💗", Toast.LENGTH_LONG).show()
        var tts: TextToSpeech? = null
        tts = TextToSpeech(app) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.speak("Good girl", TextToSpeech.QUEUE_FLUSH, null, "praise")
            }
        }
        Handler(Looper.getMainLooper()).postDelayed({ tts?.shutdown() }, 6000)
        return true
    }
}
