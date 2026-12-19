package com.kedharsairam.lexkraft.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * The palette roster is a locked design decision: four dark colourways,
 * every text pair clearing WCAG AA. These tests keep a future palette edit
 * from silently breaking either half of that lock. (Contrast figures were
 * computed independently for the 2026-12-19 rating; worst pair 6.36:1.)
 */
class LexPalettesTest {

    @Test
    fun `roster is exactly the four locked colourways`() {
        assertEquals(listOf("mesh", "aurora_plum", "ember", "glacier"), LexPalettes.all.map { it.id })
        assertEquals(LexPalettes.all.size, LexPalettes.all.map { it.id }.toSet().size)
    }

    @Test
    fun `unknown or dropped palette ids fall back to Mesh`() {
        assertEquals(LexPalettes.Mesh, LexPalettes.byId(null))
        assertEquals(LexPalettes.Mesh, LexPalettes.byId("forest")) // dropped 2026-12-19
        assertEquals(LexPalettes.Mesh, LexPalettes.byId("nonsense"))
        assertEquals(LexPalettes.Ember, LexPalettes.byId("ember"))
    }

    private fun luminance(c: Color): Double {
        fun f(v: Float): Double {
            val x = v.toDouble()
            return if (x <= 0.03928) x / 12.92 else ((x + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * f(c.red) + 0.7152 * f(c.green) + 0.0722 * f(c.blue)
    }

    private fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun `every text pair in every palette clears WCAG AA`() {
        for (p in LexPalettes.all) {
            val pairs = listOf(
                "ink/bg" to ratio(p.ink, p.bg),
                "subInk/bg" to ratio(p.subInk, p.bg),
                "ink/card" to ratio(p.ink, p.card),
                "subInk/card" to ratio(p.subInk, p.card),
                "onAccent/accent1" to ratio(p.onAccent, p.accent1),
                "onAccent/accent2" to ratio(p.onAccent, p.accent2),
            )
            for ((label, r) in pairs) {
                assertTrue("${p.id} $label = $r < 4.5", r >= 4.5)
            }
        }
    }
}
