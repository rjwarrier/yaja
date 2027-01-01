package com.mj.yaja.ui.app

import com.mj.yaja.data.DefaultScreenPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JournalRootNavigationTest {
    private fun root(preference: DefaultScreenPreference, vararg stack: String) =
        journalRootRoute(preference) { it in stack }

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
}
