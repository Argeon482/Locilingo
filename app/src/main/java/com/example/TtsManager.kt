package com.example

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

class TtsManager(
    context: Context,
    private val onStateChanged: (isReady: Boolean, isSpeaking: Boolean, errorMessage: String?) -> Unit
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var lastError: String? = null

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
            isReady = false
            lastError = "Speech engine unavailable"
            onStateChanged(false, false, lastError)
            return
        }

        val preferredLocales = listOf(
            Locale("es", "MX"),
            Locale("es", "ES"),
            Locale("es")
        )

        var selected = false
        for (locale in preferredLocales) {
            val result = engine.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                selected = true
                break
            }
        }

        engine.setSpeechRate(0.92f)
        engine.setPitch(1.0f)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onStateChanged(isReady, true, lastError)
            }

            override fun onDone(utteranceId: String?) {
                onStateChanged(isReady, false, lastError)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onStateChanged(isReady, false, "Could not play Spanish audio")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onStateChanged(isReady, false, "Could not play Spanish audio")
            }
        })

        isReady = true
        lastError = if (selected) null else "Spanish voice not installed; using default voice"
        onStateChanged(isReady, false, lastError)
    }

    fun speak(text: String) {
        val engine = tts
        if (!isReady || engine == null) {
            onStateChanged(false, false, "Speech engine not ready")
            return
        }
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        onStateChanged(isReady, false, lastError)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
