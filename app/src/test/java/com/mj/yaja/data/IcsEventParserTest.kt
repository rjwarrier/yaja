package com.mj.yaja.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IcsEventParserTest {

    private val kolkata = ZoneId.of("Asia/Kolkata")

    @Test
    fun `parses UTC start, folded description and skips alarm text`() {
        val ics =
            """
            BEGIN:VCALENDAR
            BEGIN:VEVENT
            DTSTART:20261012T043000Z
            SUMMARY:Team sync\, weekly
            LOCATION:Room 4\; Floor 2
            DESCRIPTION:Agenda:\nItem one and a very long line that
              continues here
            BEGIN:VALARM
            DESCRIPTION:Reminder
            END:VALARM
            END:VEVENT
            END:VCALENDAR
            """.trimIndent().replace("\n", "\r\n")

        val event = parseIcsEvents(ics, kolkata).single()

        assertEquals("Team sync, weekly", event.title)
        assertEquals(LocalDate.of(2026, 10, 12), event.date)
        assertEquals(LocalTime.of(10, 0), event.time)
        assertEquals("Room 4; Floor 2", event.location)
        assertEquals("Agenda:\nItem one and a very long line that continues here", event.description)
        assertEquals(
            "10:00 : Team sync, weekly\n\nLocation: Room 4; Floor 2\n\n" +
                "Agenda:\nItem one and a very long line that continues here",
            event.toEventEntryText()
        )
    }

    @Test
    fun `TZID start converts to device zone`() {
        val ics = "BEGIN:VEVENT\nDTSTART;TZID=\"America/New_York\":20261012T200000\nSUMMARY:Call\nEND:VEVENT"

        val event = parseIcsEvents(ics, kolkata).single()

        assertEquals(LocalDate.of(2026, 10, 13), event.date)
        assertEquals(LocalTime.of(5, 30), event.time)
    }

    @Test
    fun `all-day event has date but no time`() {
        val ics = "BEGIN:VEVENT\nDTSTART;VALUE=DATE:20261225\nSUMMARY:Christmas\nEND:VEVENT"

        val event = parseIcsEvents(ics, kolkata).single()

        assertEquals(LocalDate.of(2026, 12, 25), event.date)
        assertNull(event.time)
        assertEquals("Christmas", event.toEventEntryText())
    }

    @Test
    fun `vCalendar quoted-printable summary is decoded`() {
        val ics =
            "BEGIN:VCALENDAR\nVERSION:1.0\nBEGIN:VEVENT\n" +
                "SUMMARY;CHARSET=UTF-8;ENCODING=QUOTED-PRINTABLE:Caf=C3=A9 =\nmeet\n" +
                "DTSTART:20261012T090000\nEND:VEVENT\nEND:VCALENDAR"

        val event = parseIcsEvents(ics, kolkata).single()

        assertEquals("Café meet", event.title)
        assertEquals(LocalTime.of(9, 0), event.time)
    }

    @Test
    fun `keeps the first 12 events in order and stops reading`() {
        val events = (1..20).asSequence().flatMap {
            sequenceOf("BEGIN:VEVENT", "SUMMARY:Event $it", "DTSTART:202610${"%02d".format(it)}", "END:VEVENT")
        }
        val lines = events.take(12 * 4 + 1) + generateSequence { error("read past the 12th event") }

        val parsed = parseIcsEvents(lines, kolkata)

        assertEquals((1..12).map { "Event $it" }, parsed.map { it.title })
        assertEquals(LocalDate.of(2026, 10, 12), parsed.last().date)
    }

    @Test
    fun `returns empty without a VEVENT`() {
        assertEquals(emptyList<IcsEvent>(), parseIcsEvents("BEGIN:VCALENDAR\nEND:VCALENDAR"))
    }
}
