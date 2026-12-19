package com.kedharsairam.lexkraft.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * User-selectable colourways for the Aurora Path design (locked 2026-12-16).
 *
 * Four palettes, one per hue family, chosen so almost anyone finds a home:
 * Mesh (neutral, default), Aurora Plum (balanced signature), Ember (warm),
 * Glacier (cool). All are dark; every text/background and
 * text/accent pair clears WCAG AA 4.5:1, verified when the roster was locked.
 *
 * The selected palette id persists on-device (see PaletteStore) and applies
 * instantly through [LexPalette.toInstrument].
 */
data class LexPalette(
    val id: String,
    val displayName: String,
    val sub: String,
    val bg: Color,
    val ink: Color,
    val subInk: Color,
    val card: Color,
    val line: Color,
    val accent1: Color,
    val accent2: Color,
    val accent3: Color,
    val glow1: Color,
    val glow2: Color,
    val onAccent: Color,
    val danger: Color = Color(0xFFFF7A6B),
) {
    fun toInstrument(): Instrument = Instrument(
        paper = bg,
        ink = ink,
        inkMuted = subInk,
        rule = line,
        signal = accent1,
        known = accent2,
        isDark = true,
        card = card,
        accent2 = accent2,
        accent3 = accent3,
        onAccent = onAccent,
        glow1 = glow1,
        glow2 = glow2,
        danger = danger,
    )
}

object LexPalettes {
    val Mesh = LexPalette(
        id = "mesh",
        displayName = "Mesh",
        sub = "quiet monochrome + lavender",
        bg = Color(0xFF0D0D12),
        ink = Color(0xFFFFFFFF),
        subInk = Color(0xFFA79EC0),
        card = Color(0xFF20202C),
        line = Color(0xFF3E3E52),
        accent1 = Color(0xFFB9A8E8),
        accent2 = Color(0xFFFFFFFF),
        accent3 = Color(0xFF8FD8FF),
        glow1 = Color(0xFF7C5CFF).copy(alpha = 0.26f),
        glow2 = Color(0xFF2DD4BF).copy(alpha = 0.15f),
        onAccent = Color(0xFF0D0D12),
    )

    val AuroraPlum = LexPalette(
        id = "aurora_plum",
        displayName = "Aurora Plum",
        sub = "plum, coral → amber",
        bg = Color(0xFF141020),
        ink = Color(0xFFF7EEF5),
        subInk = Color(0xFFC4A9C9),
        card = Color(0xFF2B1E40),
        line = Color(0xFF563E70),
        accent1 = Color(0xFFFF8A7A),
        accent2 = Color(0xFFFFC76E),
        accent3 = Color(0xFFF0A6C0),
        glow1 = Color(0xFFFF8A7A).copy(alpha = 0.27f),
        glow2 = Color(0xFFFFC76E).copy(alpha = 0.20f),
        onAccent = Color(0xFF2A1210),
    )

    val Ember = LexPalette(
        id = "ember",
        displayName = "Ember",
        sub = "warm charcoal, ember → gold",
        bg = Color(0xFF170F0A),
        ink = Color(0xFFFBF0E2),
        subInk = Color(0xFFC9A98C),
        card = Color(0xFF302114),
        line = Color(0xFF5C4126),
        accent1 = Color(0xFFFF8A5C),
        accent2 = Color(0xFFFFC76E),
        accent3 = Color(0xFFE8A24B),
        glow1 = Color(0xFFFF8A5C).copy(alpha = 0.27f),
        glow2 = Color(0xFFFFC76E).copy(alpha = 0.20f),
        onAccent = Color(0xFF2A1408),
    )

    val Glacier = LexPalette(
        id = "glacier",
        displayName = "Glacier",
        sub = "slate-blue, ice → sky",
        bg = Color(0xFF0A1622),
        ink = Color(0xFFEAF4FF),
        subInk = Color(0xFF9CC4E8),
        card = Color(0xFF173650),
        line = Color(0xFF2C6292),
        accent1 = Color(0xFF7CF2DC),
        accent2 = Color(0xFF8FD8FF),
        accent3 = Color(0xFFBFE3FF),
        glow1 = Color(0xFF7CF2DC).copy(alpha = 0.24f),
        glow2 = Color(0xFF8FD8FF).copy(alpha = 0.21f),
        onAccent = Color(0xFF0A1622),
    )

    /** Order shown in Settings. Mesh first: it is the default. */
    val all: List<LexPalette> = listOf(Mesh, AuroraPlum, Ember, Glacier)

    val default: LexPalette = Mesh

    fun byId(id: String?): LexPalette = all.firstOrNull { it.id == id } ?: default
}
