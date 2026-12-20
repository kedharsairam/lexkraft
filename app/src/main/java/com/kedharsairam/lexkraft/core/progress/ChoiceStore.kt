package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * Story choices made in dialog scenes, keyed by scene scope
 * (unit-leaf). Saved on device only with synchronous commits.
 */
class ChoiceStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun loadAll(): Map<String, Int> = prefs.all.entries.mapNotNull { (key, value) ->
        (value as? Int)?.let { key to it }
    }.toMap()

    @SuppressLint("ApplySharedPref")
    fun save(scope: String, option: Int) {
        prefs.edit().putInt(scope, option).commit()
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_choices"
    }
}
