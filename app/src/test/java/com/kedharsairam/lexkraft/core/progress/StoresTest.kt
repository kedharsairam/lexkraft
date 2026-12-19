package com.kedharsairam.lexkraft.core.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Persistence semantics of the four on-device stores, against a fake
 * SharedPreferences. Beyond round-trips, these pin the pass-2 decision
 * that writes are synchronous commit()s, every save must land with
 * commit, never apply() (an abrupt kill must not lose a leaf mark).
 */
class StoresTest {

    @Test
    fun `progress round-trips and commits synchronously`() {
        val prefs = FakeSharedPreferences()
        val store = ProgressStore(prefs)
        assertEquals(emptySet<String>(), store.loadDone())

        store.saveDone(setOf("unit-01:1", "unit-01:2"))
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals(setOf("unit-01:1", "unit-01:2"), store.loadDone())

        store.saveDone(emptySet())
        assertEquals(emptySet<String>(), store.loadDone())
    }

    @Test
    fun `language defaults to null then round-trips`() {
        val prefs = FakeSharedPreferences()
        val store = LanguageStore(prefs)
        assertNull(store.load())

        store.save("de")
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals("de", store.load())
    }

    @Test
    fun `palette defaults to mesh and commits`() {
        val prefs = FakeSharedPreferences()
        val store = PaletteStore(prefs)
        assertEquals("mesh", store.load())

        store.save("ember")
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals("ember", store.load())
    }

    @Test
    fun `voice rate defaults to 1 and coerces into range on save and load`() {
        val prefs = FakeSharedPreferences()
        val store = VoiceStore(prefs)
        assertEquals(1.0f, store.loadRate(), 0.0f)

        store.saveRate(9.0f)
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals(1.5f, store.loadRate(), 0.0001f)

        store.saveRate(0.05f)
        assertEquals(0.5f, store.loadRate(), 0.0001f)
    }

    @Test
    fun `voice name saves, clears to null, and commits`() {
        val prefs = FakeSharedPreferences()
        val store = VoiceStore(prefs)
        assertNull(store.loadVoiceName())

        store.saveVoiceName("de-de-x-voice")
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals("de-de-x-voice", store.loadVoiceName())

        store.saveVoiceName(null)
        assertNull(store.loadVoiceName())
        assertTrue(prefs.lastWriteWasCommit == true)
    }

    @Test
    fun `legacy progress migrates once into the per-language store`() {
        val legacy = FakeSharedPreferences()
        val target = FakeSharedPreferences()
        legacy.edit().putStringSet("done_leaves", setOf("unit-01:1", "unit-01:2")).commit()

        ProgressStore.migrateLegacy(legacy, target)

        assertEquals(true, target.lastWriteWasCommit)
        assertEquals(setOf("unit-01:1", "unit-01:2"), ProgressStore(target).loadDone())
        // Legacy key cleared after the copy, so migration cannot re-run.
        assertEquals(emptySet<String>(), ProgressStore(legacy).loadDone())
    }

    @Test
    fun `migration never overwrites existing per-language progress`() {
        val legacy = FakeSharedPreferences()
        val target = FakeSharedPreferences()
        legacy.edit().putStringSet("done_leaves", setOf("unit-99:1")).commit()
        target.edit().putStringSet("done_leaves", setOf("unit-02:3")).commit()

        ProgressStore.migrateLegacy(legacy, target)

        assertEquals(setOf("unit-02:3"), ProgressStore(target).loadDone())
        // Legacy untouched when the target already has progress.
        assertEquals(setOf("unit-99:1"), ProgressStore(legacy).loadDone())
    }

    @Test
    fun `migration is a no-op when legacy is empty`() {
        val legacy = FakeSharedPreferences()
        val target = FakeSharedPreferences()

        ProgressStore.migrateLegacy(legacy, target)

        assertEquals(emptySet<String>(), ProgressStore(target).loadDone())
        assertNull(target.lastWriteWasCommit)
    }

    @Test
    fun `language hint seen flag round-trips and commits`() {
        val prefs = FakeSharedPreferences()
        val store = LanguageStore(prefs)
        assertEquals(false, store.hasSeenLanguageHint())

        store.markLanguageHintSeen()
        assertEquals(true, prefs.lastWriteWasCommit)
        assertEquals(true, store.hasSeenLanguageHint())
    }
}
