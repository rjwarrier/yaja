package com.mj.yaja.bridge

import android.content.Context
import android.content.Intent
import android.util.AtomicFile
import android.util.Log
import androidx.room.invalidationTrackerFlow
import com.mj.yaja.data.JournalCacheState
import com.mj.yaja.data.EventIndexRepository
import com.mj.yaja.data.KeywordType
import com.mj.yaja.data.SettingsRepository
import com.mj.yaja.data.TodoIndexRepository
import com.mj.yaja.data.database.JournalDatabase
import com.mj.yaja.data.database.TodoIndexEntity
import com.mj.yaja.ui.viewmodel.detectDominantScriptSnapshot
import java.io.File
import java.security.SecureRandom
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/** A built snapshot with what decides whether it may still be served. */
internal class JournalWidgetProjection(val json: String) {
    private val root = JSONObject(json)
    private val generatedAt = root.getLong("generatedAt")
    private val date = root.getString("date")
    private val zone = root.getString("zone")
    private val locked = root.getBoolean("locked")

    fun isCurrent(now: Instant, here: ZoneId, lockedNow: Boolean): Boolean =
        locked == lockedNow &&
            zone == here.id &&
            date == now.atZone(here).toLocalDate().toString() &&
            now.toEpochMilli() - generatedAt in 0..MAX_AGE_MS

    private companion object {
        private const val MAX_AGE_MS = 30 * 60_000L
    }
}

/**
 * Keeps the snapshot for the Nerd Widgets app ready to read, and tells that app when it changes.
 * The contract is docs/YAJA_JOURNAL_WIDGET_BRIDGE.md in the Nerd Widgets repository.
 */
internal object JournalWidgetBridge {
    const val CLIENT_PACKAGE = "com.rj.batterywidget"
    private const val TAG = "JournalWidgetBridge"
    private const val ACTION_CHANGED = "com.mj.yaja.action.JOURNAL_WIDGET_CHANGED"
    private const val CLIENT_RECEIVER = "$CLIENT_PACKAGE.YajaChangedReceiver"
    private const val JOURNAL_ID = "default"
    private const val QUIET_MS = 1_500L
    private const val MAX_WAIT_MS = 30_000L
    private val TABLES =
        arrayOf("journal_day_cache", "todo_index", "event_index", "keywords", "keyword_matches")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val changes = Channel<Unit>(Channel.CONFLATED)
    private val buildLock = Mutex()
    @Volatile private var latest: JournalWidgetProjection? = null

    /** Watches the saved journal and the settings for as long as the process lives. */
    fun start(context: Context) {
        val app = context.applicationContext
        scope.launch {
            val settings = SettingsRepository.getInstance(app)
            launch { rebuildAfterChanges(app) }
            launch {
                combine(
                    settings.shareWithNerdWidgets,
                    settings.showTitlesWhileLocked,
                    settings.isPinEnabled
                ) { share, titles, pin -> share to (pin && !titles) }
                    .distinctUntilChanged()
                    .drop(1)
                    .collect { (share, _) -> if (share) rebuild(app) else clear(app) }
            }
            launch {
                JournalCacheState.rebuilding.drop(1).filterNot { it }.collect { changes.trySend(Unit) }
            }
            // The tables rather than each place that edits them: imports, rebuilds, widgets and
            // Tasker all end up here, and only once the change can be read back.
            settings.shareWithNerdWidgets.collectLatest { share ->
                if (share) {
                    JournalDatabase.getDatabase(app)
                        .invalidationTrackerFlow(*TABLES, emitInitialState = false)
                        .collect { changes.trySend(Unit) }
                }
            }
        }
    }

    /** One rebuild per burst: after a quiet moment, or now and then during a long import. */
    private suspend fun rebuildAfterChanges(app: Context) {
        for (change in changes) {
            withTimeoutOrNull(MAX_WAIT_MS) {
                while (withTimeoutOrNull(QUIET_MS) { changes.receive() } != null) Unit
            }
            rebuild(app)
        }
    }

    fun isShared(context: Context): Boolean =
        SettingsRepository.getInstance(context).shareWithNerdWidgets.value

    /** The saved snapshot, or null when it has to be rebuilt first. */
    fun current(context: Context): String? {
        val projection = latest
            ?: runCatching { JournalWidgetProjection(file(context).readFully().decodeToString()) }
                .getOrNull()?.also { latest = it }
        return projection
            ?.takeIf { it.isCurrent(Instant.now(), ZoneId.systemDefault(), isLocked(context)) }
            ?.json
    }

    /** Waits up to [timeoutMs] for a rebuild. It carries on and notifies if that isn't enough. */
    suspend fun awaitCurrent(context: Context, timeoutMs: Long): String? {
        val app = context.applicationContext
        val build = scope.async { buildLock.withLock { current(app) ?: buildLocked(app) } }
        return withTimeoutOrNull(timeoutMs) { build.await() }
    }

