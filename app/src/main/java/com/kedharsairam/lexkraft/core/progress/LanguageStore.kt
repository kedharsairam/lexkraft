package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * The learner's selected course language, saved on-device only.
 * Defaults to German (de), the first shipped course.
 */
class LanguageStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun load(): String? = prefs.getString(KEY_LANGUAGE, null)

    @SuppressLint("ApplySharedPref")

    fun save(languageId: String) {
        // Synchronous commit: the gate must not reappear after a kill.
        prefs.edit().putString(KEY_LANGUAGE, languageId).commit()
    }

    fun hasSeenLanguageHint(): Boolean = prefs.getBoolean(KEY_HINT_SEEN, false)

    @SuppressLint("ApplySharedPref")

    fun markLanguageHintSeen() {
        prefs.edit().putBoolean(KEY_HINT_SEEN, true).commit()
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_language"
        const val KEY_LANGUAGE = "language_id"
        const val KEY_HINT_SEEN = "seen_language_hint"
    }
}
