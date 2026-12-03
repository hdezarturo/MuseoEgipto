package com.museo.egipto.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Narración y audiodescripción mediante el motor TextToSpeech del sistema (español de México
 * con respaldo a español genérico). Expone qué contenido se está leyendo para que la interfaz
 * muestre "Detener" en el botón correcto.
 */
class AudioDescriber(context: Context) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context.applicationContext, this)
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    /** Clave del contenido que se está leyendo, o null si no se lee nada. */
    private val _speakingKey = MutableStateFlow<String?>(null)
    val speakingKey: StateFlow<String?> = _speakingKey.asStateFlow()

    private var pending: Pair<String, String>? = null
    var speechRate: Float = 1f

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val result = tts.setLanguage(Locale.forLanguageTag("es-MX"))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.forLanguageTag("es"))
        }
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _speakingKey.value = utteranceId?.substringBefore('#')
            }

            override fun onDone(utteranceId: String?) {
                if (_speakingKey.value == utteranceId?.substringBefore('#')) _speakingKey.value = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _speakingKey.value = null
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                if (_speakingKey.value == utteranceId?.substringBefore('#')) _speakingKey.value = null
            }
        })
        _ready.value = true
        pending?.let { (key, text) -> speak(key, text) }
        pending = null
    }

    /** Lee [text]. Si ya se está leyendo la misma clave, la detiene (botón de alternancia). */
    fun toggle(key: String, text: String) {
        if (_speakingKey.value == key) stop() else speak(key, text)
    }

    fun speak(key: String, text: String) {
        if (!_ready.value) {
            pending = key to text
            _speakingKey.value = key
            return
        }
        tts.setSpeechRate(speechRate)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "$key#${System.nanoTime()}")
        _speakingKey.value = key
    }

    fun stop() {
        pending = null
        tts.stop()
        _speakingKey.value = null
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
