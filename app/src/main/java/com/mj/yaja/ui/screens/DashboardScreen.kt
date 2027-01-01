package com.mj.yaja.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RunningWithErrors
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import android.text.format.DateFormat
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mj.yaja.R
import com.mj.yaja.ui.design.AppEntranceStrength
import com.mj.yaja.ui.design.AppScreenReveal
import com.mj.yaja.ui.design.AppStaggeredEntrance
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.enterOrNone
import com.mj.yaja.ui.design.exitOrNone
import com.mj.yaja.ui.design.expressiveFabMotion
import com.mj.yaja.ui.design.expressivePressMotion
import com.mj.yaja.ui.design.rememberAppEntrance
import com.mj.yaja.ui.theme.DataFontScaleWrapper
import com.mj.yaja.ui.theme.contentTextStyle
import com.mj.yaja.ui.utils.MarkdownUtils
import com.mj.yaja.ui.viewmodel.JournalViewModel
import java.text.BreakIterator
import java.text.NumberFormat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
        viewModel: JournalViewModel,
        onOpenDrawer: () -> Unit,
        onNavigateToAddEntry: () -> Unit,
        onOpenToday: () -> Unit,
        onNavigateToCalendar: () -> Unit,
        onNavigateToTimeline: () -> Unit,
        onNavigateToStatistics: () -> Unit,
        onNavigateToBackup: () -> Unit,
        onNavigateToTasks: () -> Unit,
        onNavigateToSettings: () -> Unit
) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val todos by viewModel.todos.collectAsStateWithLifecycle()
        val events by viewModel.events.collectAsStateWithLifecycle()
        val allTimeStats by viewModel.allTimeStats.collectAsStateWithLifecycle()
        val lastBackupTimestamp by viewModel.lastBackupTimestamp.collectAsStateWithLifecycle()
        val backupReminderDays by viewModel.backupReminderDays.collectAsStateWithLifecycle()
        // Rolls over at local midnight. This screen can stay composed across one (backgrounded
        // overnight, timezone travel), and a frozen "today" would leave the hero card, week
        // strip and streak filtering silently wrong. It waits for the boundary rather than
        // polling, so the whole screen recomposes once a day; the clock inside the hero card
        // ticks on its own, where only that card pays for it.
        // The wait alone isn't enough: delay() runs on the uptime clock, which stops while the
        // phone is in deep sleep, so a dashboard left open overnight woke up still on yesterday.
        // Restarting on every resume re-reads the wall clock before anything can be tapped.
        val lifecycleOwner = LocalLifecycleOwner.current
        val today by produceState(initialValue = LocalDate.now(), lifecycleOwner) {
                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        while (true) {
                                val at = LocalDateTime.now()
                                value = at.toLocalDate()
                                val nextMidnight = at.toLocalDate().plusDays(1).atStartOfDay()
                                delay(Duration.between(at, nextMidnight).toMillis().coerceAtLeast(1_000L))
                        }
                }
        }

        // Same formula JournalScaffold.kt uses for the drawer's backup-reminder dot — kept in
        // sync here so the dashboard chip and the drawer agree on when a backup is "due".
        val backupTooOld = remember(lastBackupTimestamp, backupReminderDays, today) {
                if (backupReminderDays <= 0) {
                        false
                } else if (lastBackupTimestamp <= 0L) {
                        true
                } else {
                        val ageMillis = (System.currentTimeMillis() - lastBackupTimestamp).coerceAtLeast(0L)
                        ageMillis > backupReminderDays * 24L * 60L * 60L * 1000L
                }
        }

        // Whole days since the last backup, for the overdue chip; null when there has never been one.
        val backupAgeDays = remember(lastBackupTimestamp, today) {
                if (lastBackupTimestamp <= 0L) {
                        null
                } else {
                        val ageMillis = (System.currentTimeMillis() - lastBackupTimestamp).coerceAtLeast(0L)
                        (ageMillis / (24L * 60L * 60L * 1000L)).toInt()
                }
        }

        // The overview row used to load all-time statistics -- a read of every day in the journal
        // -- for three numbers. Days and streaks now come from the in-memory date set and the
        // entry total from the persisted count. The full load only runs while that count is
        // unknown (a fresh install the cache hasn't counted yet).
        val lastKnownEntryCount by viewModel.lastKnownEntryCount.collectAsStateWithLifecycle()
        val entryCountKnown = lastKnownEntryCount >= 0
        LaunchedEffect(entryCountKnown) {
                if (!entryCountKnown) viewModel.ensureStatisticsLoaded(StatisticsPeriod.ALL_TIME)
        }
        val journalSummary = remember(uiState.datesWithEntries, today) {
                summarizeJournalDates(uiState.datesWithEntries, today)
        }
        val totalEntries = if (entryCountKnown) lastKnownEntryCount else allTimeStats?.totalEntries ?: 0

        val hasTodayEntry = today in uiState.datesWithEntries
        val hasAnyEntries = uiState.datesWithEntries.isNotEmpty()

        var todayPreview by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(hasTodayEntry, today) {
                // Same per-date cache as Recent: a save invalidates its date, so this stays current
                // while repeat visits skip the disk read.
                todayPreview = if (hasTodayEntry) {
                        viewModel.getDashboardRecentSnapshot(listOf(today))[today]?.latestPreview?.let(::flattenPreview)
                } else {
                        null
                }
        }

        // Keyed on today too: without it the counts kept yesterday's date after a midnight rollover.
        val openTodosToday = remember(todos, today) { todos.count { it.date == today && !it.isChecked } }
        val eventsToday = remember(events, today) { events.count { it.date == today } }
        // Both lists are already in memory for the counts above; the glance row only ever looked
        // at today, so a task left unfinished on Monday and a birthday tomorrow were invisible on
        // what is now the default screen. Filtering them costs no extra IO.
        val overdueTodos = remember(todos, today) {
                todos.count { !it.isChecked && it.date.isBefore(today) }
        }
        val upcomingEvents = remember(events, today) {
                val horizon = today.plusDays(UPCOMING_HORIZON_DAYS)
                events.count { it.date.isAfter(today) && !it.date.isAfter(horizon) }
        }

        val showBottomBar by viewModel.showBottomBar.collectAsStateWithLifecycle()
        val navigationChromeMode by viewModel.navigationChromeMode.collectAsStateWithLifecycle()
        val showBottomPanelLabels by viewModel.showBottomPanelLabels.collectAsStateWithLifecycle()
        val fabBottomPadding =
                if (showBottomBar) {
                        when (navigationChromeMode) {
                                com.mj.yaja.data.NavigationChromeMode.EXPRESSIVE_PANEL -> {
                                        if (showBottomPanelLabels) 92.dp else 76.dp
                                }
                                com.mj.yaja.data.NavigationChromeMode.FLOATING_BAR -> 0.dp
                        }
                } else {
                        0.dp
                }

        // "Recent" excludes today (it's the hero) and any future-dated entries — those aren't
        // actually recent, they just sort first if allowed to slip into a plain date compare.
        val recentDates = remember(uiState.datesWithEntries, today) {
                uiState.datesWithEntries.filter { it != today && !it.isAfter(today) }
                        .sortedDescending()
                        .take(3)
        }
        // Todo counts are already in memory (`todos`), so they're derived synchronously and kept
        // out of the IO-bound effect below — otherwise checking a box anywhere in the app would
        // retrigger a disk read for every recent entry just to redraw an unrelated number.
        val recentTodoCounts = remember(todos, recentDates) {
                val byDate = todos.groupingBy { it.date }.eachCount()
                recentDates.associateWith { byDate[it] ?: 0 }
        }
        var recentDetails by remember { mutableStateOf<Map<LocalDate, DashboardRecentDetail>>(emptyMap()) }
        LaunchedEffect(recentDates) {
                if (recentDates.isEmpty()) {
                        recentDetails = emptyMap()
                        return@LaunchedEffect
                }
                // ViewModel-level cache: only dates not already cached hit disk, and repeat
                // dashboard visits (e.g. the long-press Home/Today toggle) come back instantly.
                recentDetails = viewModel.getDashboardRecentSnapshot(recentDates).mapValues { (_, snapshot) ->
                        DashboardRecentDetail(
                                preview = snapshot.preview?.let(::flattenPreview).orEmpty(),
                                wordCount = snapshot.wordCount
                        )
                }
        }

        // Past years with an entry on this exact month/day, newest first — the same "on this day"
        // matching Lookback uses, but scoped to today specifically rather than whatever date
        // happens to be selected elsewhere in the app (viewModel.ensureLookbackLoaded() is tied
        // to uiState.selectedDate, which this screen doesn't own). Capped so a long-kept journal
        // doesn't push the week strip off screen.
        val onThisDayDates = remember(uiState.datesWithEntries, today) {
                uiState.datesWithEntries
                        .filter { it.isBefore(today) && it.month == today.month && it.dayOfMonth == today.dayOfMonth }
                        .sortedDescending()
                        .take(ON_THIS_DAY_MAX_YEARS)
        }
        var onThisDayPreviews by remember { mutableStateOf<Map<LocalDate, String?>>(emptyMap()) }
        LaunchedEffect(onThisDayDates) {
                onThisDayPreviews = if (onThisDayDates.isEmpty()) {
                        emptyMap()
                } else {
                        viewModel.getDashboardRecentSnapshot(onThisDayDates)
                                .mapValues { (_, snapshot) -> snapshot.preview?.let(::flattenPreview) }
                }
        }

        // Word counts for the week strip. Deliberately not viewModel.heatmapData: that flow is
        // only filled by ensureHeatmapDataLoaded(), which scans every date the journal has ever
        // held. This is the same per-date metrics call the Recent rows already make, bounded to
        // the seven days actually on screen.
        val weekDates = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
        var weekWordCounts by remember { mutableStateOf<Map<LocalDate, Int>>(emptyMap()) }
        LaunchedEffect(weekDates, uiState.datesWithEntries) {
                val written = weekDates.filter { it in uiState.datesWithEntries }
                weekWordCounts = if (written.isEmpty()) {
                        emptyMap()
                } else {
                        viewModel.getTimelineMetrics(written).mapValues { (_, metrics) -> metrics.wordCount }
                }
        }

        // The hero card and FAB are about today, but Home/AddEntry act on uiState.selectedDate,
        // which can still point at a past day (a Recent/week-strip tap earlier, or the app
        // resumed after midnight). Pin it to today first so writes never land on a stale day.
        // Reads the wall clock at tap time rather than `today`, which can lag a rollover briefly.
        val selectTodayThen: (() -> Unit) -> () -> Unit = { action ->
                {
                        val now = LocalDate.now()
                        if (uiState.selectedDate != now) {
                                viewModel.selectDate(now, source = "dashboard_today")
                        }
                        action()
                }
        }

        // Always a new entry: drop any entry left open for editing, or it would reopen here.
        val writeToday = selectTodayThen {
                viewModel.clearEditing()
                onNavigateToAddEntry()
        }

        // The FAB repeats the hero button, so it only appears once that has scrolled away.
        val scrollState = rememberScrollState()
        var heroButtonBottomPx by remember { mutableIntStateOf(Int.MAX_VALUE) }
        val heroButtonGone by remember { derivedStateOf { scrollState.value > heroButtonBottomPx } }
        val motionPreference = LocalAnimationPreference.current

        val entranceTriggered = rememberAppEntrance()
        val fabInteractionSource = remember { MutableInteractionSource() }

        Scaffold(
                topBar = {
                        DashboardTopBar(
                                onOpenDrawer = onOpenDrawer,
                                onSearch = {
                                        // Home's search field is always there but unfocused, so
                                        // landing on it alone left the tap looking like it did nothing.
                                        viewModel.requestSearchFocus()
                                        onOpenToday()
                                },
                                onSettings = onNavigateToSettings
                        )
                },
                floatingActionButton = {
                        AnimatedVisibility(
                                visible = heroButtonGone,
                                enter = motionPreference.enterOrNone(fadeIn() + scaleIn()),
                                exit = motionPreference.exitOrNone(fadeOut() + scaleOut())
                        ) {
                        androidx.compose.material3.FloatingActionButton(
                                onClick = writeToday,
                                interactionSource = fabInteractionSource,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                // Matches the 64dp FABs on the Today screen (HomeFabCluster) —
                                // the M3 default (56dp) reads visibly smaller next to them —
                                // and the same press scale/lift/rotate they use.
                                modifier = Modifier
                                        .padding(bottom = fabBottomPadding)
                                        .size(64.dp)
                                        .expressiveFabMotion(fabInteractionSource)
                        ) {
                                Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = stringResource(
                                                if (hasTodayEntry) R.string.dashboard_continue_today
                                                else R.string.dashboard_write_today
                                        )
                                )
                        }
                        }
                },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.navigationBars.union(WindowInsets.ime)
        ) { paddingValues ->
                AppScreenReveal(visible = true, modifier = Modifier.fillMaxSize()) {
                        Column(
                                modifier = Modifier
                                        .fillMaxSize()
                                        .padding(paddingValues)
                                        .verticalScroll(scrollState)
                                        .padding(horizontal = 16.dp)
                        ) {
                                Spacer(modifier = Modifier.height(4.dp))

                                AppStaggeredEntrance(
                                        visible = entranceTriggered,
                                        index = 0,
                                        strength = AppEntranceStrength.HERO
                                ) {
                                        DashboardTodayHeroCard(
                                                today = today,
                                                hasTodayEntry = hasTodayEntry,
                                                hasAnyEntries = hasAnyEntries,
                                                todayPreview = todayPreview,
                                                openTodosToday = openTodosToday,
                                                eventsToday = eventsToday,
                                                overdueTodos = overdueTodos,
                                                upcomingEvents = upcomingEvents,
                                                backupOverdue = backupTooOld,
                                                backupAgeDays = backupAgeDays,
                                                onWriteOrContinue = writeToday,
                                                onWriteButtonPlaced = { heroButtonBottomPx = it },
                                                onOpenGlance = selectTodayThen(onOpenToday),
                                                onBackupClick = onNavigateToBackup,
                                                onOpenTasks = onNavigateToTasks
                                        )
                                }

                                if (onThisDayDates.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        AppStaggeredEntrance(
                                                visible = entranceTriggered,
                                                index = 1,
                                                strength = AppEntranceStrength.SECTION
                                        ) {
                                                DashboardOnThisDayCard(
                                                        today = today,
                                                        dates = onThisDayDates,
                                                        previews = onThisDayPreviews,
                                                        onOpenDate = { date ->
                                                                viewModel.selectDate(
                                                                        date,
                                                                        source = "dashboard_on_this_day"
                                                                )
                                                                onOpenToday()
                                                        }
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                AppStaggeredEntrance(
                                        visible = entranceTriggered,
                                        index = 2,
                                        strength = AppEntranceStrength.SECTION
                                ) {
                                        DashboardWeekSection(
                                                today = today,
                                                datesWithEntries = uiState.datesWithEntries,
                                                wordCounts = weekWordCounts,
                                                onOpenDate = { date ->
                                                        viewModel.selectDate(date, source = "dashboard_week_strip")
                                                        onOpenToday()
                                                }
                                        )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                AppStaggeredEntrance(
                                        visible = entranceTriggered,
                                        index = 3,
                                        strength = AppEntranceStrength.SECTION
                                ) {
                                        DashboardOverviewRow(
                                                totalDaysWithEntries = journalSummary.daysWritten,
                                                totalEntries = totalEntries,
                                                currentStreak = journalSummary.currentStreak,
                                                longestStreak = journalSummary.longestStreak,
                                                onDaysClick = onNavigateToCalendar,
                                                onEntriesClick = onNavigateToTimeline,
                                                onStreakClick = onNavigateToStatistics
                                        )
                                }

                                if (recentDates.isNotEmpty()) {
                                        // Less than the other gaps: the header's 48dp tap target
                                        // already brings its own space.
                                        Spacer(modifier = Modifier.height(6.dp))
                                        AppStaggeredEntrance(
                                                visible = entranceTriggered,
                                                index = 4,
                                                strength = AppEntranceStrength.SECTION
                                        ) {
                                                DashboardRecentSection(
                                                        dates = recentDates,
                                                        details = recentDetails,
                                                        todoCounts = recentTodoCounts,
                                                        onAllEntries = onNavigateToTimeline,
                                                        onOpenDate = { date ->
                                                                viewModel.selectDate(date, source = "dashboard_recent_entry")
                                                                onOpenToday()
                                                        }
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(fabBottomPadding + 88.dp))
                        }
                }
        }
}

// One row per time of day, shuffled per visit by DashboardTodayHeroCard. The first of each is
// the plain greeting; the rest are there so the screen does not read the same way twice running.
// Keep new entries short -- the hero renders them at 25sp with no maxLines, so a long line wraps
// and pushes the card taller, and translations run longer than the English still.
private val MORNING_GREETINGS = intArrayOf(
        R.string.dashboard_greeting_morning,
        R.string.dashboard_greeting_morning_alt,
        R.string.dashboard_greeting_morning_alt2,
        R.string.dashboard_greeting_morning_alt3,
        R.string.dashboard_greeting_morning_alt4,
        R.string.dashboard_greeting_morning_alt5,
        R.string.dashboard_greeting_morning_alt6,
        R.string.dashboard_greeting_morning_alt7,
        R.string.dashboard_greeting_morning_alt8,
        R.string.dashboard_greeting_morning_alt9,
        R.string.dashboard_greeting_morning_alt10,
        R.string.dashboard_greeting_morning_alt11,
        R.string.dashboard_greeting_morning_alt12,
        R.string.dashboard_greeting_morning_alt13,
        R.string.dashboard_greeting_morning_alt14,
        R.string.dashboard_greeting_morning_alt15
)
private val AFTERNOON_GREETINGS = intArrayOf(
        R.string.dashboard_greeting_afternoon,
        R.string.dashboard_greeting_afternoon_alt,
        R.string.dashboard_greeting_afternoon_alt2,
        R.string.dashboard_greeting_afternoon_alt3,
        R.string.dashboard_greeting_afternoon_alt4,
        R.string.dashboard_greeting_afternoon_alt5,
        R.string.dashboard_greeting_afternoon_alt6,
        R.string.dashboard_greeting_afternoon_alt7,
        R.string.dashboard_greeting_afternoon_alt8,
        R.string.dashboard_greeting_afternoon_alt9,
        R.string.dashboard_greeting_afternoon_alt10,
        R.string.dashboard_greeting_afternoon_alt11,
        R.string.dashboard_greeting_afternoon_alt12,
        R.string.dashboard_greeting_afternoon_alt13,
        R.string.dashboard_greeting_afternoon_alt14,
        R.string.dashboard_greeting_afternoon_alt15
)
private val EVENING_GREETINGS = intArrayOf(
        R.string.dashboard_greeting_evening,
        R.string.dashboard_greeting_evening_alt,
        R.string.dashboard_greeting_evening_alt2,
        R.string.dashboard_greeting_evening_alt3,
        R.string.dashboard_greeting_evening_alt4,
        R.string.dashboard_greeting_evening_alt5,
        R.string.dashboard_greeting_evening_alt6,
        R.string.dashboard_greeting_evening_alt7,
        R.string.dashboard_greeting_evening_alt8,
        R.string.dashboard_greeting_evening_alt9,
        R.string.dashboard_greeting_evening_alt10,
        R.string.dashboard_greeting_evening_alt11,
        R.string.dashboard_greeting_evening_alt12,
        R.string.dashboard_greeting_evening_alt13,
        R.string.dashboard_greeting_evening_alt14,
        R.string.dashboard_greeting_evening_alt15
)
private val NIGHT_GREETINGS = intArrayOf(
        R.string.dashboard_greeting_night,
        R.string.dashboard_greeting_night_alt,
        R.string.dashboard_greeting_night_alt2,
        R.string.dashboard_greeting_night_alt3,
        R.string.dashboard_greeting_night_alt4,
        R.string.dashboard_greeting_night_alt5,
        R.string.dashboard_greeting_night_alt6,
        R.string.dashboard_greeting_night_alt7,
        R.string.dashboard_greeting_night_alt8,
        R.string.dashboard_greeting_night_alt9,
        R.string.dashboard_greeting_night_alt10,
        R.string.dashboard_greeting_night_alt11,
        R.string.dashboard_greeting_night_alt12,
        R.string.dashboard_greeting_night_alt13,
        R.string.dashboard_greeting_night_alt14,
        R.string.dashboard_greeting_night_alt15
)

/** Lightest fill a day with any writing at all gets, before volume scales it up to full. */
private const val WEEK_INTENSITY_FLOOR = 0.35f

/**
 * Longest hero quote shown before the trailing cursor glyph replaces the closing quote. Sized to
 * fill the preview's two lines; at 60 it stopped partway through the first.
 */
private const val HERO_PREVIEW_MAX_CHARS = 120

/** Most "on this day" cards shown at once, newest years first. */
private const val ON_THIS_DAY_MAX_YEARS = 3

/** Shown under the greeting on a day with nothing written yet, rolled once per visit. */
private val WRITING_PROMPTS = intArrayOf(
        R.string.dashboard_prompt_1,
        R.string.dashboard_prompt_2,
        R.string.dashboard_prompt_3,
        R.string.dashboard_prompt_4,
        R.string.dashboard_prompt_5,
        R.string.dashboard_prompt_6,
        R.string.dashboard_prompt_7,
        R.string.dashboard_prompt_8
)

private val PREVIEW_LINE_BREAKS = Regex("\\s*\\n\\s*")

/**
 * Metadata stripped and line breaks folded into spaces. Unfolded, an entry that opens with a
 * short line (a time, a heading) spent its two preview lines on that and an ellipsis.
 */
private fun flattenPreview(raw: String): String =
        MarkdownUtils.stripMetadata(raw).trim().replace(PREVIEW_LINE_BREAKS, " ")

private data class DashboardJournalSummary(
        val daysWritten: Int,
        val currentStreak: Int,
        val longestStreak: Int
)

/**
 * Days, current streak and longest streak from the date set alone, matching
 * buildAllTimeStatsSnapshot: a streak stays alive through a today that has no entry yet.
 */
private fun summarizeJournalDates(dates: Set<LocalDate>, today: LocalDate): DashboardJournalSummary {
        if (dates.isEmpty()) return DashboardJournalSummary(0, 0, 0)
        var currentStreak = 0
        var cursor = if (today in dates) today else today.minusDays(1)
        while (cursor in dates) {
                currentStreak++
                cursor = cursor.minusDays(1)
        }
        var longestStreak = 0
        var run = 0
        var previous: LocalDate? = null
        for (date in dates.sorted()) {
                run = if (previous?.plusDays(1) == date) run + 1 else 1
                longestStreak = maxOf(longestStreak, run)
                previous = date
        }
        return DashboardJournalSummary(dates.size, currentStreak, longestStreak)
}

/**
 * Truncates to at most [max] UTF-16 units without splitting a grapheme cluster, so an emoji or
 * a combining sequence that straddles the limit is dropped whole rather than left half-rendered.
 */
private fun takeGraphemes(text: String, max: Int): String {
        if (text.length <= max) return text
        val iterator = BreakIterator.getCharacterInstance().apply { setText(text) }
        val end = iterator.preceding(max + 1)
        return if (end == BreakIterator.DONE || end == 0) text.take(max) else text.substring(0, end)
}

private data class DashboardRecentDetail(
        val preview: String,
        val wordCount: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(onOpenDrawer: () -> Unit, onSearch: () -> Unit, onSettings: () -> Unit) {
        Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
        ) {
                Column(
                        modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                        Row(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                IconButton(onClick = onOpenDrawer, modifier = Modifier.size(44.dp)) {
                                        Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = stringResource(R.string.nav_cd_menu),
                                                tint = MaterialTheme.colorScheme.onSurface
                                        )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                        text = stringResource(R.string.dashboard_title),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 19.sp,
                                                letterSpacing = (-0.19).sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                )
                                Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = onSearch, modifier = Modifier.size(48.dp)) {
                                                        Icon(
                                                                imageVector = Icons.Rounded.Search,
                                                                contentDescription = stringResource(R.string.home_cd_search),
                                                                tint = MaterialTheme.colorScheme.onSurface
                                                        )
                                                }
                                                IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) {
                                                        Icon(
                                                                imageVector = Icons.Rounded.Settings,
                                                                contentDescription = stringResource(R.string.nav_settings),
                                                                tint = MaterialTheme.colorScheme.onSurface
                                                        )
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun DashboardTodayHeroCard(
        today: LocalDate,
        hasTodayEntry: Boolean,
        hasAnyEntries: Boolean,
        todayPreview: String?,
        openTodosToday: Int,
        eventsToday: Int,
        overdueTodos: Int,
        upcomingEvents: Int,
        backupOverdue: Boolean,
        backupAgeDays: Int?,
        onWriteOrContinue: () -> Unit,
        onWriteButtonPlaced: (bottomPx: Int) -> Unit,
        onOpenGlance: () -> Unit,
        onBackupClick: () -> Unit,
        onOpenTasks: () -> Unit
) {
        // Scoped here rather than to the screen: this is the only thing on the dashboard that
        // shows a clock, and reading the tick further up recomposed the whole screen every minute.
        val now by produceState(initialValue = LocalTime.now()) {
                while (true) {
                        delay(60_000L - System.currentTimeMillis() % 60_000L)
                        value = LocalTime.now()
                }
        }
        val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE '·' d MMMM", Locale.getDefault()) }
        // Follows the phone's 12/24-hour setting; a fixed "HH:mm" showed 24-hour time to
        // everyone. Read each composition so flipping the setting takes effect on the next tick.
        val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
        val timeFormatter = remember(is24Hour) {
                DateTimeFormatter.ofPattern(
                        DateFormat.getBestDateTimePattern(Locale.getDefault(), if (is24Hour) "Hm" else "hm")
                )
        }
        // Derived from `now` (the same instant already shown in the meta row) rather than a
        // separately cached clock read, so it can't drift out of sync with the displayed time
        // or freeze on the hour it first composed at.
        // Rolled once per visit to the screen and then held: this card recomposes on every
        // minute tick, so re-rolling inline would swap the greeting out from under someone
        // mid-read. remember() gives a fresh one each time the dashboard is opened instead.
        val greetingRoll = remember { Random.nextInt() }
        val greetings = greetingsFor(
                pool = when (now.hour) {
                        in 5..11 -> MORNING_GREETINGS
                        in 12..16 -> AFTERNOON_GREETINGS
                        in 17..21 -> EVENING_GREETINGS
                        else -> NIGHT_GREETINGS
                },
                hasTodayEntry = hasTodayEntry
        )
        val greeting = greetings[greetingRoll.mod(greetings.size)]
        // Truncated on a grapheme boundary: a plain take() cuts UTF-16 units, so an emoji (or
        // any combining sequence) straddling the limit rendered as half a character.
        val heroPreview = remember(todayPreview) {
                todayPreview?.let { takeGraphemes(it, HERO_PREVIEW_MAX_CHARS) }
        }
        val heroPreviewTruncated = heroPreview != null && heroPreview.length < todayPreview!!.length
        // A day whose entry is only metadata (a mood, tags) has no preview text. It isn't empty,
        // so saying "nothing written" next to a Continue button was wrong; show no line instead.
        // An unwritten day gets a writing prompt instead of a flat "nothing yet", rolled from the
        // same per-visit seed as the greeting so it holds still across minute ticks. A brand-new
        // journal keeps the plain line.
        val statusText = when {
                !hasTodayEntry && hasAnyEntries ->
                        stringResource(WRITING_PROMPTS[(greetingRoll ushr 8).mod(WRITING_PROMPTS.size)])
                !hasTodayEntry -> stringResource(R.string.dashboard_status_empty)
                heroPreview.isNullOrBlank() -> null
                else -> heroPreview
        }

        Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
        ) {
                Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 14.dp)) {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                        ) {
                                Text(
                                        text = today.format(dateFormatter).uppercase(Locale.getDefault()),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.7.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                        text = now.format(timeFormatter),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                                text = stringResource(greeting),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 25.sp,
                                        letterSpacing = (-0.25).sp,
                                        lineHeight = 27.5.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                        )

                        if (statusText != null) {
                                Spacer(modifier = Modifier.height(7.dp))

                                Text(
                                        text = buildAnnotatedString {
                                                if (hasTodayEntry && !heroPreview.isNullOrBlank()) {
                                                        append("“$statusText")
                                                        if (heroPreviewTruncated) {
                                                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                                                        append("▌")
                                                                }
                                                        } else {
                                                                append("”")
                                                        }
                                                } else {
                                                        append(statusText)
                                                }
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.85.sp),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val writeButtonInteraction = remember { MutableInteractionSource() }
                        val cardTopPaddingPx = with(LocalDensity.current) { 18.dp.roundToPx() }
                        Surface(
                                onClick = onWriteOrContinue,
                                interactionSource = writeButtonInteraction,
                                color = MaterialTheme.colorScheme.primary,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        // Measured from the card's top, which sits at the top of
                                        // the scrolling content.
                                        .onGloballyPositioned {
                                                onWriteButtonPlaced(
                                                        cardTopPaddingPx +
                                                                it.positionInParent().y.toInt() +
                                                                it.size.height
                                                )
                                        }
                                        .expressivePressMotion(writeButtonInteraction, pressedScale = 0.97f)
                        ) {
                                Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Icon(
                                                imageVector = if (hasTodayEntry) Icons.Rounded.EditNote else Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                                text = stringResource(
                                                        when {
                                                                !hasAnyEntries -> R.string.dashboard_write_first_entry
                                                                hasTodayEntry -> R.string.dashboard_continue_today
                                                                else -> R.string.dashboard_write_today
                                                        }
                                                ),
                                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                        )
                                }
                        }

                        // Each row below shows only when it has something to say; "0 to-dos ·
                        // 0 events" was noise on most days. The divider goes when they all do.
                        val showGlance = openTodosToday > 0 || eventsToday > 0
                        val showAhead = overdueTodos > 0 || upcomingEvents > 0
                        if (showGlance || showAhead || backupOverdue) {
                                Spacer(modifier = Modifier.height(12.dp))
                                androidx.compose.material3.HorizontalDivider(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (showGlance) {
                                val glanceInteraction = remember { MutableInteractionSource() }
                                Row(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Row(
                                                modifier = Modifier
                                                        .weight(1f)
                                                        .expressivePressMotion(glanceInteraction, pressedScale = 0.97f)
                                                        .clickable(
                                                                interactionSource = glanceInteraction,
                                                                indication = LocalIndication.current,
                                                                onClick = onOpenGlance
                                                        ),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                DashboardGlanceGroup(
                                                        icon = Icons.Rounded.Checklist,
                                                        text = stringResource(R.string.dashboard_glance_todos_format, openTodosToday),
                                                        active = openTodosToday > 0
                                                )
                                                Spacer(modifier = Modifier.width(16.dp))
                                                DashboardGlanceGroup(
                                                        icon = Icons.Rounded.Event,
                                                        text = stringResource(R.string.dashboard_glance_events_format, eventsToday),
                                                        active = eventsToday > 0
                                                )
                                        }
                                        Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                        )
                                }
                        }

                        if (showAhead) {
                                if (showGlance) Spacer(modifier = Modifier.height(10.dp))
                                val aheadInteraction = remember { MutableInteractionSource() }
                                Row(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                                .expressivePressMotion(aheadInteraction, pressedScale = 0.97f)
                                                .clickable(
                                                        interactionSource = aheadInteraction,
                                                        indication = LocalIndication.current,
                                                        onClick = onOpenTasks
                                                ),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        if (overdueTodos > 0) {
                                                DashboardGlanceGroup(
                                                        icon = Icons.Rounded.RunningWithErrors,
                                                        text = stringResource(
                                                                R.string.dashboard_glance_overdue_format,
                                                                overdueTodos
                                                        ),
                                                        active = true,
                                                        activeTint = MaterialTheme.colorScheme.error
                                                )
                                        }
                                        if (overdueTodos > 0 && upcomingEvents > 0) {
                                                Spacer(modifier = Modifier.width(16.dp))
                                        }
                                        if (upcomingEvents > 0) {
                                                DashboardGlanceGroup(
                                                        icon = Icons.Rounded.Upcoming,
                                                        text = stringResource(
                                                                R.string.dashboard_glance_upcoming_format,
                                                                upcomingEvents
                                                        ),
                                                        active = true
                                                )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                        )
                                }
                        }

                        if (backupOverdue) {
                                if (showGlance || showAhead) Spacer(modifier = Modifier.height(10.dp))
                                val backupInteraction = remember { MutableInteractionSource() }
                                Row(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))
                                                .expressivePressMotion(backupInteraction, pressedScale = 0.97f)
                                                .clickable(
                                                        interactionSource = backupInteraction,
                                                        indication = LocalIndication.current,
                                                        onClick = onBackupClick
                                                )
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Icon(
                                                imageVector = Icons.Rounded.Backup,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val overdueLabel = stringResource(R.string.dashboard_backup_overdue)
                                        Text(
                                                // The age is what makes the chip worth acting on. With no
                                                // backup ever taken there is no age to give.
                                                text = if (backupAgeDays != null) {
                                                        "$overdueLabel · " + pluralStringResource(
                                                                R.plurals.todos_relative_days_ago,
                                                                backupAgeDays,
                                                                backupAgeDays
                                                        )
                                                } else {
                                                        overdueLabel
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(16.dp)
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun DashboardGlanceGroup(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        text: String,
        active: Boolean,
        activeTint: Color = MaterialTheme.colorScheme.primary
) {
        Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(if (active) 1f else 0.55f)
        ) {
                Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active) activeTint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )
        }
}

@Composable
private fun DashboardWeekSection(
        today: LocalDate,
        datesWithEntries: Set<LocalDate>,
        wordCounts: Map<LocalDate, Int>,
        onOpenDate: (LocalDate) -> Unit
) {
        // Emits several siblings, and every caller places sections inside AppStaggeredEntrance,
        // which hosts its content in a Box -- unwrapped, the header drew on top of the row below it.
        Column(modifier = Modifier.fillMaxWidth()) {
                val days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
                // Scaled against the busiest day of this week rather than a fixed word target, so the
                // strip stays readable for a one-line-a-day writer and a thousand-word-a-day one alike.
                val busiestDay = remember(wordCounts) { wordCounts.values.maxOrNull() ?: 0 }
                val writtenCount = remember(days, datesWithEntries) { days.count { it in datesWithEntries } }
                val weekWords = remember(wordCounts) { wordCounts.values.sum() }

                Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                ) {
                        Text(
                                text = stringResource(R.string.dashboard_section_this_week),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.7.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                                text = buildAnnotatedString {
                                        append(
                                                stringResource(
                                                        R.string.dashboard_week_summary_format,
                                                        writtenCount
                                                )
                                        )
                                        append(" · ")
                                        // Words written, not the streak: the streak tile below already
                                        // shows that, so the header repeated it.
                                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                                append(stringResource(R.string.dashboard_words_count_format, weekWords))
                                        }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                        val accessibleDateFormatter = remember {
                                DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                        }
                        days.forEach { date ->
                                val isWritten = date in datesWithEntries
                                val isToday = date == today
                                // A written day never drops below the floor, so "wrote something" stays
                                // legible even next to a day twenty times its length. The ratio is
                                // square-rooted first: linear, one long entry pins the top of the scale
                                // and flattens every ordinary day together down at the floor.
                                val volume = if (!isWritten || busiestDay <= 0) {
                                        0f
                                } else {
                                        val words = wordCounts[date] ?: 0
                                        val share = (words.toFloat() / busiestDay.toFloat()).coerceIn(0f, 1f)
                                        WEEK_INTENSITY_FLOOR + (1f - WEEK_INTENSITY_FLOOR) * sqrt(share)
                                }
                                val colors = MaterialTheme.colorScheme
                                val dayFill = if (isWritten) {
                                        colors.primaryContainer.copy(alpha = 0.9f * volume)
                                } else {
                                        Color.Transparent
                                }
                                val dayInteraction = remember(date) { MutableInteractionSource() }
                                val dayDescription = remember(date) { date.format(accessibleDateFormatter) }
                                Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        Text(
                                                text = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp),
                                                color = if (isToday) {
                                                        MaterialTheme.colorScheme.primary
                                                } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                        )
                                        Spacer(modifier = Modifier.height(7.dp))
                                        Box(
                                                modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(dayFill)
                                                        .then(
                                                                when {
                                                                        isToday -> Modifier.border(
                                                                                width = 2.dp,
                                                                                color = MaterialTheme.colorScheme.primary,
                                                                                shape = CircleShape
                                                                        )
                                                                        !isWritten -> Modifier.border(
                                                                                width = 1.dp,
                                                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f),
                                                                                shape = CircleShape
                                                                        )
                                                                        else -> Modifier
                                                                }
                                                        )
                                                        .expressivePressMotion(dayInteraction, pressedScale = 0.88f)
                                                        .clickable(
                                                                interactionSource = dayInteraction,
                                                                indication = LocalIndication.current,
                                                                onClick = { onOpenDate(date) }
                                                        )
                                                        // Without this the target announces as "30" with
                                                        // no month, year, or hint that it opens a date.
                                                        .semantics(mergeDescendants = true) {
                                                                contentDescription = dayDescription
                                                        },
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Text(
                                                        text = date.dayOfMonth.toString(),
                                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                                        fontWeight = if (isWritten) FontWeight.Bold else FontWeight.Normal,
                                                        // The fill is translucent, so a fixed colour can't suit
                                                        // every volume; pick one against what is really drawn.
                                                        // Written first: the ring still marks today.
                                                        color = when {
                                                                isWritten -> readableOn(
                                                                        dayFill.compositeOver(colors.background),
                                                                        listOf(colors.onPrimaryContainer, colors.onSurface)
                                                                )
                                                                isToday -> colors.primary
                                                                else -> colors.onSurfaceVariant
                                                        }
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun DashboardOverviewRow(
        totalDaysWithEntries: Int,
        totalEntries: Int,
        currentStreak: Int,
        longestStreak: Int,
        onDaysClick: () -> Unit,
        onEntriesClick: () -> Unit,
        onStreakClick: () -> Unit
) {
        val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.getDefault()) }
        // Sized to the tallest tile so all three match: the streak tile's "Best" caption otherwise
        // made it taller than its neighbours.
        Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
                DashboardStatTile(
                        modifier = Modifier.weight(1f),
                        value = numberFormat.format(totalDaysWithEntries),
                        label = stringResource(R.string.dashboard_stat_days),
                        onClick = onDaysClick
                )
                DashboardStatTile(
                        modifier = Modifier.weight(1f),
                        value = numberFormat.format(totalEntries),
                        label = stringResource(R.string.dashboard_stat_entries),
                        onClick = onEntriesClick
                )
                DashboardStatTile(
                        modifier = Modifier.weight(1f),
                        value = numberFormat.format(currentStreak),
                        label = stringResource(R.string.dashboard_stat_streak),
                        // Longest-ever streak is already computed as part of the same stats
                        // snapshot and otherwise sits unused — showing it here costs nothing
                        // extra and gives the streak tile some context beyond the raw number.
                        caption = if (longestStreak > currentStreak) {
                                stringResource(R.string.dashboard_stat_best_streak_format, numberFormat.format(longestStreak))
                        } else {
                                null
                        },
                        onClick = onStreakClick
                )
        }
}

@Composable
private fun DashboardStatTile(
        modifier: Modifier = Modifier,
        value: String,
        label: String,
        caption: String? = null,
        onClick: () -> Unit
) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
                onClick = onClick,
                interactionSource = interactionSource,
                modifier = modifier
                        .fillMaxHeight()
                        .expressivePressMotion(interactionSource, pressedScale = 0.96f),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
                Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                ) {
                        Text(
                                text = value,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.5.sp, letterSpacing = (-0.37).sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                // Matches the label and caption below: a large count at a big font
                                // scale would otherwise wrap and leave the three tiles uneven.
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = label.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 1.14.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                        if (caption != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                        text = caption,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                )
                        }
                }
        }
}

/** One card for every past year's entry on this date; swipe moves between years. */
@Composable
private fun DashboardOnThisDayCard(
        today: LocalDate,
        dates: List<LocalDate>,
        previews: Map<LocalDate, String?>,
        onOpenDate: (LocalDate) -> Unit
) {
        val pagerState = rememberPagerState(pageCount = { dates.size })
        Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        HorizontalPager(state = pagerState, key = { dates[it].toEpochDay() }) { page ->
                                val date = dates[page]
                                DashboardOnThisDayPage(
                                        yearsAgo = today.year - date.year,
                                        preview = previews[date],
                                        // Same height for every year, so swiping never moves the
                                        // rest of the screen.
                                        reserveLines = dates.size > 1,
                                        onClick = { onOpenDate(date) }
                                )
                        }
                        if (dates.size > 1) {
                                Row(
                                        modifier = Modifier.padding(bottom = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                        repeat(dates.size) { index ->
                                                val selected = index == pagerState.currentPage
                                                Box(
                                                        modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                        if (selected) MaterialTheme.colorScheme.primary
                                                                        else MaterialTheme.colorScheme.outlineVariant
                                                                )
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun DashboardOnThisDayPage(
        yearsAgo: Int,
        preview: String?,
        reserveLines: Boolean,
        onClick: () -> Unit
) {
        Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
                Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                        Text(
                                text = pluralStringResource(R.plurals.dashboard_on_this_day, yearsAgo, yearsAgo),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                        )
                        if (reserveLines || !preview.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                DataFontScaleWrapper {
                                        Text(
                                                text = preview.orEmpty(),
                                                style = MaterialTheme.typography.contentTextStyle(),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                minLines = if (reserveLines) 2 else 1,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                        )
                                }
                        }
                }
                Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                )
        }
}

@Composable
private fun DashboardRecentSection(
        dates: List<LocalDate>,
        details: Map<LocalDate, DashboardRecentDetail>,
        todoCounts: Map<LocalDate, Int>,
        onAllEntries: () -> Unit,
        onOpenDate: (LocalDate) -> Unit
) {
        // Emits several siblings, and every caller places sections inside AppStaggeredEntrance,
        // which hosts its content in a Box -- unwrapped, the header drew on top of the row below it.
        Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        Text(
                                text = stringResource(R.string.dashboard_recent_entries_title),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.7.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val allEntriesInteraction = remember { MutableInteractionSource() }
                        Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                        .expressivePressMotion(allEntriesInteraction, pressedScale = 0.94f)
                                        .clickable(
                                                interactionSource = allEntriesInteraction,
                                                indication = LocalIndication.current,
                                                onClick = onAllEntries
                                        )
                                        .heightIn(min = 48.dp)
                        ) {
                                Text(
                                        text = stringResource(R.string.dashboard_all_entries),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                )
                        }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                        dates.forEachIndexed { index, date ->
                                val detail = details[date]
                                DashboardRecentRow(
                                        date = date,
                                        detail = detail,
                                        todoCount = todoCounts[date] ?: 0,
                                        onClick = { onOpenDate(date) }
                                )
                                if (index != dates.lastIndex) {
                                        androidx.compose.material3.HorizontalDivider(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun DashboardRecentRow(
        date: LocalDate,
        detail: DashboardRecentDetail?,
        todoCount: Int,
        onClick: () -> Unit
) {
        val weekdayFormatter = remember { DateTimeFormatter.ofPattern("EEE", Locale.getDefault()) }
        val interactionSource = remember { MutableInteractionSource() }
        Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .expressivePressMotion(interactionSource, pressedScale = 0.98f)
                        .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                onClick = onClick
                        )
                        .padding(horizontal = 4.dp, vertical = 13.dp)
                        // Announce the row as one item; unmerged, TalkBack reads the weekday,
                        // the bare day number, the preview and the word count as four stops.
                        .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically
        ) {
                Column(
                        // A hard width() clipped two-digit dates once the font slider and the
                        // system font scale multiplied out; the column may now grow past 30dp.
                        modifier = Modifier.widthIn(min = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        Text(
                                text = date.format(weekdayFormatter).uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.95.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 21.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                        )
                }
                Spacer(modifier = Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                        DataFontScaleWrapper {
                                Text(
                                        text = detail?.preview.orEmpty(),
                                        style = MaterialTheme.typography.contentTextStyle(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                        text = stringResource(
                                                R.string.dashboard_words_count_format,
                                                detail?.wordCount ?: 0
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (todoCount > 0) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Icon(
                                                imageVector = Icons.Rounded.Checklist,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                                text = todoCount.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                }
                        }
                }
        }
}
