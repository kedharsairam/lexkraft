package com.kedharsairam.lexkraft.audio

import android.content.Context
import android.util.Log
import android.content.res.AssetManager
import java.io.File
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig

/** One bundled Piper voice: model and tokens asset paths. */
data class PackVoice(
    val id: String,
    val display: String,
    val modelPath: String,
    val tokensPath: String,
    val noiseScale: Float,
    val noiseScaleW: Float,
)

/** Voices shipped in the APK. Thorsten (male, CC0) and Kerstin
 * (female, sherpa-converted low-16kHz, dataset CC0). */
val PACK_VOICES: List<PackVoice> = listOf(
    PackVoice(
        id = "thorsten",
        display = "Thorsten · bundled male",
        modelPath = "piper-de/de_DE-thorsten-medium.onnx",
        tokensPath = "piper-de/tokens.txt",
        noiseScale = 0.5f,
        noiseScaleW = 0.333f,
    ),
    PackVoice(
        id = "kerstin",
        display = "Kerstin · bundled female",
        modelPath = "piper-de-kerstin/de_DE-kerstin-low.onnx",
        tokensPath = "piper-de-kerstin/tokens.txt",
        noiseScale = 0.667f,
        noiseScaleW = 0.8f,
    ),
)

/**
 * Bundled offline German voice: sherpa-onnx (Apache-2.0) running the
 * CC0 Thorsten Piper voice from the APK assets. No network, no Google
 * services, no system TTS engine required. Loaded lazily on first
 * synthesis; failures report null and callers fall back to the
 * system voice, so a broken pack can never silence the course.
 */
class VoicePack(context: Context) {
    private val assets: AssetManager = context.applicationContext.assets
    private val filesDir: File = context.applicationContext.filesDir
    private val engines = mutableMapOf<String, OfflineTts>()

    /** Bundled voice ids and display names, for settings UI. */
    val voices: List<PackVoice> = PACK_VOICES

    /** Display name for settings UI. */
    val description: String = "Bundled German voice (offline)"

    @Synchronized
    fun ensure(voiceId: String = DEFAULT_VOICE): OfflineTts? {
        engines[voiceId]?.let { return it }
        val spec = PACK_VOICES.firstOrNull { it.id == voiceId } ?: PACK_VOICES.first()
        return runCatching {
            val model = OfflineTtsModelConfig(
                vits = OfflineTtsVitsModelConfig(
                    model = spec.modelPath,
                    lexicon = "",
                    tokens = spec.tokensPath,
                    dataDir = copyDataDir().absolutePath,
                    dictDir = "",
                    noiseScale = spec.noiseScale,
                    noiseScaleW = spec.noiseScaleW,
                    lengthScale = 1.0f,
                ),
                numThreads = 2,
                debug = false,
                provider = "cpu",
            )
            OfflineTts(assets, OfflineTtsConfig(model = model)).also { engines[spec.id] = it }
        }.onFailure { Log.e("LexVoicePack", "init failed voice=$voiceId", it) }.getOrNull()
    }

    /**
     * The Piper phonemizer reads eSpeak-ng data from a real
     * directory, not assets (same copy step as the official
     * sherpa-onnx TTS engine demo). Copies once, then reuses.
     */
    private fun copyDataDir(): File {
        val dest = File(filesDir, "piper-de/espeak-ng-data")
        if (File(dest, "de_dict").exists()) return dest
        dest.mkdirs()
        fun copyRecursive(assetPath: String, outDir: File) {
            for (name in assets.list(assetPath).orEmpty()) {
                val childAsset = "$assetPath/$name"
                val children = assets.list(childAsset)
                if (!children.isNullOrEmpty()) {
                    val childDir = File(outDir, name)
                    childDir.mkdirs()
                    copyRecursive(childAsset, childDir)
                } else {
                    val out = File(outDir, name)
                    assets.open(childAsset).use { input ->
                        out.outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }
        }
        copyRecursive("piper-de/espeak-ng-data", dest)
        return dest
    }

    /** True once any bundled model loaded successfully. */
    val ready: Boolean get() = engines.isNotEmpty()

    fun sampleRate(voiceId: String = DEFAULT_VOICE): Int = ensure(voiceId)?.sampleRate() ?: 22050

    /**
     * Synthesize [text] to 16-bit PCM bytes at the model sample rate.
     * [speed] is the sherpa speed multiplier (rate and cast pitch
     * variations ride on it). Blocks until generation finishes;
     * callers must use a background thread.
     */
    fun synthesizePcm(text: String, speed: Float = 1.0f, voiceId: String = DEFAULT_VOICE): ByteArray? {
        val engine = ensure(voiceId) ?: return null
        return runCatching {
            val audio = engine.generate(text, 0, speed)
            val samples = audio.samples
            val maxAbs = samples.maxOfOrNull { kotlin.math.abs(it) } ?: 0f
            Log.d("LexVoicePack", "samples=${samples.size} maxAbs=$maxAbs rate=${audio.sampleRate}")
            val out = ByteArray(samples.size * 2)
            for (i in samples.indices) {
                val v = (samples[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt()
                out[i * 2] = (v and 0xFF).toByte()
                out[i * 2 + 1] = ((v shr 8) and 0xFF).toByte()
            }
            out
        }.onFailure { Log.e("LexVoicePack", "synthesize failed", it) }.getOrNull()
    }

    @Synchronized
    fun release() {
        engines.values.forEach { runCatching { it.release() } }
        engines.clear()
    }

    companion object {
        const val DEFAULT_VOICE = "thorsten"
    }
}
