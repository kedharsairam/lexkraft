package com.kedharsairam.lexkraft.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BranchLogicTest {

    @Test
    fun `reason tags parse and filter by profile reason`() {
        assertEquals("JOB", reasonBranch("[JOB] Ich arbeite hier als …"))
        assertEquals("STUDY", reasonBranch("[STUDY] Ich studiere hier."))
        assertTrue(isLineVisible("[JOB] Ich arbeite hier.", chosen = null, countryCode = "DE", reasonCode = "JOB"))
        assertFalse(isLineVisible("[STUDY] Ich studiere hier.", chosen = null, countryCode = "DE", reasonCode = "JOB"))
        assertTrue(isLineVisible("[STUDY] Ich studiere hier.", chosen = null, countryCode = "DE", reasonCode = "STUDY"))
    }

    @Test
    fun `country tags parse`() {
        assertEquals("DE", countryBranch("[DE] Hier ist Ihre Bestätigung."))
        assertEquals("AT", countryBranch("[AT] Hier ist Ihr Meldezettel."))
        assertEquals("CH", countryBranch("[CH] Hier ist Ihre Bestätigung."))
        assertNull(countryBranch("[1] Unten? Gern."))
        assertNull(countryBranch("Guten Morgen."))
    }

    @Test
    fun `numeric tags parse to zero based options`() {
        assertEquals(0, numericBranch("[1] Gleich bist du da."))
        assertEquals(1, numericBranch("[2] Gleich sind wir da."))
        assertNull(numericBranch("[DE] Hier ist Ihre Bestätigung."))
    }

    @Test
    fun `visibility honours choice and country together`() {
        assertTrue(isLineVisible("Guten Morgen.", chosen = null, countryCode = "DE"))
        assertTrue(isLineVisible("[DE] Hier.", chosen = null, countryCode = "DE"))
        assertFalse(isLineVisible("[AT] Hier.", chosen = null, countryCode = "DE"))
        assertTrue(isLineVisible("[AT] Hier.", chosen = null, countryCode = "AT"))
        assertFalse(isLineVisible("[1] Unten? Gern.", chosen = 1, countryCode = "DE"))
        assertTrue(isLineVisible("[2] Hier unten.", chosen = 1, countryCode = "DE"))
        assertFalse(isLineVisible("[2] Hier unten.", chosen = null, countryCode = "DE"))
    }
}
