package com.mj.yaja.ui.screens

import org.junit.Assert.*
import org.junit.Test

class HomeEntryReorderTest {
    private val entries = listOf(HomeEntryListItem(10L, "same"), HomeEntryListItem(20L, "same"), HomeEntryListItem(30L, "other"))

    @Test fun movesByKeyEvenWithNonEntryRowsBeforeEntries() {
        assertEquals(listOf(20L, 30L, 10L), moveHomeEntry(entries, 10L, 30L).map { it.id })
        assertEquals(listOf(30L, 10L, 20L), moveHomeEntry(entries, 30L, 10L).map { it.id })
    }
    @Test fun ignoresRevisitAndSpacerRows() {
        assertSame(entries, moveHomeEntry(entries, "revisits", 20L))
        assertSame(entries, moveHomeEntry(entries, 10L, "spacer"))
    }
    @Test fun preservesDuplicateTextEntries() {
        assertEquals(listOf(20L, 10L, 30L), moveHomeEntry(entries, 10L, 20L).map { it.id })
    }
}
