package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/** One term's place in the review schedule. */
data class ReviewState(val level: Int, val dueMs: Long)

/**
 * Next schedule step after an answer. Again restarts the ladder
 * and comes back in ten minutes. Good climbs fixed intervals:
 * 1, 3, 7, 16, 35 then 90 days. Pure, so the ladder is testable
 * without a clock or a device.
 */
fun nextReview(level: Int, good: Boolean, nowMs: Long): ReviewState {
    if (!good) return ReviewState(level = 0, dueMs = nowMs + 10 * 60 * 1000L)
    val nextLevel = (level + 1).coerceAtMost(REVIEW_INTERVAL_DAYS.lastIndex + 1)
    val days = REVIEW_INTERVAL_DAYS[(nextLevel - 1).coerceIn(0, REVIEW_INTERVAL_DAYS.lastIndex)]
    return ReviewState(level = nextLevel, dueMs = nowMs + days * 24L * 60 * 60 * 1000L)
}

val REVIEW_INTERVAL_DAYS = listOf(1L, 3L, 7L, 16L, 35L, 90L)

/**
 * Per-term review schedule, saved on device only, written with
 * synchronous commits like every other store in LexKraft.
 */
class ReviewStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun loadAll(): Map<String, ReviewState> {
        val out = mutableMapOf<String, ReviewState>()
        for ((key, value) in prefs.all) {
            if (!key.startsWith(DUE_PREFIX) || value !is Long) continue
            val term = key.removePrefix(DUE_PREFIX)
            val level = prefs.getInt(LEVEL_PREFIX + term, 0)
            out[term] = ReviewState(level = level, dueMs = value)
        }
        return out
    }

    @SuppressLint("ApplySharedPref")
    fun grade(term: String, good: Boolean, nowMs: Long): ReviewState {
        val current = prefs.getInt(LEVEL_PREFIX + term, 0)
        val next = nextReview(current, good, nowMs)
        prefs.edit()
            .putLong(DUE_PREFIX + term, next.dueMs)
            .putInt(LEVEL_PREFIX + term, next.level)
            .commit()
        return next
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_review"
        const val DUE_PREFIX = "due:"
        const val LEVEL_PREFIX = "lvl:"
    }
}
