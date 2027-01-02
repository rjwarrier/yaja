package com.mj.yaja.bridge

import com.mj.yaja.data.database.EventIndexEntity
import com.mj.yaja.data.database.JournalDaySummary
import com.mj.yaja.data.database.TodoIndexEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

internal const val SNAPSHOT_MAX_CHARS = 8_192
private const val TITLE_MAX_CHARS = 120
private const val DAYS = 30
private const val MAX_TODOS = 6
private const val MAX_EVENTS = 4
private const val UPCOMING_DAYS = 30

/** What Yaja has saved. Null means it isn't known: an index not built yet, or a read that failed. */
internal data class JournalWidgetSources(
    val days: List<JournalDaySummary>?,
    val todos: List<TodoIndexEntity>?,
    val events: List<EventIndexEntity>?,
    val people: Int?,
    val places: Int?,
    /** Entries per language name, as counted by Statistics. */
    val languages: Map<String, Int>?
)

/**
 * Opaque IDs for Nerd Widgets. The saved line hashes can't be sent: an event's contains its text,
 * and a todo's repeats when the same words appear on two days.
 */
internal class JournalWidgetIds(key: ByteArray) {
    private val keySpec = SecretKeySpec(key, "HmacSHA256")

    fun of(todo: TodoIndexEntity): String =
        sign("todo", todo.date, todo.entryIndex, todo.lineIndexInEntry, todo.lineHash)

    fun of(event: EventIndexEntity): String =
        sign("event", event.date, event.entryIndex, event.lineHash)

    private fun sign(vararg parts: Any): String {
        val mac = Mac.getInstance("HmacSHA256").apply { init(keySpec) }
        val digest = mac.doFinal(parts.joinToString("\u0000").toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest.copyOf(16))
    }
}

/**
 * The snapshot Nerd Widgets reads, as specified in its docs/YAJA_JOURNAL_WIDGET_BRIDGE.md. Null is
 * sent for anything unknown and 0 only for a measured zero.
 */
internal fun buildJournalWidgetSnapshot(
    sources: JournalWidgetSources,
    ids: JournalWidgetIds,
    now: Instant,
    zone: ZoneId,
    locked: Boolean,
    maxChars: Int = SNAPSHOT_MAX_CHARS
): String {
    val today = now.atZone(zone).toLocalDate()
    // An empty cache can't be told from one that was never filled.
    val days = sources.days?.takeIf { it.isNotEmpty() }
    val root = JSONObject()
        .put("version", 1)
        .put("generatedAt", now.toEpochMilli())
        .put("date", today.toString())
        .put("zone", zone.id)
        .put("locked", locked)
        .put("revisitsDue", orNull(days?.count { it.revisitOn.toDate()?.isAfter(today) == false }))
    if (days != null) root.put("journal", journalSection(days, sources, today))
    val todoItems = JSONArray()
    sources.todos?.let { root.put("todos", todosSection(it, ids, today, locked, todoItems)) }
    val eventItems = JSONArray()
    sources.events?.let { root.put("events", eventsSection(it, ids, today, locked, eventItems)) }

    var text = root.toString()
    for (items in listOf(todoItems, eventItems)) {
        while (text.length > maxChars && items.length() > 0) {
            items.remove(items.length() - 1)
            text = root.toString()
        }
    }
    check(text.length <= maxChars) { "Snapshot is too long" }
    return text
}

