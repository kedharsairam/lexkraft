package com.kedharsairam.lexkraft.core.progress

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewStoreTest {

    private val now = 1_700_000_000_000L
    private val dayMs = 24L * 60 * 60 * 1000L

    @Test
    fun `again restarts and returns in ten minutes`() {
        val state = nextReview(level = 4, good = false, nowMs = now)
        assertEquals(0, state.level)
        assertEquals(now + 10 * 60 * 1000L, state.dueMs)
    }

    @Test
    fun `good climbs the interval ladder`() {
        assertEquals(now + 1 * dayMs, nextReview(0, true, now).dueMs)
        assertEquals(now + 3 * dayMs, nextReview(1, true, now).dueMs)
        assertEquals(now + 7 * dayMs, nextReview(2, true, now).dueMs)
        assertEquals(now + 16 * dayMs, nextReview(3, true, now).dueMs)
        assertEquals(now + 35 * dayMs, nextReview(4, true, now).dueMs)
        assertEquals(now + 90 * dayMs, nextReview(5, true, now).dueMs)
    }

    @Test
    fun `good at the top stays at ninety days`() {
        val state = nextReview(level = 6, good = true, nowMs = now)
        assertEquals(6, state.level)
        assertEquals(now + 90 * dayMs, state.dueMs)
    }
}
