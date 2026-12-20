package com.kedharsairam.lexkraft.audio

import android.content.Context
import android.media.AudioAttributes
import android.util.Log
import android.media.AudioFormat
import android.media.AudioTrack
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
import java.util.concurrent.Executors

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

    /** Per-role bundled-pack voice choices, keyed like castAssignments. */
    var packCastAssignments by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    fun loadPackCast(assignments: Map<String, String>) {
        packCastAssignments = assignments
    }

    /** Default pack voices for protagonist and companion. */
    var packYouVoice: String = VoicePack.DEFAULT_VOICE
        private set

    var packCompanionVoice: String = VoicePack.DEFAULT_VOICE
        private set

    fun loadPackDefaults(youVoice: String, companionVoice: String) {
        packYouVoice = youVoice
        packCompanionVoice = companionVoice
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

    /**
     * Bundled offline voice (sherpa-onnx + Piper German, in APK
     * assets). When enabled and loaded, speech plays through it
     * with no system TTS involved; otherwise the system engine
     * path below runs unchanged.
     */
    val voicePack: VoicePack = VoicePack(context.applicationContext)

    var packReady by mutableStateOf(false)
        private set

    var packEnabled by mutableStateOf(true)
        private set

    fun applyPackEnabled(on: Boolean) {
        packEnabled = on
        if (on) ensurePackAsync()
    }

    private val packExecutor = Executors.newSingleThreadExecutor()
    private val packLock = Any()
    private var packToken = 0
    private var packTrack: AudioTrack? = null

    private fun ensurePackAsync() {
        packExecutor.execute {
            if (voicePack.ensure() != null) {
                packReady = true
                if (status == Status.Unavailable) status = Status.Ready
            }
        }
    }

    // If no engine answers at all (missing/disabled TTS service), the
    // init callback may never fire. Time out into Unavailable after 8s
    // so the UI can explain itself instead of staying silently queued.
    private val initTimeout = Runnable {
        if (status == Status.Initialising && !packReady) status = if (packReady) Status.Ready else Status.Unavailable
    }

    init {
        tts = TextToSpeech(context.applicationContext) { code -> onInit(code) }
        engineName = runCatching { tts?.defaultEngine }.getOrNull()
        mainHandler.postDelayed(initTimeout, 8_000)
        ensurePackAsync()
    }

    private fun onInit(code: Int) {
        mainHandler.removeCallbacks(initTimeout)
        val engine = tts ?: return
        if (code != TextToSpeech.SUCCESS) {
            status = if (packReady) Status.Ready else Status.Unavailable
            return
        }
        engineName = runCatching { engine.defaultEngine }.getOrNull()
        val result = engine.setLanguage(Locale.forLanguageTag(bcp47))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            status = if (packReady) Status.Ready else Status.Unavailable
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
            status = if (packReady) Status.Ready else Status.Unavailable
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
            voices.firstOrNull { it.name == selectedVoiceName }?.let { engine.voice = it }
            engine.setPitch(pitchForKey(key))
        }
    }

    fun speak(text: String, queue: Boolean = false, utteranceId: String? = null) {
        speakAs(null, text, queue, utteranceId)
    }

    /** Speak as a story character; the voice switches per line. */
    fun speakAs(speakerLabel: String?, text: String, queue: Boolean = false, utteranceId: String? = null) {
        val id = utteranceId ?: "lexkraft-${utteranceSeq++}"
        if (packEnabled) {
            enqueuePack(speakerLabel, text, queue, id)
            return
        }
        speakSystem(speakerLabel, text, queue, id)
    }

    private fun speakSystem(speakerLabel: String?, text: String, queue: Boolean, id: String) {
        val engine = tts ?: return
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

    private fun enqueuePack(label: String?, text: String, queue: Boolean, id: String) {
        val token = synchronized(packLock) {
            if (!queue) {
                packToken++
                runCatching { packTrack?.stop() }
            }
            packToken
        }
        packExecutor.execute { playPack(label, text, id, token) }
    }

    private fun playPack(label: String?, text: String, id: String, token: Int) {
        Log.d("LexVoicePack", "playPack start id=$id label=$label text=${text.take(40)}")
        fun cancelled(): Boolean = synchronized(packLock) { token != packToken }
        val castKey = label?.let { keyForLabel(it) }
        val packVoice = castKey?.let { packCastAssignments[it] }
            ?: when (castKey) {
                "You" -> packYouVoice
                "Companion" -> packCompanionVoice
                else -> VoicePack.DEFAULT_VOICE
            }
        val engine = voicePack.ensure(packVoice)
        if (engine == null) {
            mainHandler.post { speakSystem(label, text, false, id) }
            return
        }
        packReady = true
        if (status == Status.Unavailable) status = Status.Ready
        if (cancelled()) return
        // One bundled voice carries every role; cast character comes
        // from the gentle per-role pitch, expressed as speed here.
        val key = label?.let { keyForLabel(it) }
        val speed = (rate * (key?.let { pitchForKey(it) } ?: 1f)).coerceIn(0.5f, 2.0f)
        val pcm = voicePack.synthesizePcm(cleanSpeech(text), speed, packVoice)
        Log.d("LexVoicePack", "synthesized bytes=${pcm?.size} speed=$speed voice=$packVoice cancelled=${cancelled()}")
        if (pcm == null) {
            mainHandler.post { speakSystem(label, text, false, id) }
            return
        }
        if (cancelled()) return
        mainHandler.post { utteranceListener?.invoke(id, true) }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(voicePack.sampleRate(packVoice))
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(pcm.size, AudioTrack.getMinBufferSize(
                voicePack.sampleRate(packVoice), AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
            )))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        synchronized(packLock) { packTrack = track }
        try {
            // MODE_STATIC holds the whole utterance; write first,
            // then play and wait for the head to drain. (Streaming
            // into an oversized buffer and releasing at once would
            // discard the buffered audio before it sounds.)
            track.write(pcm, 0, pcm.size)
            track.play()
            val totalFrames = pcm.size / 2
            while (!cancelled() && track.playbackHeadPosition < totalFrames) {
                Thread.sleep(50)
            }
        } catch (e: Exception) {
            // Playback interruption is a normal stop/flush path.
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
            synchronized(packLock) { if (packTrack === track) packTrack = null }
        }
        if (!cancelled()) {
            mainHandler.post { utteranceListener?.invoke(id, false) }
        }
    }

    fun stop() {
        tts?.stop()
        synchronized(packLock) {
            packToken++
            runCatching { packTrack?.stop() }
        }
    }

    fun shutdown() {
        mainHandler.removeCallbacks(initTimeout)
        pending.clear()
        synchronized(packLock) {
            packToken++
            runCatching { packTrack?.stop() }
        }
        packExecutor.shutdownNow()
        voicePack.release()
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

        /** Gentle per-role pitch used when no voice is cast. */
        fun pitchForKey(key: String): Float = when (key) {
            "You" -> 1.0f
            "Companion" -> 1.1f
            "Announcement" -> 0.9f
            else -> listOf(0.9f, 0.95f, 1.0f, 1.05f, 1.1f)[
                (key.hashCode().mod(5) + 5) % 5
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
