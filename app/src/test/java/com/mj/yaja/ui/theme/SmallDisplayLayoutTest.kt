package com.mj.yaja.ui.theme

import com.mj.yaja.data.DayHeaderMode
import org.junit.Assert.*
import org.junit.Test

class SmallDisplayLayoutTest {
    @Test fun smallDisplayCompactsFullHeaderAndPreservesHidden() {
        assertEquals(DayHeaderMode.COMPACT, effectiveDayHeaderMode(DayHeaderMode.FULL, true))
        assertEquals(DayHeaderMode.HIDDEN, effectiveDayHeaderMode(DayHeaderMode.HIDDEN, true))
        assertEquals(DayHeaderMode.FULL, effectiveDayHeaderMode(DayHeaderMode.FULL, false))
    }
    @Test fun choicesStackForNarrowOrLargeTextLayouts() {
        assertTrue(stackSettingsChoices(true, 288f, 1f))
        assertTrue(stackSettingsChoices(true, 440f, 1.5f))
        assertFalse(stackSettingsChoices(true, 440f, 1f))
        assertFalse(stackSettingsChoices(false, 288f, 1f))
    }
}
