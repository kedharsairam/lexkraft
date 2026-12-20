package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * Speech-rate and voice choices for the on-device TTS voice, saved
 * on-device only. Defaults are the engine defaults (1.0x, system voice).
 */
class VoiceStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun loadRate(): Float = prefs.getFloat(KEY_RATE, 1.0f).coerceIn(0.5f, 1.5f)

    @SuppressLint("ApplySharedPref")

    fun saveRate(rate: Float) {
        // Called only when the slider settles (onValueChangeFinished), never
        // per drag tick, so a synchronous commit costs nothing noticeable.
        prefs.edit().putFloat(KEY_RATE, rate.coerceIn(0.5f, 1.5f)).commit()
    }

    fun loadVoiceName(): String? = prefs.getString(KEY_VOICE, null)

    fun loadPackEnabled(): Boolean = prefs.getBoolean(KEY_PACK_ENABLED, true)

    fun loadPackCast(): Map<String, String> = prefs.all.entries.mapNotNull { (key, value) ->
        if (key.startsWith(KEY_PACKCAST_PREFIX) && value is String) {
            key.removePrefix(KEY_PACKCAST_PREFIX) to value
        } else {
            null
        }
    }.toMap()

    @SuppressLint("ApplySharedPref")
    fun savePackCast(key: String, voiceId: String?) {
        val editor = prefs.edit()
        if (voiceId == null) editor.remove(KEY_PACKCAST_PREFIX + key)
        else editor.putString(KEY_PACKCAST_PREFIX + key, voiceId)
        editor.commit()
    }

    @SuppressLint("ApplySharedPref")
    fun savePackEnabled(on: Boolean) {
        prefs.edit().putBoolean(KEY_PACK_ENABLED, on).commit()
    }

    @SuppressLint("ApplySharedPref")

    fun saveVoiceName(name: String?) {
        val editor = prefs.edit()
        if (name == null) editor.remove(KEY_VOICE) else editor.putString(KEY_VOICE, name)
        editor.commit()
    }

    fun loadCast(keys: List<String>): Map<String, String> = keys.mapNotNull { key ->
        prefs.getString(KEY_CAST_PREFIX + key, null)?.let { key to it }
    }.toMap()

    @SuppressLint("ApplySharedPref")
    fun saveCast(key: String, voiceName: String?) {
        val editor = prefs.edit()
        if (voiceName == null) editor.remove(KEY_CAST_PREFIX + key)
        else editor.putString(KEY_CAST_PREFIX + key, voiceName)
        editor.commit()
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_voice"
        const val KEY_RATE = "speech_rate"
        const val KEY_VOICE = "voice_name"
        const val KEY_CAST_PREFIX = "cast_"
        const val KEY_PACKCAST_PREFIX = "packcast_"
        const val KEY_PACK_ENABLED = "pack_enabled"
    }
}
