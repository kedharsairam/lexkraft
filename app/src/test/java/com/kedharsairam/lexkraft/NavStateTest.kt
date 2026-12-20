package com.kedharsairam.lexkraft

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The back-stack contract, extracted from MainActivity so it can be
 * pinned by tests instead of by memory: destination priority, section
 * popping, and push/pop direction for transitions.
 */
class NavStateTest {

    @Test
    fun `creator outranks everything, then settings, meter, unit, home`() {
        val all = NavState(settingsSection = "voice", showProgress = true, openUnit = 3)
        assertEquals(Dest.SettingsDest("voice"), all.dest(24, hasReport = true))
        assertEquals(Dest.Meter, all.copy(settingsSection = null).dest(24, hasReport = true))
        assertEquals(Dest.UnitDest(3), all.copy(settingsSection = null, showProgress = false).dest(24, hasReport = true))
        assertEquals(Dest.Home, NavState().dest(24, hasReport = true))
        assertEquals(Dest.Creator, NavState(showCreator = true, settingsSection = "voice").dest(24, true))
    }

    @Test
    fun `meter needs a report and unit index must be in range`() {
        assertEquals(Dest.Home, NavState(showProgress = true).dest(24, hasReport = false))
        assertEquals(Dest.Home, NavState(openUnit = 24).dest(24, hasReport = true))
        assertEquals(Dest.Home, NavState(openUnit = -1).dest(24, hasReport = true))
        assertEquals(Dest.UnitDest(23), NavState(openUnit = 23).dest(24, hasReport = true))
    }

    @Test
    fun `back pops sub-settings to root, root closes settings`() {
        val sub = NavState(settingsSection = "licences")
        assertEquals("root", sub.onBack(24, true).settingsSection)
        assertEquals(null, NavState(settingsSection = "root").onBack(24, true).settingsSection)
    }

    @Test
    fun `back closes meter and unit, home is unchanged`() {
        assertEquals(false, NavState(showProgress = true).onBack(24, true).showProgress)
        assertEquals(-1, NavState(openUnit = 5).onBack(24, true).openUnit)
        assertEquals(NavState(), NavState().onBack(24, true))
        assertEquals(false, NavState(showCreator = true).onBack(24, true).showCreator)
    }

    @Test
    fun `depth orders pushes above their parents`() {
        assertTrue(isForward(Dest.Home, Dest.UnitDest(0)))
        assertTrue(isForward(Dest.Home, Dest.Meter))
        assertTrue(isForward(Dest.SettingsDest("root"), Dest.SettingsDest("voice")))
        assertFalse(isForward(Dest.UnitDest(0), Dest.Home))
        assertFalse(isForward(Dest.SettingsDest("voice"), Dest.SettingsDest("root")))
        assertFalse(isForward(Dest.Home, Dest.Home))
        // Settings root and Home are same-depth (fade, no slide fight).
        assertFalse(isForward(Dest.Home, Dest.SettingsDest("root")))
        assertFalse(isForward(Dest.SettingsDest("root"), Dest.Home))
    }

    @Test
    fun `saver encoding round-trips nav state for process-death restore`() {
        val original = NavState(settingsSection = "voice", showProgress = true, openUnit = 7, showCreator = true)
        assertEquals(original, decodeNavState(original.encode()))
        // Null section survives too (empty-string sentinel).
        assertEquals(NavState(), decodeNavState(NavState().encode()))
        assertEquals("root", decodeNavState(NavState(settingsSection = "root").encode()).settingsSection)
    }

    @Test
    fun `openers set exactly their own field`() {
        val s = NavState()
        assertEquals("root", s.openSettings().settingsSection)
        assertEquals("privacy", s.openSettings("privacy").settingsSection)
        assertTrue(s.openMeter().showProgress)
        assertEquals(7, s.openUnitAt(7).openUnit)
        assertEquals(-1, s.openUnitAt(7).closeUnit().openUnit)
        // Opening an episode from a settings sub-page (story map,
        // level check) must leave settings, which outrank units.
        val fromSettings = NavState(settingsSection = "storymap").openUnitAt(13)
        assertEquals(null, fromSettings.settingsSection)
        assertEquals(Dest.UnitDest(13), fromSettings.dest(48, hasReport = true))
    }
}
