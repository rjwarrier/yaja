package com.mj.yaja.ui.app

import androidx.navigation.NavHostController
import com.mj.yaja.data.DefaultScreenPreference
import com.mj.yaja.ui.navigation.Route

internal fun DefaultScreenPreference.rootRoute(): String =
    if (this == DefaultScreenPreference.HOME) Route.Dashboard.path else Route.Home.path

/** Screens that stand in front of the journal. Nothing may open over them or slide out from them. */
internal fun isGateRoute(route: String?): Boolean =
    route == Route.PinLock.path || route == Route.Onboarding.path

/** Set on Add Entry's back stack entry, so they survive the PIN screen and a restart with the draft. */
internal const val DRAFT_UNSAVED_KEY = "draft_unsaved"
internal const val DRAFT_SAVING_KEY = "draft_saving"

/** Whether a widget may open something now: not over a gate screen, nor halfway through a save. */
internal fun canOpenExternally(locked: Boolean, route: String?, saving: Boolean): Boolean =
    !locked && !isGateRoute(route) && !(route == Route.AddEntry.path && saving)

/** Whether opening something else would throw away what is being written. */
internal fun wouldDiscardDraft(route: String?, unsaved: Boolean): Boolean =
    route == Route.AddEntry.path && unsaved

/**
 * Whether the shared Journal tab stands for Home (house) rather than a day (open book): the one on
 * screen, or from any other tab the one tapping it will open.
 */
internal fun journalTabShowsHome(currentRoute: String?, preference: DefaultScreenPreference): Boolean =
    when (currentRoute) {
        Route.Dashboard.path -> true
        Route.Home.path -> false
        else -> preference.rootRoute() == Route.Dashboard.path
    }

/**
 * The journal screen everything else is stacked on: the Default Screen when it is on the back
 * stack, otherwise whichever of Dashboard/Today is. Null before either has been opened, such as
 * behind the PIN lock. The graph's start destination can't stand in for this, because it is the
 * PIN screen whenever a PIN is set.
 */
internal fun journalRootRoute(
    preference: DefaultScreenPreference,
    isOnBackStack: (String) -> Boolean
): String? =
    listOf(preference.rootRoute(), Route.Dashboard.path, Route.Home.path).firstOrNull(isOnBackStack)

internal fun NavHostController.journalRootRoute(preference: DefaultScreenPreference): String? =
    journalRootRoute(preference) { route -> runCatching { getBackStackEntry(route) }.isSuccess }

/**
 * Opens [route] directly above the journal root, so Back always returns there. Popping to a fixed
 * "home" was silently ignored when the app had opened on the Dashboard, and every tab piled up.
 */
internal fun NavHostController.navigateFromRoot(route: String, preference: DefaultScreenPreference) {
    val root = journalRootRoute(preference)
    val leaving = currentBackStackEntry?.destination?.route
    val keepTab = root != null && shouldKeepTab(leaving, previousBackStackEntry?.destination?.route, root)
    navigate(route) {
        launchSingleTop = true
        restoreState = route in REMEMBERED_TABS
        // The root itself is only uncovered, so it is still where it was left.
        if (root != null) popUpTo(root) { saveState = keepTab }
    }
}

/** Tabs that come back scrolled and filtered as they were left. */
private val REMEMBERED_TABS = setOf(
    Route.Calendar.path,
    Route.Lookback.path,
    Route.Statistics.path,
    Route.Todos.path,
    Route.Keywords.path
)

/**
 * Whether the tab being left may be remembered: only when it lies directly on the root. Anything
 * opened on top would be saved with it and come back in place of the tab, an unsaved draft included.
 */
internal fun shouldKeepTab(leaving: String?, below: String?, root: String): Boolean =
    leaving in REMEMBERED_TABS && below == root
