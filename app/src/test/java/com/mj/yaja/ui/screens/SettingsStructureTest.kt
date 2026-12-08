package com.mj.yaja.ui.screens

import org.junit.Assert.*
import org.junit.Test

class SettingsStructureTest {
    @Test fun everySearchDestinationIsReachableFromSettingsHome() {
        val destinations = SettingsStructure.purposes.flatMap { it.categories }.map { it.destination }
        assertEquals(destinations.size, destinations.distinct().size)
        val reachable = destinations.toSet() + SettingsDestinationId.PRIVACY_DASHBOARD
        assertTrue(SettingsSearchRegistry.entries.all {
            (it.action as SettingsSearchAction.OpenDestination).destination in reachable
        })
        assertEquals(SettingsDestinationId.JOURNAL_EXPERIENCE, destinations.first())
        assertEquals(SettingsDestinationId.HELP_ABOUT, destinations.last())
    }

    @Test fun movedSettingsHaveOnePrimaryHomeAndKeepTheirStableIds() {
        val entries = SettingsSearchRegistry.entries.associateBy { it.id }
        listOf(SettingsSearchEntryId.FIRST_DAY_OF_WEEK, SettingsSearchEntryId.DATE_ORDER,
            SettingsSearchEntryId.DATE_KEYWORDS).forEach {
            assertEquals(SettingsDestinationId.LANGUAGE,
                (entries.getValue(it).action as SettingsSearchAction.OpenDestination).destination)
        }
        assertEquals(SettingsDestinationId.APPEARANCE,
            (entries.getValue(SettingsSearchEntryId.ANIMATIONS).action as SettingsSearchAction.OpenDestination).destination)
        assertEquals(SettingsSearchEntryId.entries.toSet(), entries.keys)
    }
}
