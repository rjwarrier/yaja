package com.mj.yaja.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TextMetricsTest {
    @Test
    fun hiddenMetadataIsNotCountedAsWords() {
        assertEquals(2, countWordsIgnoringChecklistMarkers("<!--time:13:04-->\nTwo words"))
        assertEquals(2, countWordsIgnoringChecklistMarkers("<!--time:13:03, added on 31-Dec-2026-->\nTwo words"))
        assertEquals(0, countWordsIgnoringChecklistMarkers("<!--time:09:00-->"))
    }

    @Test
    fun visibleTextAndTasksStillCount() {
        assertEquals(3, countWordsIgnoringChecklistMarkers("- [x] call home"))
        assertEquals(5, countWordsIgnoringChecklistMarkers(listOf("one two", "<!--time:10:00-->three four five")))
    }
}
