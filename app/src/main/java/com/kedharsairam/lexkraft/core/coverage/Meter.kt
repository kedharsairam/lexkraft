package com.kedharsairam.lexkraft.core.coverage

import java.util.Locale

/**
 * A CEFR band, scoped to what this app actually measures.
 *
 * These are **reading/vocabulary bands**, not certifications. The app never
 * claims a learner is "B2", only that their known-form set covers the share of
 * everyday vocabulary that B2 reading requires. Listening and speaking are not
 * measured here and are not claimed (see the spec, §0.1).
 *
 * The floors are the coverage gates, not word counts: 85% of everyday speech is
 * the B1 gate and 90% is B2, per the comprehension-threshold literature. Word
 * counts differ up to 16x across the catalogue; coverage does not.
 */
enum class CefrBand(val code: String, val floor: Double, val ceiling: Double) {
    A1("A1", 0.00, 0.70),
    A2("A2", 0.70, 0.80),
    B1("B1", 0.80, 0.90),
    B2("B2", 0.90, 1.00);

    companion object {
        fun of(coverage: Double): CefrBand = when {
            coverage >= B2.floor -> B2
            coverage >= B1.floor -> B1
            coverage >= A2.floor -> A2
            else -> A1
        }
    }
}

/** Where a learner sits inside a band, and how to say it. */
data class CefrEstimate(
    val band: CefrBand,
    /** 0.0 at the band floor, 1.0 at its ceiling. */
    val positionInBand: Double,
) {
    val modifier: String
        get() = when {
            positionInBand >= 0.67 -> "upper"
            positionInBand >= 0.34 -> "mid"
            else -> "lower"
        }

    /** e.g. "B1 · upper". Never a bare "B1", see the class doc on [CefrBand]. */
    val label: String get() = "${band.code} · $modifier"
}

/** Everything the meter screen needs, computed once. */
data class MeterReport(
    val language: String,
    val coverage: Double,
    val formsKnown: Int,
    val cefr: CefrEstimate,
    val confidence: Confidence,
    /** Share of all speech bought by the next single form to learn. */
    val nextFormPrice: Double,
    val nextBand: CefrBand?,
    val formsToNextBand: Int?,
    /** Marker position across an evenly divided A1-B2 axis, 0.0 at the left. */
    val markerPosition: Float,
) {
    /** "78.4", one decimal, always. Tabular figures in the UI. */
    val percentText: String
        get() = String.format(Locale.US, "%.1f", coverage * 100.0)

    /** "+0.09%", the reward shown after each item. */
    val nextFormPriceText: String
        get() {
            val pct = nextFormPrice * 100.0
            return if (pct >= 1.0) String.format(Locale.US, "+%.2f%%", pct)
            else if (pct >= 0.01) String.format(Locale.US, "+%.2f%%", pct)
            else String.format(Locale.US, "+%.3f%%", pct)
        }
}

/**
 * The product's core. Turns "how many forms does this learner know" into the
 * single number the whole app is built around.
 *
 * Nothing here is a heuristic: every figure derives from a measured corpus
 * curve, and every number it produces can be traced back to a token count.
 */
class Meter(private val curve: CoverageCurve) {

    val language: String get() = curve.language
    val confidence: Confidence get() = curve.confidence
    val maxRank: Int get() = curve.maxRank

    /**
     * The common case: the app teaches in frequency order, so a learner who has
     * completed [formsKnown] items knows exactly the top [formsKnown] forms.
     */
    fun report(formsKnown: Int): MeterReport {
        val known = formsKnown.coerceIn(0, curve.maxRank)
        return build(curve.cumulativeAt(known), known)
    }

    /** The general case: an arbitrary set, priced per rank. */
    fun reportForKnownRanks(knownRanks: Collection<Int>): MeterReport {
        val coverage = curve.coverageOfKnownRanks(knownRanks)
        return build(coverage, knownRanks.size)
    }

    /** Coverage of knowing the top [n], without building a full report. */
    fun coverageOf(n: Int): Double = curve.cumulativeAt(n.coerceIn(0, curve.maxRank))

    /**
     * How many more forms are needed to reach [target], from [formsKnown] now.
     * Used for "1,240 forms to B2", a real, finite, honest goal.
     */
    fun formsToReach(target: Double, formsKnown: Int): Int {
        val need = curve.formsFor(target)
        return (need - formsKnown).coerceAtLeast(0)
    }

    private fun build(coverage: Double, known: Int): MeterReport {
        val band = CefrBand.of(coverage)
        val span = (band.ceiling - band.floor).coerceAtLeast(1e-9)
        val position = ((coverage - band.floor) / span).coerceIn(0.0, 1.0)

        val nextBand = CefrBand.entries.getOrNull(band.ordinal + 1)
        val formsToNext = nextBand?.let { formsToReach(it.floor, known) }

        return MeterReport(
            language = curve.language,
            coverage = coverage,
            formsKnown = known,
            cefr = CefrEstimate(band, position),
            confidence = curve.confidence,
            nextFormPrice = curve.massOfRank((known + 1).coerceAtMost(curve.maxRank)),
            nextBand = nextBand,
            formsToNextBand = formsToNext,
            markerPosition = ((band.ordinal + position) / CefrBand.entries.size).toFloat(),
        )
    }

    companion object {
        /** The gates themselves, for drawing the axis. */
        val bands: List<CefrBand> get() = CefrBand.entries
    }
}