    /** The open todo an ID sent to Nerd Widgets stands for, or null once it is ticked or gone. */
    suspend fun findOpenTodo(context: Context, id: String): TodoIndexEntity? =
        withContext(Dispatchers.IO) {
            runCatching {
                val ids = JournalWidgetIds(idKey(context))
                JournalDatabase.getDatabase(context).todoIndexDao().getAllTodosSync()
                    .firstOrNull { !it.isChecked && ids.of(it) == id }
            }.getOrNull()
        }

    private suspend fun rebuild(app: Context) {
        buildLock.withLock { buildLocked(app) }
    }

    private suspend fun clear(app: Context) = buildLock.withLock {
        latest = null
        file(app).delete()
        notifyClient(app)
    }

    private fun buildLocked(app: Context): String? {
        if (!isShared(app) || JournalCacheState.rebuilding.value) return null
        return try {
            val now = Instant.now()
            val zone = ZoneId.systemDefault()
            val json = buildJournalWidgetSnapshot(
                sources = readSources(app, now.atZone(zone).toLocalDate()),
                ids = JournalWidgetIds(idKey(app)),
                now = now,
                zone = zone,
                locked = isLocked(app)
            )
            // Emptied while it was being read, so what was read may be half a journal.
            if (JournalCacheState.rebuilding.value) return null
            write(file(app), json.toByteArray())
            latest = JournalWidgetProjection(json)
            notifyClient(app)
            json
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't build the widget snapshot", e)
            null
        }
    }

    private fun readSources(app: Context, today: LocalDate): JournalWidgetSources {
        val database = JournalDatabase.getDatabase(app)
        val journal = database.journalCacheDao()
        // Outside the transaction: reading every entry would hold up a save.
        val languages = journal.getAllDaysSync(JOURNAL_ID).asSequence()
            .flatMap { it.entries }
            .map { it.replace(metadata, "") }
            .groupingBy(::detectDominantScriptSnapshot)
            .eachCount()
        return database.runInTransaction<JournalWidgetSources> {
            val matches = database.keywordMatchDao()
            val matched = matches
                .getKeywordIdsBetweenSync(today.withDayOfMonth(1).toString(), today.toString())
                .toSet()
            val indexed = matches.getCount() > 0
            val keywords = database.keywordDao().getAllKeywordsSync().filter { it.isEnabled }
            fun matchedOf(type: KeywordType): Int? {
                val ofType = keywords.filter { it.type == type.name }
                // No matches at all means the index hasn't been built, unless nothing is looked for.
                return if (ofType.isNotEmpty() && !indexed) null else ofType.count { it.id in matched }
            }
            JournalWidgetSources(
                days = journal.getDaySummariesSync(JOURNAL_ID),
                todos = database.todoIndexDao().getAllTodosSync()
                    .takeIf { TodoIndexRepository.getInstance(app).isBuilt() },
                events = database.eventIndexDao().getAllEventsSync()
                    .takeIf { EventIndexRepository.getInstance(app).isBuilt() },
                people = matchedOf(KeywordType.PERSON),
                places = matchedOf(KeywordType.PLACE),
                languages = languages
            )
        }
    }

    private val metadata = Regex("<!--.*?-->\\n?")

    /** Whether titles are withheld: a PIN is set and the user hasn't allowed them anyway. */
    private fun isLocked(context: Context): Boolean {
        val settings = SettingsRepository.getInstance(context)
        return settings.isPinEnabled.value && !settings.showTitlesWhileLocked.value
    }

    /** Carries no data. Nerd Widgets reads the provider again when it gets this. */
    private fun notifyClient(app: Context) {
        runCatching {
            app.sendBroadcast(Intent(ACTION_CHANGED).setClassName(CLIENT_PACKAGE, CLIENT_RECEIVER))
        }.onFailure { Log.w(TAG, "Couldn't notify Nerd Widgets", it) }
    }

    // Both files stay out of backups: one can hold titles, the other is this install's key.
    private fun file(context: Context) =
        AtomicFile(File(context.noBackupFilesDir, "journal_widget_snapshot.json"))

    @Synchronized
    private fun idKey(context: Context): ByteArray {
        val file = AtomicFile(File(context.noBackupFilesDir, "journal_widget_id_key"))
        runCatching { file.readFully() }.getOrNull()?.takeIf { it.size == 32 }?.let { return it }
        return ByteArray(32).also {
            SecureRandom().nextBytes(it)
            write(file, it)
        }
    }

    private fun write(file: AtomicFile, bytes: ByteArray) {
        val out = file.startWrite()
        try {
            out.write(bytes)
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }
}
