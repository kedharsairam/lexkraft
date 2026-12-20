package com.kedharsairam.lexkraft

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver

/**
 * Navigation destinations for the single-activity back stack.
 *
 * Settings is a stack of its own (root + sections); the meter is a pushed
 * page from Units; a unit leaf is a pushed page with its own tab state
 * kept beside this (openLeaf lives in the composition). Priority when
 * several are somehow set: settings > meter > unit > home, closest to
 * the learner's last tap wins, matching the pre-extraction behaviour.
 */
sealed interface Dest {
    data object Home : Dest
    data class UnitDest(val index: Int) : Dest
    data object Meter : Dest
    data class SettingsDest(val section: String) : Dest
    data object Creator : Dest
    data object Review : Dest
    data object Session : Dest
    data object Phrases : Dest
}

/** Stack depth for slide-direction: pushes move forward, pops back. */
fun Dest.depth(): Int = when (this) {
    Dest.Creator -> 0
    Dest.Review -> 0
    Dest.Session -> 0
    Dest.Phrases -> 0
    is Dest.UnitDest -> 1
    Dest.Meter -> 1
    is Dest.SettingsDest -> if (section == "root") 0 else 1
    Dest.Home -> 0
}

/** True when navigating from [from] to [to] is a push rather than a pop. */
fun isForward(from: Dest, to: Dest): Boolean = to.depth() > from.depth()

data class NavState(
    val settingsSection: String? = null,
    val showProgress: Boolean = false,
    val openUnit: Int = -1,
    val showCreator: Boolean = false,
    val showReview: Boolean = false,
    val showPhrases: Boolean = false,
    val showSession: Boolean = false,
) {
    fun dest(unitCount: Int, hasReport: Boolean): Dest = when {
        showCreator -> Dest.Creator
        settingsSection != null -> Dest.SettingsDest(settingsSection)
        showReview -> Dest.Review
        showSession -> Dest.Session
        showPhrases -> Dest.Phrases
        showProgress && hasReport -> Dest.Meter
        openUnit in 0 until unitCount -> Dest.UnitDest(openUnit)
        else -> Dest.Home
    }

    /**
     * System-back target. Sub-settings pop to the settings root, the root
     * closes settings, meter/unit close to the trail, Home stays Home
     * (the activity's BackHandler is disabled there and back exits).
     */
    fun onBack(unitCount: Int, hasReport: Boolean): NavState = when (val d = dest(unitCount, hasReport)) {
        Dest.Creator -> copy(showCreator = false)
        Dest.Review -> copy(showReview = false)
        Dest.Session -> copy(showSession = false)
        Dest.Phrases -> copy(showPhrases = false)
        is Dest.SettingsDest -> copy(settingsSection = if (d.section == "root") null else "root")
        Dest.Meter -> copy(showProgress = false)
        is Dest.UnitDest -> copy(openUnit = -1)
        Dest.Home -> this
    }

    fun openSettings(section: String = "root"): NavState = copy(settingsSection = section)

    fun openMeter(): NavState = copy(showProgress = true)

    fun closeMeter(): NavState = copy(showProgress = false)

    /**
     * Opens a unit from anywhere, including Settings sub-pages
     * (story map, level check): leaves settings and the tab
     * destinations behind, since settings outrank units in [dest].
     */
    fun openUnitAt(index: Int): NavState = copy(
        openUnit = index,
        settingsSection = null,
        showProgress = false,
        showReview = false,
        showPhrases = false,
        showSession = false,
    )

    fun closeUnit(): NavState = copy(openUnit = -1)

    fun openCreator(): NavState = copy(showCreator = true)

    fun closeCreator(): NavState = copy(showCreator = false)

    fun openReview(): NavState = copy(showReview = true, showPhrases = false, showSession = false)

    fun openPhrases(): NavState = copy(showPhrases = true, showReview = false, showSession = false)

    fun openSession(): NavState = copy(showSession = true, showReview = false, showPhrases = false)

    fun goHomeTab(): NavState = copy(showReview = false, showPhrases = false, showSession = false)
}

/** Saveable-state encoding (process-death safe); section null <-> "" sentinel. */
internal fun NavState.encode(): List<Any> =
    listOf(settingsSection ?: "", showProgress, openUnit, showCreator, showReview, showPhrases, showSession)

internal fun decodeNavState(saved: List<Any>): NavState = NavState(
    settingsSection = (saved[0] as String).ifEmpty { null },
    showProgress = saved[1] as Boolean,
    openUnit = saved[2] as Int,
    showCreator = saved.getOrNull(3) as? Boolean ?: false,
    showReview = saved.getOrNull(4) as? Boolean ?: false,
    showPhrases = saved.getOrNull(5) as? Boolean ?: false,
    showSession = saved.getOrNull(6) as? Boolean ?: false,
)

val NavStateSaver: Saver<MutableState<NavState>, List<Any>> = Saver(
    save = { it.value.encode() },
    restore = { mutableStateOf(decodeNavState(it)) },
)
