package com.kedharsairam.lexkraft.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class GermanNumbersTest {

    @Test
    fun `zero to twenty match the irregular forms`() {
        assertEquals("null", GermanNumbers.words(0))
        assertEquals("eins", GermanNumbers.words(1))
        assertEquals("sieben", GermanNumbers.words(7))
        assertEquals("zehn", GermanNumbers.words(10))
        assertEquals("elf", GermanNumbers.words(11))
        assertEquals("zwölf", GermanNumbers.words(12))
        assertEquals("sechzehn", GermanNumbers.words(16))
        assertEquals("siebzehn", GermanNumbers.words(17))
        assertEquals("neunzehn", GermanNumbers.words(19))
    }

    @Test
    fun `tens combine with und and short ein`() {
        assertEquals("zwanzig", GermanNumbers.words(20))
        assertEquals("dreißig", GermanNumbers.words(30))
        assertEquals("einundzwanzig", GermanNumbers.words(21))
        assertEquals("zweiunddreißig", GermanNumbers.words(32))
        assertEquals("siebenundneunzig", GermanNumbers.words(97))
    }

    @Test
    fun `thousands prefix and combine`() {
        assertEquals("eintausend", GermanNumbers.words(1000))
        assertEquals("eintausendeins", GermanNumbers.words(1001))
        assertEquals("eintausendzweihundertzwölf", GermanNumbers.words(1212))
        assertEquals("zweitausend", GermanNumbers.words(2000))
        assertEquals("neuntausendneunhundertneunundneunzig", GermanNumbers.words(9999))
    }

    @Test
    fun `hundreds prefix and combine`() {
        assertEquals("einhundert", GermanNumbers.words(100))
        assertEquals("einhunderteins", GermanNumbers.words(101))
        assertEquals("einhunderteinundzwanzig", GermanNumbers.words(121))
        assertEquals("zweihundert", GermanNumbers.words(200))
        assertEquals("neunhundertneunundneunzig", GermanNumbers.words(999))
    }
}
