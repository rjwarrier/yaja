package com.mj.yaja.bridge

import com.mj.yaja.data.database.EventIndexEntity
import com.mj.yaja.data.database.JournalDaySummary
import com.mj.yaja.data.database.TodoIndexEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalWidgetSnapshotTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val today = LocalDate.of(2026, 11, 11)
    private val now = today.atTime(9, 0).atZone(zone).toInstant()
    private val ids = JournalWidgetIds(ByteArray(32) { 7 })

    private fun day(
        date: LocalDate, words: Int, entries: Int = 1,
        starred: Boolean = false, label: String = "", revisitOn: String? = null
    ) = JournalDaySummary(date.toString(), starred, label, revisitOn, words, entries)

    private fun todo(
        date: LocalDate, text: String, line: Int = 0, checked: Boolean = false, hash: String = "h-$text"
    ) = TodoIndexEntity(
        date = date.toString(), entryIndex = 0, lineIndexInEntry = line, displayText = text,
        isChecked = checked, dayLabel = "", lineHash = hash
    )

    private fun event(
        text: String, index: Int = 0, mentioned: String? = null, recorded: String? = null, date: LocalDate = today
    ) =
        EventIndexEntity(
            date = date.toString(), entryIndex = index, recordedTime = recorded,
            mentionedTime = mentioned, displayText = text, lineHash = "event-$today-$index-${text.lowercase()}"
        )

    private fun sources(
        days: List<JournalDaySummary>? = null, todos: List<TodoIndexEntity>? = null,
        events: List<EventIndexEntity>? = null, people: Int? = null, places: Int? = null,
        languages: Map<String, Int>? = null
    ) = JournalWidgetSources(days, todos, events, people, places, languages)

    private fun text(sources: JournalWidgetSources, locked: Boolean = false, maxChars: Int = SNAPSHOT_MAX_CHARS) =
        buildJournalWidgetSnapshot(sources, ids, now, zone, locked, maxChars)

    private fun build(sources: JournalWidgetSources, locked: Boolean = false) = JSONObject(text(sources, locked))

    private fun JSONObject.items(section: String, list: String) =
        getJSONObject(section).getJSONArray(list).let { array -> List(array.length(), array::getJSONObject) }

    @Test
    fun dateZoneAndTimeComeFromOneReading() {
        // 20:00 UTC on the 10th is already the 11th in India.
        val late = Instant.parse("2026-11-10T20:00:00Z")
        val json = JSONObject(buildJournalWidgetSnapshot(sources(), ids, late, zone, false))
        assertEquals(1, json.getInt("version"))
        assertEquals(late.toEpochMilli(), json.getLong("generatedAt"))
        assertEquals("2026-11-11", json.getString("date"))
        assertEquals("Asia/Kolkata", json.getString("zone"))
    }

    @Test
    fun unknownSectionsAreLeftOutRatherThanZero() {
        for (json in listOf(build(sources()), build(sources(days = emptyList())))) {
            assertFalse(json.has("journal"))
            assertFalse(json.has("todos"))
            assertFalse(json.has("events"))
            assertTrue(json.isNull("revisitsDue"))
        }
    }

    @Test
    fun builtButEmptyIndexesAreMeasuredZeros() {
        val json = build(sources(todos = emptyList(), events = emptyList()))
        val todos = json.getJSONObject("todos")
        assertEquals(0, todos.getInt("open"))
        assertEquals(0, todos.getInt("overdue"))
        assertEquals(0, todos.getInt("dueToday"))
        assertTrue(todos.isNull("oldestOverdueDays"))
        assertTrue("Yaja doesn't save when a todo was ticked", todos.isNull("doneLast7Days"))
        assertEquals(0, json.getJSONObject("events").getInt("count"))
    }

    @Test
    fun daysBeforeTheFirstEntryAreNullAndLaterGapsAreZero() {
        val words = build(sources(days = listOf(day(today.minusDays(3), 120), day(today.minusDays(1), 80))))
            .getJSONObject("journal").getJSONArray("dailyWords")
        assertEquals(30, words.length())
        (0..25).forEach { assertTrue("day $it", words.isNull(it)) }
        assertEquals(listOf(120, 0, 80, 0), (26..29).map(words::getInt))
    }

    @Test
    fun aLabelOnlyDayIsNotAnEntry() {
        val journal = build(sources(days = listOf(day(today.minusDays(2), 0, entries = 0, label = "Trip"))))
            .getJSONObject("journal")
        assertTrue((0..29).all { journal.getJSONArray("dailyWords").isNull(it) })
        assertEquals(0, journal.getInt("todayEntries"))
        assertEquals(0, journal.getInt("bestStreakDays"))
        assertEquals(1, journal.getInt("labelsThisMonth"))
    }

    @Test
    fun streakCountsBackFromYesterdayUntilTodayIsWritten() {
        val past = (1L..3L).map { day(today.minusDays(it), 10) } + (10L..15L).map { day(today.minusDays(it), 10) }
        fun streaks(days: List<JournalDaySummary>) = build(sources(days = days)).getJSONObject("journal")
            .let { it.getInt("streakDays") to it.getInt("bestStreakDays") }
        assertEquals(3 to 6, streaks(past))
        assertEquals(4 to 6, streaks(past + day(today, 10)))
        assertEquals(0 to 6, streaks(past.filterNot { it.date == today.minusDays(1).toString() }.drop(1)))
    }

    @Test
    fun monthFiguresStopAtTodayAndStartOnTheFirst() {
        val json = build(
            sources(
                days = listOf(
                    day(LocalDate.of(2026, 10, 31), 999, starred = true, label = "Old"),
                    day(LocalDate.of(2026, 11, 1), 100, starred = true, label = "New", revisitOn = "2026-11-11"),
                    day(today, 50, entries = 3, revisitOn = "2026-11-12"),
                    day(today.plusDays(2), 999, starred = true, label = "Later", revisitOn = "bad")
                ),
                people = 7, places = 0
            )
        )
        val journal = json.getJSONObject("journal")
        assertEquals(3, journal.getInt("todayEntries"))
        assertEquals(2, journal.getJSONObject("month").getInt("daysWritten"))
        assertEquals(150, journal.getJSONObject("month").getInt("words"))
        assertEquals(1, journal.getInt("starredThisMonth"))
        assertEquals(1, journal.getInt("labelsThisMonth"))
        assertEquals(7, journal.getInt("people"))
        assertEquals(0, journal.getInt("places"))
        assertEquals(1, json.getInt("revisitsDue"))
    }

    @Test
    fun peoplePlacesAndScriptsCanBeUnknown() {
        val days = listOf(day(today, 10))
        val unknown = build(sources(days = days, languages = mapOf("Not Detected" to 4))).getJSONObject("journal")
        listOf("people", "places", "scriptShare").forEach { assertTrue(it, unknown.isNull(it)) }
        val share = build(
            sources(days = days, languages = mapOf("Malayalam" to 29, "English" to 71, "Not Detected" to 50))
        ).getJSONObject("journal").getJSONObject("scriptShare")
        assertEquals(29, share.getInt("ml"))
        assertEquals(71, share.getInt("en"))
    }

    @Test
    fun todosAreOverdueOldestFirstThenTodayThenLater() {
        val todos = build(
            sources(
                todos = listOf(
                    todo(today.plusDays(1), "later"), todo(today, "now"), todo(today.minusDays(1), "recent"),
                    todo(today.minusDays(6), "oldest"), todo(today.minusDays(9), "done", checked = true)
                )
            )
        )
        val section = todos.getJSONObject("todos")
        assertEquals(4, section.getInt("open"))
        assertEquals(2, section.getInt("overdue"))
        assertEquals(6, section.getInt("oldestOverdueDays"))
        assertEquals(1, section.getInt("dueToday"))
        val items = todos.items("todos", "items")
        assertEquals(listOf("oldest", "recent", "now", "later"), items.map { it.getString("title") })
        assertEquals(listOf("overdue", "overdue", "today", "open"), items.map { it.getString("state") })
        assertEquals(listOf(6, 1, 0), items.take(3).map { it.getInt("ageDays") })
        assertTrue(items.last().isNull("ageDays"))
    }

    @Test
    fun onlySixTodosAndFourEventsAreListedButAllAreCounted() {
        val json = build(
            sources(
                todos = (0..9).map { todo(today, "todo $it", line = it) },
                events = (0..5).map { event("event $it", index = it) }
            )
        )
        assertEquals(6, json.items("todos", "items").size)
        assertEquals(10, json.getJSONObject("todos").getInt("open"))
        assertEquals(4, json.items("events", "today").size)
        assertEquals(6, json.getJSONObject("events").getInt("count"))
    }

    @Test
    fun lockedSnapshotsHoldNoTextAnywhere() {
        val private = sources(
            days = listOf(day(today, 10, label = "Secretlabel")),
            todos = listOf(todo(today, "Secrettodo", hash = "secrethash")),
            events = listOf(event("Secretevent", mentioned = "10.30 Hrs"))
        )
        val locked = text(private, locked = true)
        assertFalse(locked, locked.contains("secret", ignoreCase = true))
        val json = JSONObject(locked)
        assertTrue(json.getBoolean("locked"))
        assertFalse(json.items("todos", "items").single().has("title"))
        val event = json.items("events", "today").single()
        assertFalse(event.has("title"))
        assertEquals("10:30", event.getString("start"))
        assertEquals(1, json.getJSONObject("todos").getInt("open"))

        // Unlocked, titles are sent, but still no label or saved hash.
        val open = text(private)
        assertTrue(open.contains("Secrettodo") && open.contains("Secretevent"))
        assertFalse(open.contains("Secretlabel") || open.contains("secrethash") || open.contains("event-2026"))
    }

    @Test
    fun idsAreOpaqueUniqueAndStable() {
        val valid = Regex("[A-Za-z0-9_-]{1,64}")
        val same = listOf(
            todo(today, "Call", hash = "x"), todo(today.minusDays(1), "Call", hash = "x"),
            todo(today, "Call", line = 1, hash = "x")
        )
        val all = same.map(ids::of) + ids.of(event("Call"))
        assertEquals(4, all.toSet().size)
        assertTrue(all.all(valid::matches))
        assertEquals(ids.of(same[0]), ids.of(same[0].copy(id = 99, isChecked = true)))
        assertNotEquals(ids.of(same[0]), JournalWidgetIds(ByteArray(32) { 8 }).of(same[0]))
    }

    @Test
    fun titlesAreOneCleanLineOfAtMost120Characters() {
        val json = build(
            sources(
                todos = listOf(todo(today, "x".repeat(119) + "😀 tail")),
                events = listOf(event("<!--time:09:00-->\n  Audit\treview\n\nPrivate notes"))
            )
        )
        assertEquals("x".repeat(119), json.items("todos", "items").single().getString("title"))
        assertEquals("Audit review", json.items("events", "today").single().getString("title"))
    }

    @Test
    fun theWorstCaseStaysUnderTheCap() {
        val long = "\"\\\"/".repeat(60)
        val full = text(
            sources(
                days = (0L..400L).map { day(today.minusDays(it), 999_999) },
                todos = (0..9).map { todo(today, long, line = it) },
                events = (0..9).map { event(long, index = it) }
            )
        )
        assertTrue("${full.length}", full.length <= SNAPSHOT_MAX_CHARS)
    }

    @Test
    fun anOversizedSnapshotDropsTodosFirstAndKeepsTheCounts() {
        val sources = sources(
            todos = (0..5).map { todo(today, "todo $it ".repeat(12), line = it) },
            events = listOf(event("Meeting"))
        )
        val limit = text(sources).length - 200
        val small = text(sources, maxChars = limit)
        assertTrue(small.length <= limit)
        val json = JSONObject(small)
        val items = json.items("todos", "items")
        assertTrue(items.size in 1..5)
        assertTrue(items.first().getString("title").startsWith("todo 0"))
        assertEquals(6, json.getJSONObject("todos").getInt("open"))
        assertEquals(1, json.items("events", "today").size)
    }

    @Test
    fun eventTimesAreReadHoweverYajaSavedThem() {
        assertEquals(LocalTime.of(10, 30), parseEventTime("10.30 Hrs"))
        assertEquals(LocalTime.of(15, 15), parseEventTime("3.15 PM"))
        assertEquals(LocalTime.of(0, 0), parseEventTime("12 AM"))
        assertEquals(LocalTime.of(9, 5), parseEventTime("09:05"))
        listOf(null, "", "13 PM", "25:00", "soon").forEach { assertNull(parseEventTime(it)) }
    }

    @Test
    fun eventsSortByStartWithUntimedLastAndDropTheRepeatedTime() {
        val events = build(
            sources(
                events = listOf(
                    event("No time", index = 0),
                    event("3:15 PM : Dentist", index = 1, mentioned = "3.15 PM", recorded = "08:00"),
                    event("10:30 - 11:30 Audit", index = 2, mentioned = "10.30 Hrs"),
                    event("Walk", index = 3, recorded = "08:00")
                )
            )
        ).items("events", "today")
        assertEquals(
            listOf("Walk", "10:30 - 11:30 Audit", "Dentist", "No time"),
            events.map { it.getString("title") }
        )
        assertEquals(listOf("08:00", "10:30", "15:15"), events.take(3).map { it.getString("start") })
        assertTrue(events.last().isNull("start"))
        assertTrue(events.all { it.isNull("end") })
    }

    @Test
    fun theNextEventsAreSentOnlyWhenTodayHasNone() {
        val ahead = listOf(
            event("Month end", date = today.plusDays(30)),
            event("Too far", date = today.plusDays(31)),
            event("Yesterday", date = today.minusDays(1)),
            event("Later", index = 1, mentioned = "3.15 PM", date = today.plusDays(2)),
            event("No time", index = 0, recorded = "08:00", date = today.plusDays(2)),
            event("10:30 : Early", index = 2, mentioned = "10.30 Hrs", date = today.plusDays(2)),
            event("Tomorrow", date = today.plusDays(1)),
            event("Seventh", date = today.plusDays(7))
        )
        val json = build(sources(events = ahead))
        val events = json.getJSONObject("events")
        assertEquals(0, events.getInt("count"))
        assertEquals(0, events.getJSONArray("today").length())
        val listed = json.items("events", "upcoming")
        assertEquals(listOf("Tomorrow", "Early", "Later", "No time"), listed.map { it.getString("title") })
        assertEquals(listOf(1L, 2L, 2L, 2L).map { today.plusDays(it).toString() }, listed.map { it.getString("date") })
        assertTrue("A written time is not a start", listed.last().isNull("start"))
        val counts = events.getJSONArray("upcomingCounts").let { array -> List(array.length(), array::getInt) }
        assertEquals(30, counts.size)
        assertEquals(mapOf(0 to 1, 1 to 3, 6 to 1, 29 to 1), counts.withIndex().filter { it.value > 0 }.associate { it.index to it.value })

        val busy = build(sources(events = ahead + event("Today"))).getJSONObject("events")
        assertFalse(busy.has("upcoming") || busy.has("upcomingCounts"))
        val none = build(sources(events = emptyList())).getJSONObject("events")
        assertEquals(0, none.getJSONArray("upcoming").length())
        assertEquals(30, none.getJSONArray("upcomingCounts").length())
        assertFalse(text(sources(events = ahead), locked = true).contains("Tomorrow"))
    }

    @Test
    fun aSavedSnapshotIsServedOnlyForItsDayZoneLockAndHalfHour() {
        val saved = JournalWidgetProjection(text(sources()))
        assertTrue(saved.isCurrent(now.plusSeconds(1_800), zone, false))
        assertFalse(saved.isCurrent(now.plusSeconds(1_801), zone, false))
        assertFalse(saved.isCurrent(now.minusSeconds(1), zone, false))
        assertFalse(saved.isCurrent(now, ZoneId.of("UTC"), false))
        assertFalse("titles must go as soon as a PIN is set", saved.isCurrent(now, zone, true))

        val beforeMidnight = today.atTime(23, 50).atZone(zone).toInstant()
        val late = JournalWidgetProjection(buildJournalWidgetSnapshot(sources(), ids, beforeMidnight, zone, false))
        assertTrue(late.isCurrent(beforeMidnight.plusSeconds(500), zone, false))
        assertFalse(late.isCurrent(beforeMidnight.plusSeconds(700), zone, false))
    }
}
