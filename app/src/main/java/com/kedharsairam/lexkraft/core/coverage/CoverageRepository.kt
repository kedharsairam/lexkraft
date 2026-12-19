package com.kedharsairam.lexkraft.core.coverage

import android.content.res.AssetManager

/**
 * Loads measured coverage curves from `assets/coverage/<code>.json`.
 *
 * Curves are bundled, not downloaded: the course needs no network at all
 * (the app's only INTERNET use is the update check in Settings). Nineteen
 * curves at ~6 KB each is under 120 KB, which is cheaper
 * than the code that would be needed to handle a failed download.
 */
class CoverageRepository(private val assets: AssetManager) {

    /** Language codes with a bundled curve, sorted. */
    fun available(): List<String> =
        (assets.list(ASSET_DIR) ?: emptyArray())
            .filter { it.endsWith(".json") }
            .map { it.removeSuffix(".json") }
            .sorted()

    fun load(code: String): CoverageCurve =
        assets.open("$ASSET_DIR/$code.json").use { stream ->
            CoverageCurve.parse(stream.bufferedReader().readText())
        }

    fun meter(code: String): Meter = Meter(load(code))

    private companion object {
        const val ASSET_DIR = "coverage"
    }
}
