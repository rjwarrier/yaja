package com.mj.yaja.data.storage

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SafFolderListerTest {
    private fun folder(id: String, name: String) = ListedDocument(id, name, true, 0, 0)
    private fun file(id: String, name: String) = ListedDocument(id, name, false, 10, 20)

    @Test
    fun findsDayFilesAndAsksOncePerJournalFolder() {
        val tree = mapOf(
            "root" to listOf(folder("y", "2026"), folder("h", "History Files"), file("l", "Yaja App Log.txt")),
            "y" to listOf(folder("m1", "01"), folder("m2", "02"), folder("x", "notes"), file("s", "2026-01-09.md")),
            "m1" to listOf(file("a", "2026-01-01.md"), file("b", "2026-01-32.md"), file("c", "todo.md")),
            "m2" to listOf(file("d", "2026-02-03.md"), file("e", "2026-02-04.txt"), folder("f", "2026-02-05.md"))
        )
        val asked = mutableListOf<String>()
        val found = listDayFiles("root") { asked += it; tree.getValue(it) }

        assertEquals(
            listOf(LocalDate.of(2026, 1, 1) to "a", LocalDate.of(2026, 2, 3) to "d"),
            found.map { (date, document) -> date to document.id }
        )
        assertEquals(listOf("root", "y", "m1", "m2"), asked.toList())
    }
}
