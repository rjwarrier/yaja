package com.mj.yaja.bridge

import org.junit.Assert.assertEquals
import org.junit.Test

class JournalDayLanguagesTest {
    @Test
    fun looksOnlyAtDaysThatChanged() {
        val looked = mutableListOf<String>()
        val languages = JournalDayLanguages { text -> looked += text; if (text.startsWith("m")) "Malayalam" else "English" }
        val first = listOf("2026-01-01" to listOf("<!--time:09:00-->\nm1", "e1"), "2026-01-02" to listOf("e2"))
        assertEquals(mapOf("Malayalam" to 1, "English" to 2), languages.totals(first))

        looked.clear()
        assertEquals(mapOf("Malayalam" to 1, "English" to 2), languages.totals(first))
        assertEquals(emptyList<String>(), looked)

        // One day edited, one added.
        val edited = listOf(first[0], "2026-01-02" to listOf("m2"), "2026-01-03" to listOf("e3"))
        assertEquals(mapOf("Malayalam" to 2, "English" to 2), languages.totals(edited))
        assertEquals(listOf("m2", "e3"), looked)

        // A removed day stops counting.
        assertEquals(mapOf("English" to 1), languages.totals(listOf("2026-01-03" to listOf("e3"))))
    }
}
