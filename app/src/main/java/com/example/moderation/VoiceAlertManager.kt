package com.example.moderation

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume

class VoiceAlertManager(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeech: String? = null

    private fun ensureInitialized(onReady: (() -> Unit)? = null) {
        if (tts != null && isReady) {
            onReady?.invoke()
            return
        }
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val arabicMa = Locale("ar", "MA")
                    val arabicAny = Locale("ar")
                    val langResult = engine.setLanguage(arabicMa)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                        langResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        val fallback = engine.setLanguage(arabicAny)
                        if (fallback == TextToSpeech.LANG_MISSING_DATA ||
                            fallback == TextToSpeech.LANG_NOT_SUPPORTED
                        ) {
                            engine.setLanguage(Locale.getDefault())
                        }
                    }
                    engine.setSpeechRate(0.95f)
                    isReady = true
                    pendingSpeech?.let {
                        pendingSpeech = null
                        engine.speak(it, TextToSpeech.QUEUE_FLUSH, null, "alert_${System.currentTimeMillis()}")
                    }
                    onReady?.invoke()
                }
            }
        }
    }

    fun buildArabicAlertSummary(
        username: String,
        serverName: String,
        channelName: String
    ): String {
        val cleanUser = username.removePrefix("@")
        return "تنبيه من نظام الحماية في Imad Chat. المستخدم $cleanUser أرسل رسالة مخالفة في غرفة $channelName داخل سيرفر $serverName."
    }

    fun speak(text: String) {
        ensureInitialized {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alert_${System.currentTimeMillis()}")
        }
        if (!isReady) {
            pendingSpeech = text
        }
    }

    suspend fun synthesizeToWav(reportId: String, text: String): File? {
        val dir = File(context.cacheDir, "voice_alerts").apply { mkdirs() }
        val outputFile = File(dir, "alert_${reportId}.wav")

        ensureInitialized()
        if (!isReady) {
            return null
        }

        return suspendCancellableCoroutine { cont ->
            val engine = tts
            if (engine == null) {
                cont.resume(null)
                return@suspendCancellableCoroutine
            }
            val utteranceId = "synth_$reportId"
            val params = Bundle()
            engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    if (id == utteranceId && cont.isActive) {
                        cont.resume(if (outputFile.exists() && outputFile.length() > 0L) outputFile else null)
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    if (id == utteranceId && cont.isActive) cont.resume(null)
                }
            })
            val result = engine.synthesizeToFile(text, params, outputFile, utteranceId)
            if (result != TextToSpeech.SUCCESS && cont.isActive) {
                cont.resume(null)
            }
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isReady = false
    }
}
