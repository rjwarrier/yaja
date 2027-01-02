package com.mj.yaja.data

import android.util.Log
import com.mj.yaja.data.database.JournalCacheDao
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

internal class JournalQueryService(
    private val cache: ConcurrentHashMap<LocalDate, List<String>>,
    private val entryCountCache: ConcurrentHashMap<LocalDate, Int>,
    private val wordCountCache: ConcurrentHashMap<LocalDate, Int>,
    private val dao: JournalCacheDao,
    private val isCachePopulated: () -> Boolean,
    private val allJournalDatesProvider: (forceRefresh: Boolean) -> Set<LocalDate>,
    private val entriesForDateProvider: (LocalDate) -> List<String>
) {
    fun getAllJournalDatesWithData(): Set<LocalDate> {
        return if (isCachePopulated()) cache.keys.toSet() else allJournalDatesProvider(false)
    }

    fun getCacheSnapshot(): Map<LocalDate, List<String>> {
        if (isCachePopulated()) {
            return synchronized(cache) { cache.mapValues { (_, entries) -> entries.toList() } }
        }
        try {
            val allDays = runRoomOffMain { dao.getAllDaysSync(DEFAULT_JOURNAL_ID) }
            if (allDays.isNotEmpty()) {
                val snapshot = linkedMapOf<LocalDate, List<String>>()
                allDays.forEach { entity ->
                    val date = LocalDate.parse(entity.date)
                    snapshot[date] = entity.entries
                }
                return snapshot
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load cache snapshot from Room database", e)
        }
        val snapshot = linkedMapOf<LocalDate, List<String>>()
        allJournalDatesProvider(false).sortedDescending().forEach { date ->
            val entries = entriesForDateProvider(date)
            if (entries.isNotEmpty()) {
                snapshot[date] = entries
            }
        }
        return snapshot
    }

    /** Snapshot only the requested dates, without forcing a full-journal snapshot. */
    fun getEntriesSnapshotForDates(dates: Iterable<LocalDate>): Map<LocalDate, List<String>> {
        val snapshot = linkedMapOf<LocalDate, List<String>>()
        dates.forEach { date ->
            val entries = entriesForDateProvider(date)
            if (entries.isNotEmpty()) {
                snapshot[date] = entries
            }
        }
        return snapshot
    }

    fun getDailyMetricsSnapshotForDates(dates: Iterable<LocalDate>): Map<LocalDate, DailyJournalMetrics> {
        val snapshot = linkedMapOf<LocalDate, DailyJournalMetrics>()
        dates.forEach { date ->
            val cachedEntryCount = entryCountCache[date]
            val cachedWordCount = wordCountCache[date]
            if (cachedEntryCount != null && cachedWordCount != null) {
                snapshot[date] = DailyJournalMetrics(
                    entryCount = cachedEntryCount,
                    wordCount = cachedWordCount
                )
            } else {
                val entries = entriesForDateProvider(date)
                if (entries.isNotEmpty()) {
                    val metrics = DailyJournalMetrics(
                        entryCount = entries.size,
                        wordCount = countWordsIgnoringChecklistMarkers(entries)
                    )
                    entryCountCache[date] = metrics.entryCount
                    wordCountCache[date] = metrics.wordCount
                    snapshot[date] = metrics
                }
            }
        }
        return snapshot
    }

    fun getWordCountSnapshotSince(startDate: LocalDate, relistFiles: Boolean): Map<LocalDate, Int> {
        val snapshot = linkedMapOf<LocalDate, Int>()
        allJournalDatesProvider(relistFiles)
            .asSequence()
            .filter { !it.isBefore(startDate) }
            .sorted()
            .forEach { date ->
                val cachedCount = wordCountCache[date]
                if (cachedCount != null) {
                    snapshot[date] = cachedCount
                } else {
                    val entries = entriesForDateProvider(date)
                    if (entries.isNotEmpty()) {
                        val count = countWordsIgnoringChecklistMarkers(entries)
                        entryCountCache[date] = entries.size
                        wordCountCache[date] = count
                        snapshot[date] = count
                    }
                }
            }
        return snapshot
    }

    private fun <T> runRoomOffMain(block: () -> T): T =
        if (Thread.currentThread().name == MAIN_THREAD_NAME) {
            runBlocking { withContext(Dispatchers.IO) { block() } }
        } else {
            block()
        }

    private companion object {
        private const val TAG = "JournalQueryService"
        private const val DEFAULT_JOURNAL_ID = "default"
        private const val MAIN_THREAD_NAME = "main"
    }
}
