package com.kedharsairam.lexkraft.core.coverage

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** How much the underlying corpus can be trusted. See the source note in each curve. */
enum class Confidence { A, B, C }

/**
 * The measured relationship between how many distinct word forms a learner knows
 * and what share of real speech those forms account for, for one language.
 *
 * Stored as a sampled cumulative curve: points are `(rank, coverage)` where
 * `coverage` is the share of *all* tokens covered by the top `rank` types.
 * Sampling is dense at the head (rank by rank to 200) because that is where the
 * mass is, and sparse in the tail where it is not.
 *
 * Why a curve and not a formula: Zipf's law is a description, not a law with
 * constants. Fitting one curve to 20 languages would be wrong by up to 16x.
 * These are measured, per language, from real corpora.
 *
 * @param maxRank the deepest rank the source data supports. Beyond it, coverage
 *   is unknown and [cumulativeAt] clamps rather than extrapolating, an
 *   extrapolated tail is a guess, and a guess has no place in a number the
 *   learner is asked to trust.
 */
class CoverageCurve private constructor(
    val language: String,
    val source: String,
    val totalTokens: Long,
    val types: Int,
    val confidence: Confidence,
    private val ranks: IntArray,
    private val cumulative: DoubleArray,
) {
    /** Deepest rank the data supports. */
    val maxRank: Int get() = ranks[ranks.size - 1]

    /**
     * Ceiling coverage: the share of tokens covered by the entire type list.
     * Not 1.0, the long tail beyond the source's cut-off is unmeasured, and
     * pretending otherwise would let the meter display 100% for a language
     * nobody has ever fully measured.
     */
    val ceiling: Double get() = cumulative[cumulative.size - 1]

    /**
     * Coverage of knowing the top [rank] forms, i.e. learning in frequency order.
     *
     * This is the common case: the app teaches forms in frequency order, so a
     * learner who has completed `n` forms knows exactly the top `n`.
     */
    fun cumulativeAt(rank: Int): Double {
        if (rank <= 0) return 0.0
        if (rank >= maxRank) return ceiling

        val i = lowerIndex(rank)
        if (ranks[i] == rank) return cumulative[i]
        if (i >= ranks.size - 1) return ceiling

        // Interpolate in log-rank space. Coverage grows roughly linearly against
        // log(rank) through the body of the distribution; linear-rank
        // interpolation visibly understates the head.
        val r0 = ranks[i].toDouble()
        val r1 = ranks[i + 1].toDouble()
        val t = if (r1 <= r0) 0.0 else StrictMath.log(rank / r0) / StrictMath.log(r1 / r0)
        return cumulative[i] + t * (cumulative[i + 1] - cumulative[i])
    }

    /**
     * The share of all speech that a single form at [rank] accounts for.
     *
     * This is the number the app shows after every item: rank 1 in Spanish is
     * worth ~3.5% of everything ever said; rank 2,000 is worth ~0.005%. Telling
     * a learner that, truthfully, is more motivating than a currency with no
     * meaning, and it cannot be gamed.
     */
    fun massOfRank(rank: Int): Double {
        if (rank <= 0) return 0.0
        val mass = cumulativeAt(rank) - cumulativeAt(rank - 1)
        return if (mass > 0.0) mass else 0.0
    }

    /**
     * Coverage of an arbitrary known-form set, priced per rank.
     *
     * A learner who skips a high-frequency form does not get its mass for free;
     * the sum is over what they actually know. For a contiguous top-N set this
     * telescopes to exactly [cumulativeAt]`(N)`, which is asserted in tests.
     */
    fun coverageOfKnownRanks(knownRanks: Collection<Int>): Double {
        var total = 0.0
        for (r in knownRanks) total += massOfRank(r)
        return if (total > ceiling) ceiling else total
    }

    /** The fewest forms needed to reach [target] coverage, or [maxRank] if unreachable. */
    fun formsFor(target: Double): Int {
        if (target <= 0.0) return 0
        if (target >= ceiling) return maxRank
        var lo = 1
        var hi = maxRank
        while (lo < hi) {
            val mid = lo + (hi - lo) / 2
            if (cumulativeAt(mid) >= target) hi = mid else lo = mid + 1
        }
        return lo
    }

    /** Largest index with `ranks[i] <= rank`. Requires rank >= ranks[0]. */
    private fun lowerIndex(rank: Int): Int {
        var lo = 0
        var hi = ranks.size - 1
        while (lo < hi) {
            val mid = (lo + hi + 1) ushr 1
            if (ranks[mid] <= rank) lo = mid else hi = mid - 1
        }
        return lo
    }

    override fun toString(): String =
        "CoverageCurve($language, $types types, ${(ceiling * 100).format2()}% ceiling, $confidence)"

    private fun Double.format2() = String.format(java.util.Locale.US, "%.2f", this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        @Serializable
        private data class Raw(
            val language: String,
            val source: String = "",
            val totalTokens: Long,
            val types: Int,
            val confidence: String,
            val ceiling: Double,
            val points: List<List<Double>>,
        )

        /**
         * Parse a curve from the JSON emitted by `tools/build_coverage_curves.py`.
         *
         * Structural checks here are deliberately strict: a malformed or
         * non-monotonic curve is a silent corruption of every number the app
         * will ever show, so it fails at load rather than at display.
         */
        fun parse(text: String): CoverageCurve {
            val raw = json.decodeFromString(Raw.serializer(), text)
            require(raw.points.size >= 2) { "${raw.language}: need >= 2 points" }

            val ranks = IntArray(raw.points.size)
            val cum = DoubleArray(raw.points.size)
            raw.points.forEachIndexed { i, p ->
                require(p.size == 2) { "${raw.language}: point $i is not a pair" }
                ranks[i] = p[0].toInt()
                cum[i] = p[1]
            }

            for (i in 1 until ranks.size) {
                require(ranks[i] > ranks[i - 1]) {
                    "${raw.language}: ranks not strictly increasing at $i (${ranks[i - 1]} -> ${ranks[i]})"
                }
                require(cum[i] >= cum[i - 1] - 1e-9) {
                    "${raw.language}: coverage not monotonic at rank ${ranks[i]} (${cum[i - 1]} -> ${cum[i]})"
                }
            }
            require(cum[2.coerceAtMost(cum.size - 1)] in 0.0..1.0) {
                "${raw.language}: coverage outside [0,1]"
            }
            // The declared ceiling must agree with the data, or the file is stale.
            require(kotlin.math.abs(cum.last() - raw.ceiling) < 1e-4) {
                "${raw.language}: declared ceiling ${raw.ceiling} != computed ${cum.last()}"
            }

            return CoverageCurve(
                language = raw.language,
                source = raw.source,
                totalTokens = raw.totalTokens,
                types = raw.types,
                confidence = runCatching { Confidence.valueOf(raw.confidence) }
                    .getOrDefault(Confidence.C),
                ranks = ranks,
                cumulative = cum,
            )
        }
    }
}
