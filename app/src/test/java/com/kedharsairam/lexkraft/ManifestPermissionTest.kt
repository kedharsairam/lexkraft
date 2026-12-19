package com.kedharsairam.lexkraft

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * The permission contract, pinned: exactly one permission (INTERNET,
 * for the user-triggered update check). Any future permission added
 * to the manifest must be a deliberate, reviewed change here first.
 */
class ManifestPermissionTest {

    @Test
    fun `manifest declares exactly the INTERNET permission`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val permissions = Regex("""android:name="(android\.permission\.[A-Z_]+)\"""")
            .findAll(manifest)
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(setOf("android.permission.INTERNET"), permissions)
    }
}
