package com.mj.yaja.ui.screens

import androidx.compose.ui.graphics.Color
import com.mj.yaja.R
import com.mj.yaja.data.EventItem
import com.mj.yaja.data.TodoItem
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardSupportTest {
    @Test
    fun everyGreyFillGetsReadableText() {
        for (level in 0..255) {
            val fill = Color(level, level, level)
            assertTrue("grey $level", contrastRatio(readableOn(fill, listOf(Color.Gray)), fill) >= 4.5f)
        }
    }

    @Test
    fun themeColourIsKeptWhenItReads() {
        assertEquals(Color.Yellow, readableOn(Color.Black, listOf(Color.Yellow, Color.White)))
    }

    @Test
    fun blankPageGreetingsAreOnlyForUnwrittenDays() {
        val pool = intArrayOf(
            R.string.dashboard_greeting_morning,
            R.string.dashboard_greeting_morning_alt7,
            R.string.dashboard_greeting_morning_alt14
        )
        assertEquals(listOf(R.string.dashboard_greeting_morning), greetingsFor(pool, hasTodayEntry = true))
        assertEquals(pool.toList(), greetingsFor(pool, hasTodayEntry = false))
    }

    private val today = LocalDate.of(2027, 1, 1)
    private fun todo(day: Long, text: String, checked: Boolean = false) =
        TodoItem(today.plusDays(day), 0, 0, text, checked)
    private fun event(day: Long, text: String) =
        EventItem(date = today.plusDays(day), entryIndex = 0, displayText = text)

    @Test
    fun agendaLeadsWithLatestOverdueThenWhatIsNext() {
        val agenda = buildDashboardAgenda(
            todos = listOf(todo(-30, "old"), todo(-2, "late"), todo(-1, "done", checked = true), todo(4, "task")),
            events = listOf(event(-1, "past"), event(10, "edge"), event(11, "too far"), event(3, "soon")),
            today = today
        )
        assertEquals(listOf("late", "soon"), agenda.shown.map { it.text })
        assertEquals(3, agenda.moreCount)
    }

    @Test
    fun agendaIsEmptyWithNothingAhead() {
        assertEquals(DashboardAgenda(emptyList(), 0), buildDashboardAgenda(emptyList(), emptyList(), today))
    }

    @Test
    fun eventTimeIsTidiedOnlyAtTheStart() {
        assertEquals("18:00 · Dinner", tidyEventTime("18:00 : Dinner"))
        assertEquals("6:30 pm · Dinner", tidyEventTime("6:30 pm - Dinner"))
        assertEquals("Dinner at 18:00 : maybe", tidyEventTime("Dinner at 18:00 : maybe"))
        assertEquals("18:00 Dinner", tidyEventTime("18:00 Dinner"))
    }

    @Test
    fun timeRangesAreLeftAlone() {
        assertEquals("10:30 - 11:30 Standup", tidyEventTime("10:30 - 11:30 Standup"))
        assertEquals("4:30 pm - 5 pm Call", tidyEventTime("4:30 pm - 5 pm Call"))
    }

    @Test
    fun sameDayEventsFollowTheClock() {
        val day = LocalDate.of(2027, 1, 1)
        val events = listOf("18:00 Dinner", "9 am Walk", "12:15 pm Lunch").mapIndexed { i, text ->
            EventItem(day, i, mentionedTime = com.mj.yaja.data.extractMentionedEventTime(text), displayText = text)
        }
        assertEquals(
            listOf("9 am Walk", "12:15 pm Lunch", "18:00 Dinner"),
            buildDashboardAgenda(emptyList(), events, day, maxShown = 3).shown.map { it.text }
        )
        assertEquals(0, eventMinutes("12 AM"))
    }

    @Test
    fun streakGoalMovesOnOnceReached() {
        assertEquals(7, nextStreakGoal(1))
        assertEquals(365, nextStreakGoal(315))
        assertEquals(730, nextStreakGoal(365))
        assertEquals(1095, nextStreakGoal(730))
    }
}
