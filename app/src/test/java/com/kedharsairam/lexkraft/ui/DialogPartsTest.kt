package com.kedharsairam.lexkraft.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DialogPartsTest {

    @Test
    fun `avatar initials take first letters of first two words`() {
        assertEquals("S", avatarInitials("Staff"))
        assertEquals("Y", avatarInitials("You"))
        assertEquals("LL", avatarInitials("Lead / lecturer"))
        assertEquals("CF", avatarInitials("Colleague / fellow student"))
        assertEquals("LM", avatarInitials("Lena (message)"))
        assertEquals("?", avatarInitials(""))
        assertEquals("?", avatarInitials("  /  "))
    }
}
