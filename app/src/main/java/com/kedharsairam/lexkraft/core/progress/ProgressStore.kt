package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * Leaf completion for one language, and nothing else.
 *
 * There are no scores here because the app cannot check an answer yet, the
 * "done" mark is the learner's own, and the UI says so. Keys are
 * "<unitId>:<leafIndex>", and each language gets its own prefs file
 * ("lexkraft_progress_<languageId>") so switching languages mid-course
 * never mixes progress between courses. The legacy single file from
 * before per-language storage is migrated once, on first use.
 */
class ProgressStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(LEGACY_NAME, Context.MODE_PRIVATE)
    )

    fun loadDone(): Set<String> = prefs.getStringSet(KEY_DONE, emptySet())?.toSet() ?: emptySet()

    @SuppressLint("ApplySharedPref")

    fun saveDone(done: Set<String>) {
        // Synchronous commit: a leaf mark must survive an immediate kill.
        // Writes are one small set per tap, so the disk cost is negligible.
        prefs.edit().putStringSet(KEY_DONE, done).commit()
    }

    internal companion object {
        const val LEGACY_NAME = "lexkraft_progress"
        const val KEY_DONE = "done_leaves"

        fun fileNameFor(languageId: String?): String =
            if (languageId == null) LEGACY_NAME else "lexkraft_progress_$languageId"

        /** Store for [languageId], migrating any legacy shared progress into it first. */
        fun forLanguage(context: Context, languageId: String?): ProgressStore {
            val appContext = context.applicationContext
            val target = appContext.getSharedPreferences(fileNameFor(languageId), Context.MODE_PRIVATE)
            if (languageId != null) {
                val legacy = appContext.getSharedPreferences(LEGACY_NAME, Context.MODE_PRIVATE)
                migrateLegacy(legacy, target)
            }
            return ProgressStore(target)
        }

        /**
         * One-time copy of the legacy shared done-set into a per-language
         * store, only when the target has none yet. The legacy key is
         * removed after a successful copy so migration cannot run twice
         * or overwrite later per-language progress. Both writes commit.
         */
        @SuppressLint("ApplySharedPref")
        internal fun migrateLegacy(legacy: SharedPreferences, target: SharedPreferences) {
            if (target.getStringSet(KEY_DONE, null) != null) return
            val legacyDone = legacy.getStringSet(KEY_DONE, emptySet()) ?: emptySet()
            if (legacyDone.isEmpty()) return
            target.edit().putStringSet(KEY_DONE, legacyDone).commit()
            legacy.edit().remove(KEY_DONE).commit()
        }
    }
}
