package com.kedharsairam.lexkraft.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** One recurring story role that can carry its own voice. */
data class CastRole(val key: String, val display: String, val sample: String)

/** The recurring voices of the German story. Keys match [Speaker.castKey]. */
val MAIN_CAST: List<CastRole> = listOf(
    CastRole("You", "You, the protagonist", "Guten Tag. Ich suche den Zug."),
    CastRole("Companion", "Your companion", "Ich warte an der Tür. Bis gleich!"),
    CastRole("Clerk", "Clerk", "Einfach oder hin und zurück?"),
    CastRole("Neighbour", "Neighbour", "Guten Abend! Sie sind neu hier, oder?"),
    CastRole("Colleague / fellow student", "Colleague", "Freut mich! Bei Fragen einfach melden."),
    CastRole("Landlord / flatmate", "Landlord or flatmate", "Die Miete ist achthundert Euro, warm."),
    CastRole("Staff", "Staff", "Guten Tag! Willkommen in Berlin."),
    CastRole("Lead / lecturer", "Lead or lecturer", "Willkommen! Stellen Sie sich kurz vor?"),
    CastRole("Announcement", "Station announcements", "Achtung: Der Zug fällt heute aus."),
)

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

    /** The device TTS engine package, once it answers. */
    var engineName by mutableStateOf<String?>(null)
        private set

    /**
     * Per-character voice choices, keyed by normalised cast key (see
     * [castKey]). Roles without an entry fall back to the selected
     * voice at a gentle pitch of their own. Loaded by the owner;
     * kept in sync here so playback can switch per line.
     */
    var castAssignments by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    fun loadCast(assignments: Map<String, String>) {
        castAssignments = assignments
    }

    /** Pitch profile from the creator: protagonist pitch by chosen
     * gender, companion the opposite direction. Set by the owner. */
    var protagonistPitch: Float = 1.0f
        private set

    var companionPitch: Float = 1.1f
        private set

    fun loadPitchProfile(protagonist: Float, companion: Float) {
        protagonistPitch = protagonist
        companionPitch = companion
    }

    /** The companion's story name, set by the owner from the creator profile. */
    var companionName: String? = null
        private set

    fun setCompanionName(name: String?) {
        companionName = name?.takeIf { it.isNotBlank() }
    }

    /** Cast key for a dialog label from the templated course. */
    fun keyForLabel(label: String): String = castKey(label, companionName)

    /** Reports (utteranceId, started) on the main thread; one owner at a time. */
    var utteranceListener: ((String, Boolean) -> Unit)? = null

    private var utteranceSeq = 0

    private var tts: TextToSpeech? = null
    private val pending = ArrayDeque<Triple<String, Boolean, String?>>()

    private val mainHandler = Handler(Looper.getMainLooper())

    private val initTimeout = Runnable {
        if (status == Status.Initialising) status = Status.Unavailable
    }

    init {
        tts = TextToSpeech(context.applicationContext) { code -> onInit(code) }
        engineName = runCatching { tts?.defaultEngine }.getOrNull()
        mainHandler.postDelayed(initTimeout, 8_000)
    }

    private fun onInit(code: Int) {
        mainHandler.removeCallbacks(initTimeout)
        val engine = tts ?: return
        if (code != TextToSpeech.SUCCESS) {
            status = Status.Unavailable
            return
        }
        engineName = runCatching { engine.defaultEngine }.getOrNull()
        val result = engine.setLanguage(Locale.forLanguageTag(bcp47))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            status = Status.Unavailable
            return
        }
        // Usable voices for this locale are what matter. Some engines
        // report no default voice for the locale even when voices are
        // installed, so availability is decided by the filtered list,
        // never by defaultVoice alone.
        val lang = Locale.forLanguageTag(bcp47).language
        // On-device voices first: they work fully offline (and on
        // de-Googled systems) where network voices would go silent.
        voices = engine.voices
            ?.filter { it.locale.language == lang }
            ?.sortedWith(compareBy<Voice> { it.isNetworkConnectionRequired }.thenBy { it.name })
            ?: emptyList()
        if (voices.isEmpty()) {
            status = Status.Unavailable
            return
        }
        engine.setSpeechRate(rate)
        val wanted = voices.firstOrNull { it.name == initialVoiceName }
        if (wanted != null) {
            engine.voice = wanted
            selectedVoiceName = wanted.name
        } else {
            val defName = engine.defaultVoice?.name
            selectedVoiceName = voices.firstOrNull { it.name == defName }?.name ?: voices.first().name
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                utteranceId ?: return
                mainHandler.post { utteranceListener?.invoke(utteranceId, true) }
            }
            override fun onDone(utteranceId: String?) {
                utteranceId ?: return
                mainHandler.post { utteranceListener?.invoke(utteranceId, false) }
            }
            @Deprecated("Deprecated in API level 21")
            override fun onError(utteranceId: String?) {
                utteranceId ?: return
                mainHandler.post { utteranceListener?.invoke(utteranceId, false) }
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                utteranceId ?: return
                mainHandler.post { utteranceListener?.invoke(utteranceId, false) }
            }
        })
        status = Status.Ready
        while (pending.isNotEmpty()) {
            val (text, queue, label) = pending.removeFirst()
            applyCastFor(label)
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

    /**
     * Point the engine at [label]'s cast voice, or the selected
     * voice at the role's fallback pitch when none is chosen. A
     * null label restores the plain selected voice at pitch 1.0.
     * Called immediately before every utterance so queued dialog
     * lines keep the voice they were queued with.
     */
    private fun applyCastFor(label: String?) {
        val engine = tts ?: return
        if (label == null) {
            voices.firstOrNull { it.name == selectedVoiceName }?.let { engine.voice = it }
            engine.setPitch(1.0f)
            return
        }
        val key = keyForLabel(label)
        val assigned = castAssignments[key]?.let { wanted ->
            voices.firstOrNull { it.name == wanted }
        }
        if (assigned != null) {
            engine.voice = assigned
            engine.setPitch(1.0f)
        } else {
            // No explicit cast: walk the on-device voices in order so
            // main roles sound distinct where the device allows it,
            // then shape age/gender character with pitch.
            val onDevice = voices.filter { !it.isNetworkConnectionRequired }.ifEmpty { voices }
            val roleIndex = MAIN_CAST.indexOfFirst { it.key == key }
            val autoVoice = if (roleIndex >= 0 && onDevice.isNotEmpty()) {
                onDevice[roleIndex % onDevice.size]
            } else {
                onDevice.firstOrNull { it.name == selectedVoiceName }
            }
            autoVoice?.let { engine.voice = it }
            engine.setPitch(pitchForKey(key, protagonistPitch, companionPitch))
        }
    }

    fun speak(text: String, queue: Boolean = false, utteranceId: String? = null) {
        speakAs(null, text, queue, utteranceId)
    }

    /** Speak as a story character; the voice switches per line. */
    fun speakAs(speakerLabel: String?, text: String, queue: Boolean = false, utteranceId: String? = null) {
        val engine = tts ?: return
        val id = utteranceId ?: "lexkraft-${utteranceSeq++}"
        when (status) {
            Status.Ready -> {
                applyCastFor(speakerLabel)
                engine.speak(
                    cleanSpeech(text),
                    if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH,
                    null,
                    id,
                )
            }
            Status.Initialising -> pending.addLast(Triple(text, queue, speakerLabel))
            Status.Unavailable -> Unit
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        mainHandler.removeCallbacks(initTimeout)
        pending.clear()
        tts?.stop()
        tts?.shutdown()
        tts = null
        status = Status.Unavailable
    }

    companion object {
        /**
         * Normalised cast key for a raw dialog speaker label:
         * every "You ..." variant is the protagonist, every
         * "{companion} ..." variant is the companion, station and
         * platform announcements share one voice, and all other
         * roles keep their own name.
         */
        fun castKey(label: String): String = castKey(label, null)

        /**
         * The course loader substitutes the companion's real name
         * into labels, so the placeholder form is only half the
         * story: a label starting with the companion's name (with
         * any ", supermarket" style suffix) is the companion too.
         */
        fun castKey(label: String, companionName: String?): String {
            val trimmed = label.trim()
            // Templating leaves backticks around substituted names
            // ("`Lena` (message)"), so compare on the bare text.
            val bare = trimmed.replace("`", "").trim()
            return when {
                companionName != null && bare.startsWith(companionName) -> "Companion"
                trimmed.startsWith("You") -> "You"
                trimmed.contains("{companion}") -> "Companion"
                trimmed.contains("Announcement") -> "Announcement"
                else -> trimmed
            }
        }

        /**
         * Creator pitch profile: protagonist and companion pitches
         * paired by chosen gender (female protagonist higher with a
         * lower companion, male the reverse, anything else neutral).
         */
        fun pitchProfileForGender(gender: String?): Pair<Float, Float> {
            val g = gender?.lowercase().orEmpty()
            return when {
                g.contains("fem") -> 1.12f to 0.88f
                g.contains("male") -> 0.88f to 1.12f
                else -> 1.0f to 1.05f
            }
        }

        /**
         * Per-role pitch used when no voice is cast. Protagonist and
         * companion follow the creator pitch profile (gender);
         * announcement, neighbour and newcomer carry age character;
         * other adults sit in a gentle hashed band.
         */
        fun pitchForKey(
            key: String,
            protagonistPitch: Float = 1.0f,
            companionPitch: Float = 1.1f,
        ): Float = when (key) {
            "You" -> protagonistPitch
            "Companion" -> companionPitch
            "Announcement" -> 0.9f
            "Neighbour" -> 0.85f
            "Newcomer" -> 1.15f
            "Friend" -> 1.1f
            else -> listOf(0.95f, 1.0f, 1.05f)[
                (key.hashCode().mod(3) + 3) % 3
            ]
        }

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
