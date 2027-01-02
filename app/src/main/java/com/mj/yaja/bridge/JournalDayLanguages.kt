package com.mj.yaja.bridge

import com.mj.yaja.ui.viewmodel.detectDominantScriptSnapshot

/**
 * How many entries are written in each language. Remembers each day's result, so a save only looks
 * at the day that changed. Not thread-safe: used inside the bridge's build lock.
 */
internal class JournalDayLanguages(
    private val detect: (String) -> String = ::detectDominantScriptSnapshot
) {
    private class Day(val textHash: Int, val counts: Map<String, Int>)

    private var days: Map<String, Day> = emptyMap()

    fun totals(journal: List<Pair<String, List<String>>>): Map<String, Int> {
        val current = journal.associate { (date, entries) ->
            val hash = entries.hashCode()
            date to (days[date]?.takeIf { it.textHash == hash } ?: Day(hash, count(entries)))
        }
        days = current
        val totals = mutableMapOf<String, Int>()
        current.values.forEach { day ->
            day.counts.forEach { (language, count) -> totals.merge(language, count, Int::plus) }
        }
        return totals
    }

    private fun count(entries: List<String>): Map<String, Int> =
        entries.groupingBy { detect(it.replace(metadata, "")) }.eachCount()

    private companion object {
        val metadata = Regex("<!--.*?-->\\n?")
    }
}
