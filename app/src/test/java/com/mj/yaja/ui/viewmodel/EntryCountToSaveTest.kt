package com.mj.yaja.ui.viewmodel

import com.mj.yaja.ui.screens.StatisticsPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EntryCountToSaveTest {

    private fun toSave(
        period: StatisticsPeriod = StatisticsPeriod.ALL_TIME,
        counted: Int = 4677,
        savedAtStart: Int = 4670,
        savedNow: Int = savedAtStart
    ) = entryCountToSave(period, counted, savedAtStart, savedNow)

    @Test
    fun `a full count corrects the saved total in either direction`() {
        assertEquals(4677, toSave())
        assertEquals(4660, toSave(counted = 4660))
    }

    @Test
    fun `a full count fills in a total that was never saved`() {
        assertEquals(4677, toSave(savedAtStart = -1))
    }

    @Test
    fun `a count of part of the journal is not saved`() {
        StatisticsPeriod.entries.filter { it != StatisticsPeriod.ALL_TIME }
            .forEach { assertNull(toSave(period = it)) }
    }

    @Test
    fun `entries added or deleted during the count keep the saved total`() {
        assertNull(toSave(savedNow = 4671))
    }

    @Test
    fun `an empty or far lower count is not saved`() {
        assertNull(toSave(counted = 0))
        assertNull(toSave(counted = 3000))
    }

    @Test
    fun `a matching total is left alone`() {
        assertNull(toSave(counted = 4670))
    }
}
