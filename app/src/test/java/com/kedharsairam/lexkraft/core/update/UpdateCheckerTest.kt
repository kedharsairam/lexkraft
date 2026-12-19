package com.kedharsairam.lexkraft.core.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun `newer minor and patch versions are detected`() {
        assertTrue(isNewerVersion("v0.2.0", "0.1.0"))
        assertTrue(isNewerVersion("v0.1.1", "0.1.0"))
        assertTrue(isNewerVersion("v1", "0.9.9"))
        assertTrue(isNewerVersion("0.10.0", "0.9.9"))
    }

    @Test
    fun `equal and older versions are not newer`() {
        assertFalse(isNewerVersion("v0.1.0", "0.1.0"))
        assertFalse(isNewerVersion("0.1.0", "0.1.0"))
        assertFalse(isNewerVersion("v0.0.9", "0.1.0"))
        assertFalse(isNewerVersion("v0.1", "0.1.0"))
    }
}
