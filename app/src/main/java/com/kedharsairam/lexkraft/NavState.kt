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
}

/** Stack depth for slide-direction: pushes move forward, pops back. */
fun Dest.depth(): Int = when (this) {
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
) {
    fun dest(unitCount: Int, hasReport: Boolean): Dest = when {
        settingsSection != null -> Dest.SettingsDest(settingsSection)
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
        is Dest.SettingsDest -> copy(settingsSection = if (d.section == "root") null else "root")
        Dest.Meter -> copy(showProgress = false)
        is Dest.UnitDest -> copy(openUnit = -1)
        Dest.Home -> this
    }

    fun openSettings(section: String = "root"): NavState = copy(settingsSection = section)

    fun openMeter(): NavState = copy(showProgress = true)

    fun closeMeter(): NavState = copy(showProgress = false)

    fun openUnitAt(index: Int): NavState = copy(openUnit = index)

    fun closeUnit(): NavState = copy(openUnit = -1)
}

/** Saveable-state saver (process-death safe); section null <-> "" sentinel. */
val NavStateSaver: Saver<MutableState<NavState>, List<Any>> = Saver(
    save = { listOf<Any>(it.value.settingsSection ?: "", it.value.showProgress, it.value.openUnit) },
    restore = { saved ->
        val section = saved[0] as String
        mutableStateOf(
            NavState(
                settingsSection = section.ifEmpty { null },
                showProgress = saved[1] as Boolean,
                openUnit = saved[2] as Int,
            )
        )
    },
)
