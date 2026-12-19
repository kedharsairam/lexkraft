package com.kedharsairam.lexkraft.core.coverage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The load-bearing tests for LexKraft.
 *
 * Every one of these asserts a number measured from a real corpus. If the data
 * regeneration script, the sampling, or the interpolation drifts, these fail,
 * which is the only reason a meter like this is worth trusting.
 *
 * The audited figures are the ones re-derived and corrected in the Dec 2026
 * coverage audit; see data/shared-kb/langkraft/v3-product-spec-2026-12-15.md.
 */
class CoverageEngineTest {

    private fun curve(code: String): CoverageCurve =
        CoverageCurve.parse(File("src/main/assets/coverage/$code.json").readText())

    // ---- the audited gates -------------------------------------------------

    @Test
    fun `Spanish reproduces the audited 85 and 90 percent gates`() {
        val c = curve("spa")
        assertEquals(2702.0, c.formsFor(0.85).toDouble(), 2.0)
        assertEquals(5387.0, c.formsFor(0.90).toDouble(), 5.0)
    }

    @Test
    fun `every audited language reproduces its 85 percent gate`() {
        val audited = mapOf(
            "spa" to 2702, "ind" to 2305, "por" to 2295, "fra" to 1760,
            "ara" to 8727, "cmn" to 4168, "rus" to 5312, "vie" to 754,
            "tur" to 7942, "jpn" to 1671, "kor" to 12425, "deu" to 1916,
            "ita" to 2686, "fas" to 3379, "srp" to 4850, "tam" to 3936,
        )
        for ((code, expected) in audited) {
            val actual = curve(code).formsFor(0.85)
            // 1% tolerance: the curve is sampled, the audit counted every type.
            val tolerance = (expected * 0.01).toInt().coerceAtLeast(1)
            assertTrue(
                "$code: expected $expected +/- $tolerance, got $actual",
                kotlin.math.abs(actual - expected) <= tolerance,
            )
        }
    }

    /**
     * The single most important claim in the product: a CEFR level is not a word
     * count. If this ever stops being true, per-language level budgets are
     * unnecessary and the design is over-engineered.
     */
    @Test
    fun `B1 costs sixteen times more forms in Korean than in Vietnamese`() {
        val vie = curve("vie").formsFor(0.85)
        val kor = curve("kor").formsFor(0.85)
        assertTrue("vie=$vie kor=$kor", kor.toDouble() / vie >= 12.0)
    }

    // ---- curve integrity ---------------------------------------------------

    @Test
    fun `coverage is monotonic and never exceeds one`() {
        for (code in listOf("spa", "deu", "ara", "jpn", "tam")) {
            val c = curve(code)
            var previous = 0.0
            for (rank in 1..c.maxRank step 37) {
                val cov = c.cumulativeAt(rank)
                assertTrue("$code at $rank went backwards", cov >= previous - 1e-9)
                assertTrue("$code at $rank exceeded 1", cov <= 1.0)
                previous = cov
            }
        }
    }

    @Test
    fun `ceiling is below one because the long tail is unmeasured`() {
        val c = curve("spa")
        assertTrue("ceiling=${c.ceiling}", c.ceiling in 0.95..1.0)
    }

    @Test
    fun `rank zero covers nothing and the first forms cover a lot`() {
        val c = curve("spa")
        assertEquals(0.0, c.cumulativeAt(0), 1e-9)
        // The single most frequent Spanish form is 'de' at ~3.5% of all tokens.
        assertTrue("mass(1)=${c.massOfRank(1)}", c.massOfRank(1) > 0.02)
    }

    @Test
    fun `mass per form falls monotonically enough to be a price`() {
        val c = curve("spa")
        assertTrue(c.massOfRank(1) > c.massOfRank(100))
        assertTrue(c.massOfRank(100) > c.massOfRank(1000))
        assertTrue(c.massOfRank(1000) > c.massOfRank(10_000))
    }

    // ---- known-set accounting ---------------------------------------------

    @Test
    fun `a contiguous top-N set telescopes to the same coverage`() {
        val c = curve("spa")
        val n = 1500
        val viaSet = c.coverageOfKnownRanks((1..n).toList())
        assertEquals(c.cumulativeAt(n), viaSet, 1e-9)
    }

    @Test
    fun `skipping a frequent form forfeits its mass`() {
        val c = curve("spa")
        val withRanks = (1..100).toList()
        val skippingSecond = (1..100).filter { it != 2 }
        assertTrue(
            c.coverageOfKnownRanks(skippingSecond) < c.coverageOfKnownRanks(withRanks),
        )
    }

    // ---- the meter ---------------------------------------------------------

    @Test
    fun `meter maps coverage onto the four bands at the documented floors`() {
        val m = Meter(curve("spa"))
        assertEquals(CefrBand.A1, m.report(0).cefr.band)
        assertEquals(CefrBand.B1, m.report(curve("spa").formsFor(0.85)).cefr.band)
        assertEquals(CefrBand.B2, m.report(curve("spa").formsFor(0.90)).cefr.band)
    }

    @Test
    fun `a band label is always qualified, never a bare code`() {
        val m = Meter(curve("spa"))
        for (n in listOf(0, 500, 2702, 5387, 12_000)) {
            val label = m.report(n).cefr.label
            assertTrue("'$label' must name a modifier", label.contains("·"))
        }
    }

    @Test
    fun `marker position stays inside the axis`() {
        val m = Meter(curve("spa"))
        for (n in listOf(0, 100, 2702, 5387, 12_000, 49_000)) {
            val pos = m.report(n).markerPosition
            assertTrue("pos=$pos at n=$n", pos in 0f..1f)
        }
    }

    @Test
    fun `forms to the next band is a real finite number`() {
        val m = Meter(curve("spa"))
        val report = m.report(1000)
        assertEquals(CefrBand.A2, report.cefr.band)
        val toB1 = report.formsToNextBand
        assertTrue("toB1=$toB1", toB1 != null && toB1 > 0)
        assertEquals(m.report(1000 + toB1!!).cefr.band, CefrBand.B1)
    }
}
