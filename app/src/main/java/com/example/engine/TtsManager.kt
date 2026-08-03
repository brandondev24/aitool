package com.example.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    var currentLocale: Locale = Locale.US
    var pitch: Float = 1.0f
        set(value) {
            field = value
            tts?.setPitch(value)
        }
    var speechRate: Float = 1.0f
        set(value) {
            field = value
            tts?.setSpeechRate(value)
        }
    var autoSpeakEnabled: Boolean = true

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = currentLocale
            tts?.setPitch(pitch)
            tts?.setSpeechRate(speechRate)
            isInitialized = true
        }
    }

    fun setLanguagePack(localeCode: String): String {
        val locale = when (localeCode.lowercase()) {
            "es", "es_es" -> Locale("es", "ES")
            "fr", "fr_fr" -> Locale.FRANCE
            "de", "de_de" -> Locale.GERMANY
            "ja", "ja_jp" -> Locale.JAPAN
            "zh", "zh_cn" -> Locale.CHINA
            "pt", "pt_br" -> Locale("pt", "BR")
            else -> Locale.US
        }
        currentLocale = locale
        val result = tts?.setLanguage(locale)
        return if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            "Voice pack for $localeCode requested (Defaulting to English)."
        } else {
            "Language voice pack set to ${locale.displayName}."
        }
    }

    fun speak(text: String) {
        if (!isInitialized || !autoSpeakEnabled) return
        val cleanText = text.replace(Regex("```[\\s\\S]*?```"), "Code block generated.")
            .replace(Regex("[#*`_]"), "")
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "JARVIS_TTS_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
