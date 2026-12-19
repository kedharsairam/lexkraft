package com.kedharsairam.lexkraft

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

/**
 * Debug-only probe. Answers one question with measurement instead of assumption:
 * which of the twenty course languages does this device's TTS engine actually have
 * voices for, and which of those voices work offline?
 *
 * Not shipped: lives in src/debug, has no launcher intent, is not exported.
 */
class TtsProbeActivity : Activity() {

    private val langs = listOf(
        "es-ES", "fr-FR", "de-DE", "it-IT", "pt-PT", "ru-RU", "ar-SA", "zh-CN", "ja-JP",
        "ko-KR", "hi-IN", "ta-IN", "th-TH", "vi-VN", "id-ID", "tr-TR", "fa-IR", "sr-RS",
        "sw-KE", "en-GB"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var tts: TextToSpeech? = null
        tts = TextToSpeech(this) { status ->
            Log.i("TtsProbe", "init status=$status")
            if (status != TextToSpeech.SUCCESS) return@TextToSpeech finish()
            val engine = try { tts?.defaultEngine } catch (e: Exception) { "?" }
            val voices: Set<Voice> = try { tts?.voices ?: emptySet() } catch (e: Exception) {
                Log.i("TtsProbe", "getVoices failed: ${e.message}")
                emptySet()
            }
            Log.i("TtsProbe", "engine=$engine voiceCount=${voices.size}")

            for (tag in langs) {
                val loc = Locale.forLanguageTag(tag)
                val avail = try { tts?.isLanguageAvailable(loc) } catch (e: Exception) { -99 }
                val matching = voices.filter { it.locale.language == loc.language }
                val offline = matching.count { !it.isNetworkConnectionRequired }
                Log.i(
                    "TtsProbe",
                    "LANG $tag avail=$avail voices=${matching.size} offline=$offline"
                )
            }

            voices.filter { !it.isNetworkConnectionRequired }
                .map { it.locale.toLanguageTag() }
                .distinct().sorted()
                .forEach { Log.i("TtsProbe", "OFFLINE $it") }

            Handler(Looper.getMainLooper()).postDelayed({
                try { tts?.shutdown() } catch (_: Exception) {}
                finish()
            }, 3000)
        }
    }
}
