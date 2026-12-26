package com.tanu.alarm.tone

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.tanu.alarm.data.SettingsStore
import java.util.Locale

/**
 * Tone logic: custom file > res/raw/tanvi_wakeup > default alarm tune + Tanvi voice (TTS).
 * Sab kuch STREAM_ALARM par, taaki silent/vibrate me bhi baje.
 */
class TonePlayer(private val ctx: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var mp: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var running = false
    private var ducked = false
    private var baseVol = 1f
    private var phrase = PHRASE_EN

    companion object {
        const val PHRASE_HI = "गुड मॉर्निंग तनवी, उठ जाओ, सुबह हो गई"
        const val PHRASE_EN = "Good morning Tanvi. Wake up. It is morning!"

        @Volatile
        private var active: TonePlayer? = null

        @Volatile
        private var hushUntil = 0L

        /** Assistant bole to tune thodi der dheemi (phone volume full hi rehta hai) */
        fun hush(ms: Long) {
            hushUntil = System.currentTimeMillis() + ms
            val p = active ?: return
            p.handler.post { p.applyVol() }
            p.handler.postDelayed({ p.applyVol() }, ms + 100)
        }
    }

    fun start(gentle: Boolean, voice: Boolean = true) {
        if (running) return
        running = true
        active = this
        val st = SettingsStore(ctx)
        var fileSource = false
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val player = MediaPlayer()
        try {
            player.setAudioAttributes(attrs)
            var ok = false
            val custom = st.toneUri
            if (custom.isNotBlank()) {
                try {
                    player.setDataSource(ctx, Uri.parse(custom)); ok = true; fileSource = true
                } catch (e: Exception) {
                    player.reset(); player.setAudioAttributes(attrs)
                }
            }
            if (!ok) {
                val rawId = ctx.resources.getIdentifier("tanvi_wakeup", "raw", ctx.packageName)
                if (rawId != 0) {
                    try {
                        ctx.resources.openRawResourceFd(rawId).use {
                            player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                        }
                        ok = true; fileSource = true
                    } catch (e: Exception) {
                        player.reset(); player.setAudioAttributes(attrs)
                    }
                }
            }
            if (!ok) {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                player.setDataSource(ctx, uri)
            }
            player.isLooping = true
            player.prepare()
            baseVol = if (gentle) 0.15f else 1f
            player.setVolume(baseVol, baseVol)
            player.start()
            mp = player
            if (gentle) ramp()
        } catch (e: Exception) {
            try { player.release() } catch (e2: Exception) { }
            mp = null
        }
        if (voice && !fileSource && st.voice) initTts()
    }

    private fun applyVol() {
        val v = if (ducked || System.currentTimeMillis() < hushUntil) minOf(baseVol, 0.2f) else baseVol
        try { mp?.setVolume(v, v) } catch (e: Exception) { }
    }

    private fun ramp() {
        handler.postDelayed({
            if (!running) return@postDelayed
            if (baseVol < 1f) {
                baseVol = minOf(1f, baseVol + 0.05f)
                applyVol()
                ramp()
            }
        }, 2000)
    }

    private fun initTts() {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            val t = tts
            if (t == null || status != TextToSpeech.SUCCESS || !running) {
                try { t?.shutdown() } catch (e: Exception) { }
                return@TextToSpeech
            }
            val hi = t.setLanguage(Locale("hi", "IN"))
            phrase = if (hi >= TextToSpeech.LANG_AVAILABLE) PHRASE_HI else {
                t.setLanguage(Locale.US); PHRASE_EN
            }
            t.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    handler.post { ducked = true; applyVol() }
                }

                override fun onDone(utteranceId: String?) {
                    handler.post { ducked = false; applyVol(); scheduleSpeak(5000) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handler.post { ducked = false; applyVol(); scheduleSpeak(5000) }
                }
            })
            ttsReady = true
            scheduleSpeak(600)
        }
    }

    private fun scheduleSpeak(delay: Long) {
        if (!running) return
        handler.postDelayed({ speakNow() }, delay)
    }

    private fun speakNow() {
        if (!running || !ttsReady) return
        if (System.currentTimeMillis() < hushUntil) { scheduleSpeak(3000); return }
        val b = Bundle()
        b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
        tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, b, "tanu")
    }

    fun stop() {
        running = false
        if (active === this) active = null
        handler.removeCallbacksAndMessages(null)
        try { mp?.stop() } catch (e: Exception) { }
        try { mp?.release() } catch (e: Exception) { }
        mp = null
        try { tts?.stop(); tts?.shutdown() } catch (e: Exception) { }
        tts = null
        ttsReady = false
        ducked = false
    }
}
