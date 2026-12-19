package com.kedharsairam.lexkraft.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * On-device TextToSpeech for the target language.
 *
 * No permission is involved: playback of a synthetic voice is not a privileged
 * action. Whatever comes out is a synthesised voice and the UI labels it as
 * such, no human recording is shipped with the app.
 */
class Speaker(
    context: Context,
    private val bcp47: String,
    initialRate: Float = 1.0f,
    private val initialVoiceName: String? = null,
) {
    enum class Status { Initialising, Ready, Unavailable }

    var status by mutableStateOf(Status.Initialising)
        private set

    /** Installed voices for this language, populated once the engine is ready. */
    var voices by mutableStateOf<List<Voice>>(emptyList())
        private set

    /** Speech rate multiplier (0.5x-1.5x), applied to the engine immediately. */
    var rate by mutableFloatStateOf(initialRate.coerceIn(0.5f, 1.5f))
        private set

    var selectedVoiceName by mutableStateOf(initialVoiceName)
        private set

    private var tts: TextToSpeech? = null
    private val pending = ArrayDeque<Pair<String, Boolean>>()

    init {
        tts = TextToSpeech(context.applicationContext) { code -> onInit(code) }
    }

    private fun onInit(code: Int) {
        val engine = tts ?: return
        if (code != TextToSpeech.SUCCESS) {
            status = Status.Unavailable
            return
        }
        val result = engine.setLanguage(Locale.forLanguageTag(bcp47))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            status = Status.Unavailable
            return
        }
        // A language that resolves can still have no installed voice data (the
        // engine returns LANG_AVAILABLE with no default voice). Treat a default
        // voice that cannot be resolved as unavailable rather than silently mute.
        val voice = engine.defaultVoice
        if (voice == null && engine.voices?.isNotEmpty() == true) {
            status = Status.Unavailable
            return
        }
        val lang = Locale.forLanguageTag(bcp47).language
        voices = engine.voices?.filter { it.locale.language == lang }?.sortedBy { it.name } ?: emptyList()
        engine.setSpeechRate(rate)
        val wanted = voices.firstOrNull { it.name == initialVoiceName }
        if (wanted != null) {
            engine.voice = wanted
            selectedVoiceName = wanted.name
        } else {
            val defName = engine.defaultVoice?.name
            selectedVoiceName = voices.firstOrNull { it.name == defName }?.name ?: voices.firstOrNull()?.name
        }
        status = Status.Ready
        while (pending.isNotEmpty()) {
            val (text, queue) = pending.removeFirst()
            engine.speak(cleanSpeech(text), if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH, null, "lexkraft")
        }
    }

    fun applyRate(newRate: Float) {
        rate = newRate.coerceIn(0.5f, 1.5f)
        tts?.setSpeechRate(rate)
    }

    fun setVoiceByName(name: String) {
        val voice = voices.firstOrNull { it.name == name } ?: return
        tts?.voice = voice
        selectedVoiceName = voice.name
    }

    fun speak(text: String, queue: Boolean = false) {
        val engine = tts ?: return
        when (status) {
            Status.Ready -> engine.speak(
                cleanSpeech(text),
                if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH,
                null,
                "lexkraft",
            )
            Status.Initialising -> pending.addLast(text to queue)
            Status.Unavailable -> Unit
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        pending.clear()
        tts?.stop()
        tts?.shutdown()
        tts = null
        status = Status.Unavailable
    }

    companion object {
        /** Strip the inline markdown the authored content carries. */
        fun cleanSpeech(text: String): String = text
            .replace("**", "")
            .replace("`", "")
            .replace("*", "")
            .replace("→", " ")
            .replace("·", ",")
            .replace("\u2013", "-")
            .replace("\u2014", "-")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