private fun journalSection(
    rows: List<JournalDaySummary>,
    sources: JournalWidgetSources,
    today: LocalDate
): JSONObject {
    val days = rows.mapNotNull { row -> row.date.toDate()?.let { it to row } }.toMap()
        .filterKeys { !it.isAfter(today) }
    val written = days.filterValues { it.entryCount > 0 }
    val firstDate = written.keys.minOrNull()
    val month = days.filterKeys { it.year == today.year && it.month == today.month }
    val writtenThisMonth = month.values.filter { it.entryCount > 0 }

    val dailyWords = JSONArray()
    for (daysAgo in DAYS - 1 downTo 0) {
        val date = today.minusDays(daysAgo.toLong())
        dailyWords.put(
            if (firstDate == null || date.isBefore(firstDate)) JSONObject.NULL
            else written[date]?.wordCount ?: 0
        )
    }

    var streak = 0
    var date = if (today in written) today else today.minusDays(1)
    while (date in written) {
        streak++
        date = date.minusDays(1)
    }
    var bestStreak = 0
    var run = 0
    var previous: LocalDate? = null
    for (day in written.keys.sorted()) {
        run = if (previous?.plusDays(1) == day) run + 1 else 1
        bestStreak = maxOf(bestStreak, run)
        previous = day
    }

    return JSONObject()
        .put("dailyWords", dailyWords)
        .put("todayEntries", days[today]?.entryCount ?: 0)
        .put("streakDays", streak)
        .put("bestStreakDays", bestStreak)
        .put(
            "month",
            JSONObject()
                .put("daysWritten", writtenThisMonth.size)
                .put("words", writtenThisMonth.sumOf { it.wordCount })
        )
        .put("starredThisMonth", month.values.count { it.isStarred })
        .put("labelsThisMonth", month.values.count { it.label.isNotBlank() })
        .put("people", orNull(sources.people))
        .put("places", orNull(sources.places))
        .put("scriptShare", orNull(scriptShare(sources.languages)))
}

private fun scriptShare(languages: Map<String, Int>?): JSONObject? {
    val detected = languages?.filterKeys { it != "Not Detected" }.orEmpty()
    val total = detected.values.sum().takeIf { it > 0 } ?: return null
    fun percent(name: String) = ((detected[name] ?: 0) * 100.0 / total).roundToInt()
    return JSONObject().put("ml", percent("Malayalam")).put("en", percent("English"))
}

private fun todosSection(
    rows: List<TodoIndexEntity>,
    ids: JournalWidgetIds,
    today: LocalDate,
    locked: Boolean,
    items: JSONArray
): JSONObject {
    val open = rows.filterNot { it.isChecked }
        .mapNotNull { todo -> todo.date.toDate()?.let { it to todo } }
        .distinctBy { (_, todo) -> ids.of(todo) }
        .sortedWith(compareBy({ it.first }, { it.second.entryIndex }, { it.second.lineIndexInEntry }))
    // By date: overdue oldest first, then today, then later days.
    for ((date, todo) in open.take(MAX_TODOS)) {
        val item = JSONObject().put("id", ids.of(todo)).put("date", date.toString())
        if (!locked) widgetTitle(todo.displayText)?.let { item.put("title", it) }
        items.put(
            when {
                date.isBefore(today) ->
                    item.put("state", "overdue").put("ageDays", ChronoUnit.DAYS.between(date, today))
                date == today -> item.put("state", "today").put("ageDays", 0)
                else -> item.put("state", "open").put("ageDays", JSONObject.NULL)
            }
        )
    }
    val overdue = open.filter { it.first.isBefore(today) }
    return JSONObject()
        .put("open", open.size)
        .put("overdue", overdue.size)
        .put("oldestOverdueDays", orNull(overdue.firstOrNull()?.let { ChronoUnit.DAYS.between(it.first, today) }))
        .put("dueToday", open.count { it.first == today })
        // Yaja saves that a todo is ticked, not when.
        .put("doneLast7Days", JSONObject.NULL)
        .put("items", items)
}

