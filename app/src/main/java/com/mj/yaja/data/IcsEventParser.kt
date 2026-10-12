package com.mj.yaja.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** One VEVENT of a shared/opened .ics (iCalendar) or .vcs (vCalendar 1.0) file. */
data class IcsEvent(
    val title: String,
    val date: LocalDate?,
    /** Null for all-day events or when DTSTART is missing. */
    val time: LocalTime?,
    val location: String,
    val description: String
)

/** Same shape EventInputDialog writes: "HH:mm : title", then location and notes as paragraphs. */
fun IcsEvent.toEventEntryText(): String {
    val heading = title.ifBlank { "Event" }
    return listOfNotNull(
        time?.let { "%02d:%02d : %s".format(it.hour, it.minute, heading) } ?: heading,
        location.takeIf { it.isNotBlank() }?.let { "Location: $it" },
        description.takeIf { it.isNotBlank() }
    ).joinToString("\n\n")
}

private val icsDateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
private val icsDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
private val wantedIcsProps = setOf("SUMMARY", "DTSTART", "LOCATION", "DESCRIPTION")

/** Most events one shared/opened file can queue; each opens its own Add Entry screen. */
const val MAX_ICS_EVENTS = 12

fun parseIcsEvents(ics: String, zone: ZoneId = ZoneId.systemDefault()): List<IcsEvent> =
    parseIcsEvents(ics.lineSequence(), zone)

/** First [limit] VEVENTs in file order. Lazy over [lines]: a large export is only read up to the last one kept. */
fun parseIcsEvents(
    lines: Sequence<String>,
    zone: ZoneId = ZoneId.systemDefault(),
    limit: Int = MAX_ICS_EVENTS
): List<IcsEvent> {
    val events = ArrayList<IcsEvent>()
    var props: HashMap<String, Pair<Map<String, String>, String>>? = null // non-null inside a VEVENT
    var nestedDepth = 0 // skip VALARM etc., whose DESCRIPTION is just "Reminder"
    for (line in unfoldIcsLines(lines)) {
        val trimmed = line.trim()
        val current = props
        when {
            current == null -> if (trimmed.equals("BEGIN:VEVENT", ignoreCase = true)) props = HashMap()
            trimmed.equals("END:VEVENT", ignoreCase = true) && nestedDepth == 0 -> {
                events += buildIcsEvent(current, zone)
                props = null
                if (events.size >= limit) break
            }
            trimmed.startsWith("BEGIN:", ignoreCase = true) -> nestedDepth++
            trimmed.startsWith("END:", ignoreCase = true) -> nestedDepth--
            nestedDepth == 0 -> {
                val (name, params, value) = splitIcsProperty(line) ?: continue
                if (name in wantedIcsProps) current.putIfAbsent(name, params to value)
            }
        }
    }
    return events
}

private fun buildIcsEvent(props: Map<String, Pair<Map<String, String>, String>>, zone: ZoneId): IcsEvent {
    fun text(name: String): String {
        val (params, raw) = props[name] ?: return ""
        val decoded =
            if (params["ENCODING"].equals("QUOTED-PRINTABLE", ignoreCase = true)) {
                decodeQuotedPrintable(raw, params["CHARSET"])
            } else {
                raw
            }
        return unescapeIcsText(decoded).trim()
    }

    val startDateTime = props["DTSTART"]?.let { (params, raw) -> parseIcsStart(raw.trim(), params, zone) }
    return IcsEvent(
        title = text("SUMMARY"),
        date = startDateTime?.first,
        time = startDateTime?.second,
        location = text("LOCATION"),
        description = text("DESCRIPTION")
    )
}

private fun parseIcsStart(
    raw: String,
    params: Map<String, String>,
    zone: ZoneId
): Pair<LocalDate, LocalTime?>? = runCatching {
    if (raw.length == 8 || params["VALUE"].equals("DATE", ignoreCase = true)) {
        return@runCatching LocalDate.parse(raw.take(8), icsDateFormatter) to null
    }
    val local = LocalDateTime.parse(raw.take(15), icsDateTimeFormatter)
    val sourceZone =
        when {
            raw.endsWith("Z", ignoreCase = true) -> ZoneOffset.UTC
            // Outlook writes Windows zone names ("India Standard Time") that ZoneId rejects;
            // treating those as local time is the best guess without a mapping table.
            else -> params["TZID"]?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: zone
        }
    val converted = local.atZone(sourceZone).withZoneSameInstant(zone)
    converted.toLocalDate() to converted.toLocalTime()
}.getOrNull()

/** RFC 5545 line unfolding, plus vCalendar quoted-printable soft breaks ("=" at line end). */
private fun unfoldIcsLines(lines: Sequence<String>): Sequence<String> = sequence {
    var pending: String? = null
    for (line in lines) {
        val last = pending
        pending = when {
            last != null && (line.startsWith(' ') || line.startsWith('\t')) -> last + line.substring(1)
            last != null && last.endsWith("=") && last.contains("QUOTED-PRINTABLE", ignoreCase = true) ->
                last.dropLast(1) + line
            else -> {
                last?.let { yield(it) }
                line
            }
        }
    }
    pending?.let { yield(it) }
}

/** "NAME;P1=a;P2=\"b:c\":value" -> (NAME, {P1=a, P2=b:c}, value). */
private fun splitIcsProperty(line: String): Triple<String, Map<String, String>, String>? {
    var inQuotes = false
    val colon = line.indices.firstOrNull { i ->
        if (line[i] == '"') inQuotes = !inQuotes
        line[i] == ':' && !inQuotes
    } ?: return null
    val head = line.substring(0, colon).split(';')
    val params = head.drop(1).associate { param ->
        val key = param.substringBefore('=').uppercase()
        key to param.substringAfter('=', "").trim('"')
    }
    return Triple(head.first().trim().uppercase(), params, line.substring(colon + 1))
}

private fun unescapeIcsText(value: String): String {
    val sb = StringBuilder(value.length)
    var i = 0
    while (i < value.length) {
        val c = value[i]
        if (c == '\\' && i + 1 < value.length) {
            when (val next = value[i + 1]) {
                'n', 'N' -> sb.append('\n')
                else -> sb.append(next)
            }
            i += 2
        } else {
            sb.append(c)
            i++
        }
    }
    return sb.toString()
}

private fun decodeQuotedPrintable(value: String, charset: String?): String {
    val bytes = java.io.ByteArrayOutputStream()
    var i = 0
    while (i < value.length) {
        val byte =
            if (value[i] == '=' && i + 2 < value.length) value.substring(i + 1, i + 3).toIntOrNull(16) else null
        if (byte != null) {
            bytes.write(byte)
            i += 3
        } else {
            bytes.write(value[i].toString().toByteArray(Charsets.UTF_8))
            i++
        }
    }
    val cs = charset?.let { runCatching { charset(it) }.getOrNull() } ?: Charsets.UTF_8
    return bytes.toString(cs.name())
}
