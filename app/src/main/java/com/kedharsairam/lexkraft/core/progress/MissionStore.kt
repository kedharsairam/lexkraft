package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/** Real-world mission checkmarks, saved on device only. */
class MissionStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun loadDone(): Set<Int> = prefs.all.keys
        .filter { it.startsWith(KEY_PREFIX) && prefs.getBoolean(it, false) }
        .mapNotNull { it.removePrefix(KEY_PREFIX).toIntOrNull() }
        .toSet()

    @SuppressLint("ApplySharedPref")
    fun setDone(episode: Int, done: Boolean) {
        prefs.edit().putBoolean(KEY_PREFIX + episode, done).commit()
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_missions"
        const val KEY_PREFIX = "done_"
    }
}