private fun eventsSection(
    rows: List<EventIndexEntity>,
    ids: JournalWidgetIds,
    today: LocalDate,
    locked: Boolean,
    items: JSONArray
): JSONObject {
    val dated = rows.mapNotNull { event -> event.date.toDate()?.let { it to event } }
        .distinctBy { (_, event) -> ids.of(event) }
    val events = dated.filter { it.first == today }
        .map { (_, event) -> event to eventStart(event) }
        .sortedWith(compareBy<Pair<EventIndexEntity, LocalTime?>, LocalTime?>(nullsLast()) { it.second }
            .thenBy { it.first.entryIndex })
    fun list(event: EventIndexEntity, start: LocalTime?) {
        val item = JSONObject()
            .put("id", ids.of(event))
            .put("date", event.date)
            .put("start", orNull(start?.toString()))
            .put("end", JSONObject.NULL)
        if (!locked) widgetTitle(withoutLeadingTime(event.displayText))?.let { item.put("title", it) }
        items.put(item)
    }
    val section = JSONObject().put("count", events.size)
    if (events.isNotEmpty()) {
        events.take(MAX_EVENTS).forEach { (event, start) -> list(event, start) }
        return section.put("today", items)
    }

    // Nothing today, so what comes next. Before its day, an entry's recorded time is only when it
    // was written, so just a time in the text counts as the start.
    val ahead = dated.filter { it.first > today && it.first <= today.plusDays(UPCOMING_DAYS.toLong()) }
        .map { (date, event) -> Triple(date, event, parseEventTime(event.mentionedTime)) }
        .sortedWith(compareBy<Triple<LocalDate, EventIndexEntity, LocalTime?>> { it.first }
            .thenBy(nullsLast<LocalTime>()) { it.third }
            .thenBy { it.second.entryIndex })
    ahead.take(MAX_EVENTS).forEach { (_, event, start) -> list(event, start) }
    val perDay = ahead.groupingBy { it.first }.eachCount()
    return section
        .put("today", JSONArray())
        .put("upcoming", items)
        .put("upcomingCounts", JSONArray((1L..UPCOMING_DAYS).map { perDay[today.plusDays(it)] ?: 0 }))
}

private val eventTime =
    Regex("""(\d{1,2})(?:[:.](\d{2}))?\s*(AM|PM|Hrs|Hr)?""", RegexOption.IGNORE_CASE)

/** Yaja saves a time found in the text as it reads there: "3.15 PM", "10 AM", "14.30 Hrs". */
private fun eventStart(event: EventIndexEntity): LocalTime? =
    parseEventTime(event.mentionedTime) ?: parseEventTime(event.recordedTime)

internal fun parseEventTime(value: String?): LocalTime? {
    val match = eventTime.matchEntire(value?.trim().orEmpty()) ?: return null
    val (hourText, minuteText, suffix) = match.destructured
    val hour = hourText.toInt()
    val minute = minuteText.toIntOrNull() ?: 0
    val hour24 = when (suffix.uppercase()) {
        "AM", "PM" -> {
            if (hour !in 1..12) return null
            hour % 12 + if (suffix.equals("PM", ignoreCase = true)) 12 else 0
        }
        else -> hour
    }
    return if (hour24 in 0..23 && minute in 0..59) LocalTime.of(hour24, minute) else null
}

// The start is sent on its own. A range ("10:30 - 11:30 Audit") stays whole.
private val leadingTime = Regex(
    """^\s*(?:\d{1,2}(?:[:.]\d{2})?\s*(?:AM|PM)|\d{1,2}[:.]\d{2}(?:\s*Hrs?)?)\b(?!\s*(?:[-–—]|to\b))[\s:|,]*""",
    RegexOption.IGNORE_CASE
)

private fun withoutLeadingTime(text: String): String =
    text.replaceFirst(leadingTime, "").ifBlank { text }

private val hiddenMetadata = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
private val unprintable = Regex("""[\s\p{Cntrl}]+""")

/** The first line only: an event's saved text is its whole entry. */
private fun widgetTitle(text: String): String? {
    val line = text.replace(hiddenMetadata, "").lineSequence()
        .map { it.replace(unprintable, " ").trim() }
        .firstOrNull { it.isNotEmpty() } ?: return null
    if (line.length <= TITLE_MAX_CHARS) return line
    val end = if (line[TITLE_MAX_CHARS - 1].isHighSurrogate()) TITLE_MAX_CHARS - 1 else TITLE_MAX_CHARS
    return line.take(end).trimEnd()
}

private fun orNull(value: Any?): Any = value ?: JSONObject.NULL

private fun String?.toDate(): LocalDate? = this?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
