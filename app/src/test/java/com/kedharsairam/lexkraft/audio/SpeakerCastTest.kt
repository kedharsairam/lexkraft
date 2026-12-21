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
        assertEquals(0.85f, Speaker.pitchForKey("Neighbour"))
        assertEquals(1.15f, Speaker.pitchForKey("Newcomer"))
        assertEquals(1.1f, Speaker.pitchForKey("Friend"))
        val gentle = setOf(0.85f, 0.9f, 0.95f, 1.0f, 1.05f, 1.1f, 1.15f)
        for (role in MAIN_CAST) {
            assertTrue(role.key, Speaker.pitchForKey(role.key) in gentle)
        }
    }

    @Test
    fun `pitch profile pairs protagonist and companion by gender`() {
        assertEquals(1.12f to 0.88f, Speaker.pitchProfileForGender("Female"))
        assertEquals(0.88f to 1.12f, Speaker.pitchProfileForGender("Male"))
        assertEquals(1.0f to 1.05f, Speaker.pitchProfileForGender("Non-binary"))
        assertEquals(1.0f to 1.05f, Speaker.pitchProfileForGender(null))
    }

    @Test
    fun `creator pitch profile drives protagonist and companion`() {
        assertEquals(1.12f, Speaker.pitchForKey("You", protagonistPitch = 1.12f, companionPitch = 0.88f))
        assertEquals(0.88f, Speaker.pitchForKey("Companion", protagonistPitch = 1.12f, companionPitch = 0.88f))
        assertEquals(0.88f, Speaker.pitchForKey("You", protagonistPitch = 0.88f, companionPitch = 1.12f))
        assertEquals(1.12f, Speaker.pitchForKey("Companion", protagonistPitch = 0.88f, companionPitch = 1.12f))
    }

    @Test
    fun `main cast keys are normalised already`() {
        for (role in MAIN_CAST) {
            assertEquals(role.key, Speaker.castKey(role.key))
        }
    }
}
