package com.kedharsairam.lexkraft.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeakerCastTest {

    @Test
    fun `protagonist variants share one cast key`() {
        assertEquals("You", Speaker.castKey("You"))
        assertEquals("You", Speaker.castKey("You A"))
        assertEquals("You", Speaker.castKey("You, at the door"))
        assertEquals("You", Speaker.castKey("You (job track)"))
    }

    @Test
    fun `companion and announcement variants share one cast key`() {
        assertEquals("Companion", Speaker.castKey("`{companion}`"))
        assertEquals("Companion", Speaker.castKey("`{companion}`, supermarket"))
        assertEquals("Companion", Speaker.castKey("`Lena` (message)", "Lena"))
        assertEquals("Companion", Speaker.castKey("`Lena`, supermarket", "Lena"))
        assertEquals("Announcement", Speaker.castKey("Announcement, station speakers"))
    }

    @Test
    fun `templated companion names map to Companion`() {
        assertEquals("Companion", Speaker.castKey("Lena", "Lena"))
        assertEquals("Companion", Speaker.castKey("Lena, supermarket", "Lena"))
        assertEquals("Companion", Speaker.castKey("Lena (message)", "Lena"))
        assertEquals("Clerk", Speaker.castKey("Clerk", "Lena"))
        assertEquals("You", Speaker.castKey("You, at the door", "Lena"))
    }

    @Test
    fun `other roles keep their own name`() {
        assertEquals("Clerk", Speaker.castKey("Clerk"))
        assertEquals("Lead / lecturer", Speaker.castKey("  Lead / lecturer "))
    }

    @Test
    fun `fallback pitches are gentle and anchored`() {
        assertEquals(1.0f, Speaker.pitchForKey("You"))
        assertEquals(1.1f, Speaker.pitchForKey("Companion"))
        assertEquals(0.9f, Speaker.pitchForKey("Announcement"))
        val gentle = setOf(0.9f, 0.95f, 1.0f, 1.05f, 1.1f)
        for (role in MAIN_CAST) {
            assertTrue(role.key, Speaker.pitchForKey(role.key) in gentle)
        }
    }

    @Test
    fun `main cast keys are normalised already`() {
        for (role in MAIN_CAST) {
            assertEquals(role.key, Speaker.castKey(role.key))
        }
    }
}
