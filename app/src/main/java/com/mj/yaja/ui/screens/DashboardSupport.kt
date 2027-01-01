package com.mj.yaja.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.mj.yaja.R
import com.mj.yaja.data.EventItem
import com.mj.yaja.data.TodoItem
import java.time.LocalDate

/** How far ahead "upcoming" reaches. Shared by the dashboard and Todos so their counts agree. */
internal const val UPCOMING_HORIZON_DAYS = 10L

/** WCAG AA for body-size text. */
private const val MIN_TEXT_CONTRAST = 4.5f

/** Greetings that imply nothing has been written yet; skipped once today has an entry. */
private val UNWRITTEN_DAY_GREETINGS = setOf(
        R.string.dashboard_greeting_morning_alt,
        R.string.dashboard_greeting_morning_alt2,
        R.string.dashboard_greeting_morning_alt3,
        R.string.dashboard_greeting_morning_alt5,
        R.string.dashboard_greeting_morning_alt7,
        R.string.dashboard_greeting_morning_alt8,
        R.string.dashboard_greeting_morning_alt13,
        R.string.dashboard_greeting_morning_alt14,
        R.string.dashboard_greeting_morning_alt15
)

internal fun greetingsFor(pool: IntArray, hasTodayEntry: Boolean): List<Int> =
        if (hasTodayEntry) pool.filterNot { it in UNWRITTEN_DAY_GREETINGS } else pool.toList()

internal fun contrastRatio(a: Color, b: Color): Float {
        val first = a.luminance()
        val second = b.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

/**
 * The first of [preferred] that reads clearly on [background]. A mid-tone fill can defeat every
 * theme colour, but black or white always clears 4.5:1, so one of those is the fallback.
 */
internal fun readableOn(background: Color, preferred: List<Color>): Color =
        preferred.firstOrNull { contrastRatio(it, background) >= MIN_TEXT_CONTRAST }
                ?: listOf(Color.Black, Color.White).maxBy { contrastRatio(it, background) }

internal data class AgendaItem(
        val date: LocalDate,
        val text: String,
        val isEvent: Boolean,
        val isOverdue: Boolean
)

/** What the hero card lists by name, and how many more there are behind it. */
internal data class DashboardAgenda(val shown: List<AgendaItem>, val moreCount: Int)

/**
 * Open tasks and events up to [UPCOMING_HORIZON_DAYS] ahead. The latest overdue task leads, then
 * whatever comes next by date, so a pile of old tasks can't hide tomorrow's event.
 */
internal fun buildDashboardAgenda(
        todos: List<TodoItem>,
        events: List<EventItem>,
        today: LocalDate,
        maxShown: Int = 2
): DashboardAgenda {
        val horizon = today.plusDays(UPCOMING_HORIZON_DAYS)
        val openTodos = todos.filter { !it.isChecked && !it.date.isAfter(horizon) && it.displayText.isNotBlank() }
        val overdue = openTodos.filter { it.date.isBefore(today) }
                .sortedByDescending { it.date }
                .map { AgendaItem(it.date, it.displayText, isEvent = false, isOverdue = true) }
        val ahead = (
                openTodos.filter { !it.date.isBefore(today) }
                        .map { AgendaItem(it.date, it.displayText, isEvent = false, isOverdue = false) } +
                        events.filter {
                                !it.date.isBefore(today) && !it.date.isAfter(horizon) && it.displayText.isNotBlank()
                        }.sortedBy { eventMinutes(it.mentionedTime) }.map { AgendaItem(it.date, it.displayText, isEvent = true, isOverdue = false) }
                ).sortedBy { it.date }
        val ordered = overdue.take(1) + ahead + overdue.drop(1)
        val shown = ordered.take(maxShown)
        return DashboardAgenda(shown, ordered.size - shown.size)
}

private val EVENT_TIME = Regex("""^(\d{1,2})(?:\.(\d{2}))? (AM|PM|Hrs)$""")

/** Minutes into the day for a time as the event index stores it ("6.30 PM"); untimed comes first. */
internal fun eventMinutes(mentionedTime: String?): Int {
        val (hour, minute, suffix) = EVENT_TIME.find(mentionedTime.orEmpty())?.destructured ?: return -1
        val hours = when (suffix) {
                "AM" -> hour.toInt() % 12
                "PM" -> hour.toInt() % 12 + 12
                else -> hour.toInt()
        }
        return hours * 60 + (minute.toIntOrNull() ?: 0)
}

// Not when another time follows: "10:30 - 11:30 Standup" is a range.
private val LEADING_TIME =
        Regex("""^(\d{1,2}:\d{2}(?:\s?[AaPp][Mm])?)\s*[:\-–]\s+(?!\d{1,2}(?::\d{2}|\s?[AaPp][Mm]\b))""")

/** "18:00 : Dinner" reads as "18:00 · Dinner". */
internal fun tidyEventTime(text: String): String = LEADING_TIME.replace(text, "$1 · ")

private val STREAK_GOALS = intArrayOf(7, 30, 100, 200, 365)

/** The next streak worth reaching; whole years once the first is done. */
internal fun nextStreakGoal(streak: Int): Int =
        STREAK_GOALS.firstOrNull { it > streak } ?: (streak / 365 + 1) * 365
