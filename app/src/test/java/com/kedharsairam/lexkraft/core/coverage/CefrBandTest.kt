package com.kedharsairam.lexkraft.core.coverage

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The band floors are the product's public claim (85% of everyday speech is
 * the B1 gate, 90% is B2). Pin the exact boundaries so a floor edit is a
 * deliberate, reviewed change, never drift.
 */
class CefrBandTest {

    @Test
    fun `bands switch exactly at their documented floors`() {
        assertEquals(CefrBand.A1, CefrBand.of(0.0))
        assertEquals(CefrBand.A1, CefrBand.of(0.6999))
        assertEquals(CefrBand.A2, CefrBand.of(0.70))
        assertEquals(CefrBand.A2, CefrBand.of(0.7999))
        assertEquals(CefrBand.B1, CefrBand.of(0.80))
        assertEquals(CefrBand.B1, CefrBand.of(0.8999))
        assertEquals(CefrBand.B2, CefrBand.of(0.90))
        assertEquals(CefrBand.B2, CefrBand.of(1.0))
    }

    @Test
    fun `bands tile the range with no gaps`() {
        val bands = CefrBand.entries
        assertEquals(4, bands.size)
        for (i in 0 until bands.size - 1) {
            assertEquals(bands[i].ceiling, bands[i + 1].floor, 1e-9)
        }
        assertEquals(0.0, bands.first().floor, 1e-9)
        assertEquals(1.0, bands.last().ceiling, 1e-9)
    }
}
