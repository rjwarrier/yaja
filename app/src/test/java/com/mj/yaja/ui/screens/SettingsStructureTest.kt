package com.mj.yaja.ui.screens

import org.junit.Assert.*
import org.junit.Test

class SettingsStructureTest {
    @Test fun everySearchDestinationIsReachableFromSettingsHome() {
        val destinations = SettingsStructure.purposes.flatMap { it.categories }.map { it.destination }
        assertEquals(destinations.size, destinations.distinct().size)
        val reachable = destinations.toSet() + setOf(SettingsDestinationId.PRIVACY_DASHBOARD,
            SettingsDestinationId.VERSION_HISTORY, SettingsDestinationId.TASKER_CONFIGURATION, SettingsDestinationId.REBUILD_TOOLS, SettingsDestinationId.APP_LOG_CONFIGURATION, SettingsDestinationId.SHORTCODES_CONFIGURATION)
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

    @Test fun secondarySettingsSearchOpensTheirConfigurationPage() {
        val expected = mapOf(SettingsSearchEntryId.VERSIONS_KEPT to SettingsDestinationId.VERSION_HISTORY,
            SettingsSearchEntryId.VERSION_RETENTION to SettingsDestinationId.VERSION_HISTORY,
            SettingsSearchEntryId.TASKER_EVENTS to SettingsDestinationId.TASKER_CONFIGURATION,
            SettingsSearchEntryId.TASKER_TEXT to SettingsDestinationId.TASKER_CONFIGURATION,
            SettingsSearchEntryId.REBUILD_CACHE to SettingsDestinationId.REBUILD_TOOLS,
            SettingsSearchEntryId.APP_LOG to SettingsDestinationId.APP_LOG_CONFIGURATION,
            SettingsSearchEntryId.SHORTCODES to SettingsDestinationId.SHORTCODES_CONFIGURATION)
        expected.forEach { (id, destination) ->
            val entry = SettingsSearchRegistry.entriesByName.getValue(id.name)
            assertEquals(destination, (entry.action as SettingsSearchAction.OpenDestination).destination)
        }
    }
}
