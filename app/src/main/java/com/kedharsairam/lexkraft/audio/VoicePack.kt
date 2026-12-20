package com.kedharsairam.lexkraft.audio

import android.content.Context
import android.util.Log
import android.content.res.AssetManager
import java.io.File
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig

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
    private var tts: OfflineTts? = null

    /** Display name for settings UI. */
    val description: String = "Bundled German voice (offline)"

    @Synchronized
    fun ensure(): OfflineTts? {
        tts?.let { return it }
        return runCatching {
            val model = OfflineTtsModelConfig(
                vits = OfflineTtsVitsModelConfig(
                    model = "piper-de/de_DE-thorsten-medium.onnx",
                    lexicon = "",
                    tokens = "piper-de/tokens.txt",
                    dataDir = copyDataDir().absolutePath,
                    dictDir = "",
                    noiseScale = 0.5f,
                    noiseScaleW = 0.333f,
                    lengthScale = 1.0f,
                ),
                numThreads = 2,
                debug = false,
                provider = "cpu",
            )
            OfflineTts(assets, OfflineTtsConfig(model = model)).also { tts = it }
        }.onFailure { Log.e("LexVoicePack", "init failed", it) }.getOrNull()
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

    /** True once the model loaded successfully at least once. */
    val ready: Boolean get() = tts != null

    fun sampleRate(): Int = ensure()?.sampleRate() ?: 22050

    /**
     * Synthesize [text] to 16-bit PCM bytes at the model sample rate.
     * [speed] is the sherpa speed multiplier (rate and cast pitch
     * variations ride on it). Blocks until generation finishes;
     * callers must use a background thread.
     */
    fun synthesizePcm(text: String, speed: Float = 1.0f): ByteArray? {
        val engine = ensure() ?: return null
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
        runCatching { tts?.release() }
        tts = null
    }
}
