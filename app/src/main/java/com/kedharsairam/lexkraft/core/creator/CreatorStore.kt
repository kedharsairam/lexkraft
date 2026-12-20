package com.kedharsairam.lexkraft.core.creator

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * The learner's story identity: who they are in the course story.
 *
 * Name, city, origin and companion resolve the `{name}`, `{city}`,
 * `{origin}` and `{companion}` placeholders baked into episode text at
 * load time. Reason and gender are stored now for the branching
 * episodes that follow; the pilot episodes do not branch on them yet.
 * Every write commits synchronously, like the progress stores, so a
 * kill right after setup cannot lose the character.
 */
data class CreatorProfile(
    val name: String = "Alex",
    val city: String = "Berlin",
    val origin: String = "Indien",
    val companionName: String = "Lena",
    val reason: String = "Work",
    val gender: String = "Female",
)

class CreatorStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    )

    fun load(): CreatorProfile? {
        if (!prefs.getBoolean(KEY_DONE, false)) return null
        return CreatorProfile(
            name = prefs.getString(KEY_NAME, "Alex") ?: "Alex",
            city = prefs.getString(KEY_CITY, "Berlin") ?: "Berlin",
            origin = prefs.getString(KEY_ORIGIN, "Indien") ?: "Indien",
            companionName = prefs.getString(KEY_COMPANION, "Lena") ?: "Lena",
            reason = prefs.getString(KEY_REASON, "Work") ?: "Work",
            gender = prefs.getString(KEY_GENDER, "Female") ?: "Female",
        )
    }

    val hasProfile: Boolean get() = prefs.getBoolean(KEY_DONE, false)

    @SuppressLint("ApplySharedPref")
    fun save(profile: CreatorProfile) {
        prefs.edit()
            .putBoolean(KEY_DONE, true)
            .putString(KEY_NAME, profile.name)
            .putString(KEY_CITY, profile.city)
            .putString(KEY_ORIGIN, profile.origin)
            .putString(KEY_COMPANION, profile.companionName)
            .putString(KEY_REASON, profile.reason)
            .putString(KEY_GENDER, profile.gender)
            .commit()
    }

    private companion object {
        const val FILE_NAME = "lexkraft_creator"
        const val KEY_DONE = "creator_done"
        const val KEY_NAME = "name"
        const val KEY_CITY = "city"
        const val KEY_ORIGIN = "origin"
        const val KEY_COMPANION = "companion"
        const val KEY_REASON = "reason"
        const val KEY_GENDER = "gender"
    }
}
