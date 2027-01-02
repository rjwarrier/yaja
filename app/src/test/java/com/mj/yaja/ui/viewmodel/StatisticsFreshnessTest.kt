package com.mj.yaja.ui.viewmodel

import com.mj.yaja.ui.screens.StatisticsPeriod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsFreshnessTest {

    private val monday = LocalDate.of(2026, 12, 7)
    private val tuesday = monday.plusDays(1)
    private val wednesday = monday.plusDays(2)

    private fun shouldLoad(
        lastPeriod: StatisticsPeriod = StatisticsPeriod.ALL_TIME,
        isSettling: Boolean = false,
        lastCompletedAt: Long = 1_000_000L
    ) =
        buildStatisticsLoadDecision(
            period = StatisticsPeriod.ALL_TIME,
            startDate = null,
            endDate = null,
            useMLKit = true,
            force = false,
            hasStats = true,
            isSettling = isSettling,
            lastRequestKey = buildStatisticsRequestKey(lastPeriod, null, null, useMLKit = true),
            now = 1_060_000L,
            lastCompletedAt = lastCompletedAt,
            freshnessMs = 600_000L
        ).shouldLoad

    @Test
    fun `reopening soon after a calculation does not repeat it`() {
        assertFalse(shouldLoad())
    }

    @Test
    fun `reopening while the calculation runs does not restart it`() {
        assertFalse(shouldLoad(isSettling = true, lastCompletedAt = 0L))
    }

    @Test
    fun `a failed or invalidated calculation is repeated`() {
        assertTrue(shouldLoad(lastCompletedAt = 0L))
    }

    @Test
    fun `reopening after another period recalculates all time`() {
        assertTrue(shouldLoad(lastPeriod = StatisticsPeriod.CURRENT_MONTH))
    }

    @Test
    fun `days added edited and removed since the analysis are found`() {
        val analyzed = mapOf(monday to listOf("a"), tuesday to listOf("b"))
        val current = mapOf(monday to listOf("a", "added later"), wednesday to listOf("c"))

        assertEquals(setOf(monday, tuesday, wednesday), findChangedStatisticsDates(analyzed, current))
    }

    @Test
    fun `equal entries reloaded from disk do not count as changed`() {
        val analyzed = mapOf(monday to listOf("a", "b"))
        val current = mapOf(monday to mutableListOf("a", "b"))

        assertEquals(emptySet<LocalDate>(), findChangedStatisticsDates(analyzed, current))
    }
}
