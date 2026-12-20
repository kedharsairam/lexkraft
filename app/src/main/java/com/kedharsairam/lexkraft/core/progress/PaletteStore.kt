package com.kedharsairam.lexkraft.core.progress

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

/**
 * The learner's chosen colourway, saved on-device only.
 * No account, no sync, the palette is a local preference like progress.
 */
class PaletteStore internal constructor(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun load(): String = prefs.getString(KEY_PALETTE, null) ?: LexPalettesDefault

    @SuppressLint("ApplySharedPref")

    fun save(paletteId: String) {
        prefs.edit().putString(KEY_PALETTE, paletteId).commit()
    }

    fun loadTextScale(): Float = prefs.getFloat(KEY_TEXT_SCALE, 1f)

    @SuppressLint("ApplySharedPref")
    fun saveTextScale(scale: Float) {
        prefs.edit().putFloat(KEY_TEXT_SCALE, scale).commit()
    }

    private companion object {
        const val PREFS_NAME = "lexkraft_appearance"
        const val KEY_PALETTE = "palette_id"
        const val KEY_TEXT_SCALE = "text_scale"
        const val LexPalettesDefault = "mesh"
    }
}
