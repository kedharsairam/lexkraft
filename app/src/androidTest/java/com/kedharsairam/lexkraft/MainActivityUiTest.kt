package com.kedharsairam.lexkraft

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

/**
 * End-to-end UI journey through the real MainActivity, in order:
 * gate -> Units -> leaf mark-done -> Settings/palette -> Voice -> Meter.
 *
 * One ordered journey (not isolated tests) because the app is a single
 * back-stack: each step starts from wherever the previous one legitimately
 * left the UI, and navigation home goes through the real system-back path.
 * Helpers are state-tolerant (fresh install shows the gate; a re-run on a
 * used install starts on Units with leaf 1 already done) so the suite
 * passes both on a clean emulator and repeatedly on a developer device.
 * The LexViewModel intentionally survives activity recreation, so prefs
 * clearing alone cannot reset in-memory state, the helpers cope with
 * either world instead of fighting the architecture.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class MainActivityUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    // No @Before state clearing: the ViewModel (by design) survives
    // activity recreation, so clearing prefs mid-run would desync the
    // store from in-memory state and strand tests at the gate. The
    // helpers below are written to pass from either a fresh install
    // (gate, nothing done, Mesh default) or a used install.

    private fun textExists(text: String, substring: Boolean = false): Boolean =
        composeRule.onAllNodesWithText(text, substring = substring)
            .fetchSemanticsNodes().isNotEmpty()

    private fun waitForText(text: String, substring: Boolean = false) {
        composeRule.waitUntil(timeoutMillis = 15_000) { textExists(text, substring) }
    }

    private fun pressBack() {
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    /** Gate on a fresh install, Units on a used one, end on Units either way. */
    private fun ensureOnUnits() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            textExists("Choose your", substring = true) || textExists("Your trail continues.")
        }
        if (textExists("Choose your", substring = true)) {
            composeRule.onNodeWithText("Deutsch").performClick()
            composeRule.waitUntil(timeoutMillis = 15_000) {
                textExists("Your trail continues.") || textExists("Begin the story")
            }
            if (textExists("Begin the story")) {
                composeRule.onNodeWithText("Begin the story").performScrollTo().performClick()
                waitForText("Your trail continues.")
            }
        }
        composeRule.onNodeWithText("Your trail continues.").assertIsDisplayed()
        // One-time hint card: dismiss it so later steps start clean.
        if (textExists("Got it")) {
            composeRule.onNodeWithText("Got it").performClick()
            composeRule.waitUntil(timeoutMillis = 15_000) { !textExists("Got it") }
        }
    }

    private fun goHome() {
        repeat(6) {
            if (textExists("Your trail continues.")) return
            // At the gate a back press would finish the activity (no
            // BackHandler is registered there), pick a language instead.
            if (textExists("Choose your", substring = true) || textExists("Begin the story")) {
                ensureOnUnits()
                return
            }
            pressBack()
        }
        waitForText("Your trail continues.")
    }

    @Test
    fun a01_gatePickGerman_landsOnUnits() {
        ensureOnUnits()
    }

    @Test
    fun a02_markingLeafDone_showsOnUnits() {
        goHome()
        // Episode 2, not 1: a manual persistence check may already
        // have marked Episode 1 Leaf 1 done on this device.
        composeRule.waitUntil(timeoutMillis = 15_000) { textExists("Das erste Ticket") }
        composeRule.onNodeWithText("Das erste Ticket").performScrollTo().performClick()
        // Fresh runs show "Done · next leaf"; re-runs (already done) "Next leaf".
        composeRule.waitUntil(timeoutMillis = 15_000) {
            textExists("Done · next leaf") || textExists("Next leaf")
        }
        val cta = if (textExists("Done · next leaf")) "Done · next leaf" else "Next leaf"
        waitForText("Leaf 1", substring = true)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Leaf 1", substring = true).assertIsDisplayed()
        // The CTA sits at the bottom of the leaf's scroll column.
        composeRule.onNodeWithText(cta).performScrollTo().performClick()
        waitForText("Leaf 2", substring = true)
        composeRule.onNodeWithText("Leaf 2", substring = true).assertIsDisplayed()

        pressBack()
        waitForText("Your trail continues.")
        composeRule.onNodeWithText("1/8", substring = true).assertIsDisplayed()
    }

    @Test
    fun a03_settingsRoot_paletteCapsuleAppliesInstantly() {
        goHome()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Voice & sound")
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        // Normalize first: Mesh selected regardless of any earlier run.
        composeRule.onNodeWithContentDescription("Mesh").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Mesh").assertIsSelected()
        composeRule.onNodeWithContentDescription("Ember").assertIsNotSelected()
        composeRule.onNodeWithContentDescription("Ember").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Ember").assertIsSelected()
        composeRule.onNodeWithContentDescription("Mesh").assertIsNotSelected()
    }

    @Test
    fun a04_voiceScreen_opensWithSyntheticCopy() {
        // Settings root is still open from a03; back out to it if needed.
        if (!textExists("Voice & sound")) {
            goHome()
            composeRule.onNodeWithContentDescription("Settings").performClick()
            waitForText("Voice & sound")
        }
        composeRule.onNodeWithText("Voice & sound").performClick()
        waitForText("synthetic voice that reads", substring = true)
        composeRule.onNodeWithText("Hear the voice").assertExists()
        pressBack()
        waitForText("APPEARANCE")
    }

    @Test
    fun a05_meterScreen_disclosesFrequencyOrderAssumption() {
        goHome()
        composeRule.onNodeWithText("reading meter", substring = true).performClick()
        waitForText("Reading progress")
        composeRule.onNodeWithText("Reading progress").assertIsDisplayed()
        // The disclosure sits at the bottom of the scroll column.
        composeRule.onNodeWithText("priced from the top of the frequency list", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        pressBack()
        waitForText("Your trail continues.")
    }

    @Test
    fun a06_resetProgressDialog_clearsLeafMarks() {
        goHome()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Delete all learning progress")
        // Danger zone is at the foot of the settings scroll column.
        composeRule.onNodeWithText("Delete all learning progress").performScrollTo()
        // Two "Reset progress" nodes here: the section label and the button.
        // Scroll the button itself into view (subtitle-first scrolling
        // leaves it just below the fold, where a tap lands nowhere).
        composeRule.onAllNodesWithText("Reset progress")[1].performScrollTo().performClick()
        waitForText("Reset all progress?")
        composeRule.onNodeWithText("Reset all progress?").assertIsDisplayed()
        // Three now (label, button, dialog confirm), the confirm is last.
        composeRule.onAllNodesWithText("Reset progress")[2].performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Reset all progress?")
                .fetchSemanticsNodes().isEmpty()
        }
        pressBack()
        waitForText("Your trail continues.")
        // a02 marked leaf 1 in this same run; after reset it must read 0/8.
        composeRule.onNodeWithText("Ankunft").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("1/8", substring = true)
                .fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("0/8", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun a07_languagePicker_soonLanguagesAreInert() {
        goHome()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Voice & sound")
        composeRule.onNodeWithText("Language").performClick()
        waitForText("Current")
        // a06 reset German progress; Spanish is also shipped and untouched,
        // so both available entries read Not started.
        composeRule.onAllNodesWithText("Not started", substring = true).assertCountEquals(2)
        // Only shipped courses are tappable: Français has no course yet,
        // so tapping it changes nothing (still on the picker, German current).
        composeRule.onNodeWithText("Français").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Current").assertExists()
        pressBack()
        waitForText("Voice & sound")
    }

    @Test
    fun a08_exitButton_asksBeforeClosing() {
        // a07 leaves us on the Settings root, where Exit lives.
        if (!textExists("Voice & sound")) {
            goHome()
            composeRule.onNodeWithContentDescription("Settings").performClick()
            waitForText("Voice & sound")
        }
        composeRule.onNodeWithContentDescription("Exit app").performClick()
        waitForText("Exit LexKraft?")
        composeRule.onNodeWithText("Exit LexKraft?").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Exit LexKraft?")
                .fetchSemanticsNodes().isEmpty()
        }
        // Cancelling leaves Settings untouched.
        composeRule.onNodeWithText("Voice & sound").assertIsDisplayed()
    }

    @Test
    fun a09_voiceScreen_tappingVoiceRowKeepsScreenWorking() {
        if (!textExists("Voice & sound")) {
            goHome()
            composeRule.onNodeWithContentDescription("Settings").performClick()
            waitForText("Voice & sound")
        }
        composeRule.onNodeWithText("Voice & sound").performClick()
        waitForText("synthetic voice that reads", substring = true)
        // Voice rows carry their kind ("On-device" / "Network") as title text.
        // Devices without installed voices simply have no rows to tap.
        val row = composeRule.onAllNodesWithText("On-device", substring = true)
            .fetchSemanticsNodes().isNotEmpty() ||
            composeRule.onAllNodesWithText("Network", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        if (row) {
            val target = if (composeRule.onAllNodesWithText("On-device", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
            ) {
                composeRule.onAllNodesWithText("On-device", substring = true)[0]
            } else {
                composeRule.onAllNodesWithText("Network", substring = true)[0]
            }
            target.performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithText("Hear the voice").assertExists()
    }

    @Test
    fun a10_rotation_keepsTrailAndState() {
        goHome()
        composeRule.onNodeWithText("Your trail continues.").assertIsDisplayed()
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your trail continues.").assertExists()
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your trail continues.").assertIsDisplayed()
    }

    @Test
    fun a11_recreate_restoresOpenUnitState() {
        // a10 leaves the device landscape-locked; pin portrait so the
        // Continue pill sits clear of the bottom bar for the tap.
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        composeRule.waitForIdle()
        goHome()
        // Episode 2: untouched by a02's leaf-marking, so it always opens on Leaf 1.
        composeRule.onNodeWithText("Continue", substring = true).performScrollTo().performClick()
        composeRule.waitForIdle()
        // Any leaf proves the unit opened; the exact leaf depends on prior marks.
        waitForText("Leaf", substring = true)
        // Activity recreation (what process death + restore looks like to
        // saved state): the open unit must come back, not the trail.
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        waitForText("Leaf", substring = true)
        composeRule.onNodeWithText("Leaf", substring = true).assertIsDisplayed()
        pressBack()
        waitForText("Your trail continues.")
    }

    @Test
    fun a12_checkForUpdates_showsResultDialog() {
        goHome()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Check for updates")
        composeRule.onNodeWithText("Check for updates").performScrollTo().performClick()
        // Network-dependent: accept checking, up-to-date, available or
        // failed states, then dismiss whatever result dialog appeared.
        composeRule.waitUntil(timeoutMillis = 25_000) {
            textExists("Checking for updates") ||
                textExists("You're up to date") ||
                textExists("Update available") ||
                textExists("Couldn't check for updates")
        }
        composeRule.waitUntil(timeoutMillis = 25_000) {
            textExists("You're up to date") ||
                textExists("Update available") ||
                textExists("Couldn't check for updates")
        }
        if (textExists("OK")) {
            composeRule.onNodeWithText("OK").performClick()
        } else {
            composeRule.onNodeWithText("Cancel").performClick()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Check for updates").assertExists()
    }
}
