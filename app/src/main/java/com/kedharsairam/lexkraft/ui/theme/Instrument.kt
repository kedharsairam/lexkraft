package com.kedharsairam.lexkraft.ui.theme

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp

/**
 * "Instrument", the design language.
 *
 * The content is text, so the interface behaves like a measuring instrument or a
 * typesetter's proof: hairlines instead of shadows, tabular figures instead of
 * proportional ones, one accent instead of a palette. The only thing that is
 * ever coloured is the coverage figure and the position marker, because those
 * are the two things the learner is actually looking at.
 *
 * It also survives twenty languages for free: there is nothing to illustrate.
 * The only per-language visual asset is a typeface.
 */
data class Instrument(
    val paper: Color,
    val ink: Color,
    val inkMuted: Color,
    val rule: Color,
    val signal: Color,
    val known: Color,
    val isDark: Boolean,
    // Aurora Path colourway tokens (locked 2026-12-16). Defaults keep the
    // legacy Light/Dark instances valid; palettes override every field.
    val card: Color = paper,
    val accent2: Color = known,
    val accent3: Color = signal,
    val onAccent: Color = paper,
    val glow1: Color = Color.Transparent,
    val glow2: Color = Color.Transparent,
    /** Destructive-action colour (reset/delete), semantic across palettes. */
    val danger: Color = Color(0xFFFF7A6B),
) {
    /** Primary accent (= [signal]); name used by the Aurora Path components. */
    val accent1: Color get() = signal
}

val LightInstrument = Instrument(
    paper = Color(0xFFFAFAF7),
    ink = Color(0xFF15171A),
    inkMuted = Color(0xFF5C6066),
    rule = Color(0x1415171A),
    signal = Color(0xFFC4342B),
    known = Color(0xFF2F6B4F),
    isDark = false,
)

val DarkInstrument = Instrument(
    paper = Color(0xFF0E0F10),
    ink = Color(0xFFEDEDEA),
    inkMuted = Color(0xFF8E9298),
    rule = Color(0x1AEDEDEA),
    signal = Color(0xFFE0574D),
    known = Color(0xFF4E9B74),
    isDark = true,
)

val LocalInstrument = staticCompositionLocalOf { LightInstrument }

/** True when the system animator duration scale is 0 (reduce motion). */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** 8dp rhythm. Every gap in the app is one of these. */
object Space {
    val xs = 4.dp
    val sm = 8.dp
    val s12 = 12.dp
    val md = 16.dp
    val s20 = 20.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

/** Corner radii. Nothing in this app is a pill. */
object Shape {
    val hairline = 1.dp
    val tight = 4.dp
}

@Composable
fun LexKraftTheme(
    palette: LexPalette = LexPalettes.default,
    textScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    fun readReducedMotion(): Boolean = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
    // Live: toggling the system animator scale updates the theme without
    // an app restart (previously read once at first composition).
    var reducedMotion by remember { mutableStateOf(readReducedMotion()) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reducedMotion = readReducedMotion()
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        context.contentResolver.registerContentObserver(uri, false, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    CompositionLocalProvider(
        LocalInstrument provides palette.toInstrument(),
        LocalReducedMotion provides reducedMotion,
        LocalDensity provides Density(density.density, density.fontScale * textScale),
        // UI chrome is English text: keep paragraph direction LTR even
        // when the system layout is RTL (numbers and punctuation in
        // strings like "40-45 min · 2/8" otherwise reorder). Course
        // content in RTL scripts will set its own direction per block.
        LocalTextStyle provides TextStyle(textDirection = TextDirection.Ltr),
        content = content,
    )
}
