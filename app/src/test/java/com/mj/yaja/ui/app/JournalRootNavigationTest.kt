package com.mj.yaja.ui.app

import com.mj.yaja.data.DefaultScreenPreference
import com.mj.yaja.ui.navigation.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JournalRootNavigationTest {
    private fun root(preference: DefaultScreenPreference, vararg stack: String) =
        journalRootRoute(preference) { it in stack }

    @Test
    fun onlyATabDirectlyOnTheRootIsRemembered() {
        assertEquals(true, shouldKeepTab("calendar", "dashboard", "dashboard"))
        // Another screen on top, or the root itself, must not be brought back in a tab's place.
        assertEquals(false, shouldKeepTab(Route.AddEntry.path, "calendar", "dashboard"))
        assertEquals(false, shouldKeepTab("calendar", "home", "dashboard"))
        assertEquals(false, shouldKeepTab("home", "dashboard", "dashboard"))
        assertEquals(false, shouldKeepTab(Route.PinLock.path, null, "dashboard"))
    }

    @Test
    fun dashboardIsRootWhenAppOpenedOnIt() {
        assertEquals("dashboard", root(DefaultScreenPreference.HOME, "dashboard", "calendar"))
        assertEquals("dashboard", root(DefaultScreenPreference.HOME, "dashboard", "home"))
    }

    @Test
    fun todayStaysRootWhenDashboardWasOpenedAboveIt() {
        assertEquals("home", root(DefaultScreenPreference.TODAY, "home", "dashboard"))
    }

    @Test
    fun fallsBackToWhicheverJournalScreenIsOpen() {
        assertEquals("home", root(DefaultScreenPreference.HOME, "home"))
        assertEquals("dashboard", root(DefaultScreenPreference.TODAY, "dashboard"))
        assertNull(root(DefaultScreenPreference.HOME, "pin_lock"))
    }

    @Test
    fun journalTabMatchesTheScreenOnShowOrTheOneItOpens() {
        val home = DefaultScreenPreference.HOME
        val today = DefaultScreenPreference.TODAY
        assertEquals(true, journalTabShowsHome("dashboard", today))
        assertEquals(false, journalTabShowsHome("home", home))
        assertEquals(true, journalTabShowsHome("calendar", home))
        assertEquals(false, journalTabShowsHome("calendar", today))
    }

    @Test
    fun onlyThePinAndOnboardingScreensGateTheJournal() {
        assertEquals(listOf(true, true), listOf("PinLock", "Onboarding").map {
            isGateRoute(if (it == "PinLock") Route.PinLock.path else Route.Onboarding.path)
        })
        assertEquals(false, isGateRoute(Route.Dashboard.path))
        assertEquals(false, isGateRoute(null))
    }

    @Test
    fun widgetsWaitForTheLockAndForSavesToFinish() {
        val editor = Route.AddEntry.path
        assertEquals(true, canOpenExternally(locked = false, route = editor, saving = false))
        assertEquals(false, canOpenExternally(locked = true, route = editor, saving = false))
        assertEquals(false, canOpenExternally(locked = false, route = editor, saving = true))
        assertEquals(false, canOpenExternally(locked = false, route = Route.PinLock.path, saving = false))
        assertEquals(true, canOpenExternally(locked = false, route = Route.Dashboard.path, saving = false))
    }

    @Test
    fun onlyAnUnsavedOpenEntryIsAskedAbout() {
        assertEquals(true, wouldDiscardDraft(Route.AddEntry.path, unsaved = true))
        assertEquals(false, wouldDiscardDraft(Route.AddEntry.path, unsaved = false))
        assertEquals(false, wouldDiscardDraft(Route.Dashboard.path, unsaved = true))
    }
}
