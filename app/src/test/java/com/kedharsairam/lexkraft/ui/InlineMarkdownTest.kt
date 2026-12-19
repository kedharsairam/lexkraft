package com.kedharsairam.lexkraft.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Authored content nests bold inside code (e.g. `Ich **heiße** Anna.`).
 * The markers must never reach the screen literally.
 */
class InlineMarkdownTest {

    @Test
    fun `markers are stripped and styles applied`() {
        val s = inlineMarkdown("Say **hello** and `Hallo` now.")
        assertEquals("Say hello and Hallo now.", s.text)
        assertEquals(2, s.spanStyles.size)
    }

    @Test
    fun `bold nested inside code still renders as plain text`() {
        val s = inlineMarkdown("`Ich **heiße** Anna.`")
        assertEquals("Ich heiße Anna.", s.text)
        assertTrue(s.spanStyles.isNotEmpty())
    }

    @Test
    fun `plain text is untouched`() {
        val s = inlineMarkdown("No markers here.")
        assertEquals("No markers here.", s.text)
        assertTrue(s.spanStyles.isEmpty())
    }

    @Test
    fun `italic toggle works`() {
        val s = inlineMarkdown("a *b* c")
        assertEquals("a b c", s.text)
        assertEquals(1, s.spanStyles.size)
    }
}
