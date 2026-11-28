package com.tamarin.app.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * مشغّل الأصوات والنطق.
 * قيمة arabicAvailable: null أثناء التهيئة، true عند توفر النطق العربي، false إن لم يتوفر.
 */
object AudioPlayer {

    private const val TONE_VOLUME = 80

    private var tts: TextToSpeech? = null
    private var tones: ToneGenerator? = null

    private val _arabicAvailable = MutableStateFlow<Boolean?>(null)
    val arabicAvailable: StateFlow<Boolean?> = _arabicAvailable.asStateFlow()

    fun init(context: Context) {
        if (tts != null) return
        tones = runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, TONE_VOLUME) }.getOrNull()
        tts = TextToSpeech(context.applicationContext) { status ->
            _arabicAvailable.value = status == TextToSpeech.SUCCESS && isArabicSupported(tts)
        }
    }

    private fun isArabicSupported(engine: TextToSpeech?): Boolean {
        if (engine == null) return false
        val result = engine.setLanguage(Locale.forLanguageTag("ar"))
        return result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
    }

    fun speak(text: String) {
        if (_arabicAvailable.value != true) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun playStart() = playTone(ToneGenerator.TONE_PROP_BEEP2, 300)

    fun playRest() = playTone(ToneGenerator.TONE_PROP_ACK, 300)

    fun playFinish() = playTone(ToneGenerator.TONE_PROP_PROMPT, 800)

    private fun playTone(type: Int, durationMillis: Int) {
        runCatching { tones?.startTone(type, durationMillis) }
    }
}
