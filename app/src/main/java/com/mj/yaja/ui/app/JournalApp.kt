package com.mj.yaja.ui.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mj.yaja.data.ThemePreference
import com.mj.yaja.data.DefaultScreenPreference
import com.mj.yaja.data.NavigationChromeMode
import com.mj.yaja.ui.navigation.Route
import com.mj.yaja.ui.design.ProvideAnimationPreference
import com.mj.yaja.ui.theme.JournalTheme
import com.mj.yaja.ui.screens.CalendarEventPickerDialog
import com.mj.yaja.ui.screens.DiscardChangesDialog
import com.mj.yaja.ui.viewmodel.ExternalOpenRequest
import com.mj.yaja.ui.viewmodel.JournalViewModel
import com.mj.yaja.ui.widget.WidgetLink
import com.mj.yaja.ui.widget.open
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun JournalApp(
    viewModel: JournalViewModel,
    initialCrashLog: String? = null
) {
    var showCrashDialog by remember { mutableStateOf(initialCrashLog != null) }

    if (showCrashDialog && initialCrashLog != null) {
        CrashLogDialog(
            crashLog = initialCrashLog,
            onDismiss = { showCrashDialog = false },
            onClear = { viewModel.clearCrashLog() }
        )
    }

    val navController = rememberNavController()

    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()
    val colorSource by viewModel.colorSource.collectAsStateWithLifecycle()
    val customPalette by viewModel.customPalette.collectAsStateWithLifecycle()
    val themeColorIntensity by viewModel.themeColorIntensity.collectAsStateWithLifecycle()
    val backgroundTintLevel by viewModel.backgroundTintLevel.collectAsStateWithLifecycle()
    val personalThemeSlots by viewModel.personalThemeSlots.collectAsStateWithLifecycle()
    val activePersonalThemeSlotId by viewModel.activePersonalThemeSlotId.collectAsStateWithLifecycle()
    val appFontFamily by viewModel.appFontFamily.collectAsStateWithLifecycle()
    val monoFontWeight by viewModel.monoFontWeight.collectAsStateWithLifecycle()
    val customFontPath by viewModel.customFontPath.collectAsStateWithLifecycle()
    val smallDisplay by viewModel.smallDisplay.collectAsStateWithLifecycle()
    val uiScalePreference by viewModel.uiScalePreference.collectAsStateWithLifecycle()
    val fontScalePreference by viewModel.fontScalePreference.collectAsStateWithLifecycle()
    val dataFontScalePreference by viewModel.dataFontScalePreference.collectAsStateWithLifecycle()
    val followUiFontScale by viewModel.followUiFontScale.collectAsStateWithLifecycle()
    val animationPreference by viewModel.animationPreference.collectAsStateWithLifecycle()
    val isSystemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.AMOLED -> true
    }
    val useAmoledTheme = themePreference == ThemePreference.AMOLED

    JournalTheme(
        darkTheme = useDarkTheme,
        amoledTheme = useAmoledTheme,
        fontScale = fontScalePreference.scale,
        dataFontScale = if (followUiFontScale) fontScalePreference.scale else dataFontScalePreference.scale,
        uiScale = uiScalePreference.scale,
        smallDisplay = smallDisplay,
        appFontFamily = appFontFamily,
        monoFontWeight = monoFontWeight,
        customFontPath = customFontPath,
        colorSource = colorSource,
        customPalette = customPalette,
        colorIntensity = themeColorIntensity,
        backgroundTintLevel = backgroundTintLevel,
        personalThemeSlot =
            personalThemeSlots.firstOrNull { it.slotId == activePersonalThemeSlotId }
    ) {
        ProvideAnimationPreference(animationPreference) {
            val isPinEnabled by viewModel.isPinEnabled.collectAsStateWithLifecycle()
            val showBottomBar by viewModel.showBottomBar.collectAsStateWithLifecycle()
            val navigationChromeMode by viewModel.navigationChromeMode.collectAsStateWithLifecycle()
            val showBottomPanelLabels by viewModel.showBottomPanelLabels.collectAsStateWithLifecycle()
            val showLookbackInNavBar by viewModel.showLookbackInNavBar.collectAsStateWithLifecycle()
            val showKeywordsInNavBar by viewModel.showKeywordsInNavBar.collectAsStateWithLifecycle()
            val showTodosInNavBar by viewModel.showTodosInNavBar.collectAsStateWithLifecycle()
            val showStatisticsInNavBar by viewModel.showStatisticsInNavBar.collectAsStateWithLifecycle()
            val showStatistics by viewModel.showStatistics.collectAsStateWithLifecycle()
            val adaptiveBottomNav by viewModel.adaptiveBottomNav.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val todos by viewModel.todos.collectAsStateWithLifecycle()
            val events by viewModel.events.collectAsStateWithLifecycle()
            val keywords by viewModel.keywords.collectAsStateWithLifecycle()
            val shouldShowOnboarding by viewModel.shouldShowOnboarding.collectAsStateWithLifecycle()
            val defaultScreenPreference by
                viewModel.defaultScreenPreference.collectAsStateWithLifecycle()
            val showOnboardingNextLaunch by
                viewModel.showOnboardingNextLaunch.collectAsStateWithLifecycle()
            val shouldConsumeOnboardingLaunchRequest = remember { showOnboardingNextLaunch }
            val useExpressivePanel =
                showBottomBar && navigationChromeMode == NavigationChromeMode.EXPRESSIVE_PANEL
            val startDestination =
                when {
                    isPinEnabled -> Route.PinLock.path
                    shouldShowOnboarding -> Route.Onboarding.path
                    defaultScreenPreference == DefaultScreenPreference.HOME -> Route.Dashboard.path
                    else -> Route.Home.path
                }

            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Answered by the dialog below when a widget would replace an unsaved entry.
            var discardDraftAnswer by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
            val context = LocalContext.current
            LaunchedEffect(Unit) {
                // Widgets can ask while the PIN is up; opening now would put the journal over it.
                suspend fun awaitOpenable(): NavBackStackEntry =
                    navController.currentBackStackEntryFlow.flatMapLatest { entry ->
                        combine(
                            viewModel.shouldLock,
                            entry.savedStateHandle.getStateFlow(DRAFT_SAVING_KEY, false)
                        ) { locked, saving ->
                            entry.takeIf { canOpenExternally(locked, it.destination.route, saving) }
                        }
                    }.filterNotNull().first()

                // Latest: tapping again while the question is up replaces the request, not adds one.
                viewModel.externalOpenRequests.collectLatest { request ->
                    val current = awaitOpenable()
                    val link = (request as? ExternalOpenRequest.Link)?.link
                    // A dialog sits over an open entry without touching it.
                    if (link is WidgetLink.Dialog && link.open(context)) return@collectLatest
                    val route = current.destination.route
                    if (wouldDiscardDraft(route, current.savedStateHandle[DRAFT_UNSAVED_KEY] ?: false)) {
                        val answer = CompletableDeferred<Boolean>()
                        discardDraftAnswer = answer
                        val discard = try {
                            answer.await()
                        } finally {
                            if (discardDraftAnswer === answer) discardDraftAnswer = null
                        }
                        if (!discard) return@collectLatest
                    }
                    if (request is ExternalOpenRequest.Day && request.entryIndex != null && route == Route.AddEntry.path) {
                        // A fresh editor, or the discarded text would still be in the reused one.
                        navController.popBackStack()
                        navController.visibleEntries.first { entries ->
                            entries.none { it.destination.route == Route.AddEntry.path }
                        }
                    }
                    val destination = when (request) {
                        is ExternalOpenRequest.Day ->
                            if (viewModel.applyExternalOpen(request)) Route.AddEntry.path else Route.Home.path
                        is ExternalOpenRequest.Link -> {
                            viewModel.clearEditing()
                            (link as? WidgetLink.Screen)?.route ?: Route.Todos.path
                        }
                    }
                    awaitOpenable()
                    if (destination == Route.AddEntry.path) {
                        navController.navigate(destination) { launchSingleTop = true }
                    } else {
                        navController.navigateFromRoot(destination, viewModel.defaultScreenPreference.value)
                    }
                }
            }

            // Re-fires when Add Entry closes, so queued calendar events open one after another.
            val eventDrafts by viewModel.eventDrafts.collectAsStateWithLifecycle()
            LaunchedEffect(eventDrafts, currentRoute) {
                val route = currentRoute ?: return@LaunchedEffect
                if (
                    eventDrafts.isNotEmpty() &&
                    route != Route.PinLock.path &&
                    route != Route.Onboarding.path &&
                    route != Route.AddEntry.path
                ) {
                    // NavHost keys its animation by route, so pushing Add Entry while the previous
                    // one is still animating out leaves Home on screen. Wait for it to leave first.
                    navController.visibleEntries.first { entries ->
                        entries.none { it.destination.route == Route.AddEntry.path }
                    }
                    viewModel.prepareNextEventDraft()
                    navController.navigate(Route.AddEntry.path) { launchSingleTop = true }
                }
            }

            val eventChoices by viewModel.eventChoices.collectAsStateWithLifecycle()
            if (
                eventChoices.isNotEmpty() &&
                currentRoute != null &&
                currentRoute != Route.PinLock.path &&
                currentRoute != Route.Onboarding.path
            ) {
                CalendarEventPickerDialog(
                    events = eventChoices,
                    onConfirm = viewModel::queueEventDrafts,
                    onDismiss = viewModel::dismissEventChoices
                )
            }

            LaunchedEffect(shouldConsumeOnboardingLaunchRequest) {
                if (shouldConsumeOnboardingLaunchRequest) {
                    viewModel.consumeOnboardingLaunchRequest()
                }
            }

            val shouldLock by viewModel.shouldLock.collectAsStateWithLifecycle()
            // Hidden while locked, and back once unlocked: answering must not skip the PIN.
            discardDraftAnswer?.takeIf { !shouldLock && currentRoute == Route.AddEntry.path }?.let { answer ->
                DiscardChangesDialog(
                    onDismiss = { answer.complete(false) },
                    onConfirmDiscard = { answer.complete(true) }
                )
            }
            LaunchedEffect(shouldLock, currentRoute) {
                if (!shouldLock || currentRoute == null) return@LaunchedEffect
                // Already on the PIN screen counts as handled, or unlocking would lock again.
                if (currentRoute != Route.PinLock.path) {
                    drawerState.snapTo(DrawerValue.Closed)
                    val root = navController.journalRootRoute(defaultScreenPreference)
                    // An open editor stays on the stack, so locking mid-entry doesn't throw the
                    // draft away.
                    val keepDraft = currentRoute == Route.AddEntry.path
                    navController.navigate(Route.PinLock.path) {
                        if (root != null && !keepDraft) popUpTo(root)
                    }
                }
                viewModel.onLockHandled()
            }

            val topLevelRoutes = remember(
                useExpressivePanel,
                adaptiveBottomNav,
                showLookbackInNavBar,
                showKeywordsInNavBar,
                showTodosInNavBar,
                showStatistics,
                showStatisticsInNavBar,
                currentRoute,
                uiState.datesWithEntries.size,
                todos.size,
                events.size,
                keywords.size
            ) {
                val bottomShowLookback =
                    showLookbackInNavBar &&
                        (!adaptiveBottomNav ||
                            uiState.datesWithEntries.size > 1 ||
                            currentRoute == Route.Lookback.path)
                val bottomShowKeywords =
                    showKeywordsInNavBar &&
                        (!adaptiveBottomNav ||
                            keywords.isNotEmpty() ||
                            currentRoute == Route.Keywords.path)
                val bottomShowTodos =
                    showTodosInNavBar &&
                        (!adaptiveBottomNav ||
                            todos.isNotEmpty() ||
                            events.isNotEmpty() ||
                            currentRoute == Route.Todos.path ||
                            currentRoute == Route.RecurringTasks.path)
                val bottomShowStatistics =
                    showStatistics &&
                        showStatisticsInNavBar &&
                        (!adaptiveBottomNav ||
                            uiState.datesWithEntries.size >= 3 ||
                            currentRoute == Route.Statistics.path)
                buildSet {
                    add(Route.Home.path)
                    add(Route.Dashboard.path)
                    add(Route.Calendar.path)
                    if (bottomShowLookback) add(Route.Lookback.path)
                    if (bottomShowKeywords) add(Route.Keywords.path)
                    if (bottomShowTodos) {
                        add(Route.Todos.path)
                        add(Route.RecurringTasks.path)
                    }
                    if (bottomShowStatistics) add(Route.Statistics.path)
                }
            }
            val bottomShowLookbackInNavBar =
                showLookbackInNavBar &&
                    (!adaptiveBottomNav ||
                        uiState.datesWithEntries.size > 1 ||
                        currentRoute == Route.Lookback.path)
            val bottomShowKeywordsInNavBar =
                showKeywordsInNavBar &&
                    (!adaptiveBottomNav ||
                        keywords.isNotEmpty() ||
                        currentRoute == Route.Keywords.path)
            val bottomShowTodosInNavBar =
                showTodosInNavBar &&
                    (!adaptiveBottomNav ||
                        todos.isNotEmpty() ||
                        events.isNotEmpty() ||
                        currentRoute == Route.Todos.path ||
                        currentRoute == Route.RecurringTasks.path)
            val bottomShowStatisticsInNavBar =
                showStatistics &&
                    showStatisticsInNavBar &&
                    (!adaptiveBottomNav ||
                        uiState.datesWithEntries.size >= 3 ||
                        currentRoute == Route.Statistics.path)

            JournalScaffold(
                viewModel = viewModel,
                navController = navController,
                drawerState = drawerState,
                currentRoute = currentRoute,
                startDestination = startDestination,
                showBottomBar = showBottomBar,
                navigationChromeMode = navigationChromeMode,
                showBottomPanelLabels = showBottomPanelLabels,
                showLookbackInNavBar = showLookbackInNavBar,
                showKeywordsInNavBar = showKeywordsInNavBar,
                showTodosInNavBar = showTodosInNavBar,
                showStatisticsInNavBar = showStatistics && showStatisticsInNavBar,
                bottomShowLookbackInNavBar = bottomShowLookbackInNavBar,
                bottomShowKeywordsInNavBar = bottomShowKeywordsInNavBar,
                bottomShowTodosInNavBar = bottomShowTodosInNavBar,
                bottomShowStatisticsInNavBar = bottomShowStatisticsInNavBar,
                showStatistics = showStatistics,
                topLevelRoutes = topLevelRoutes
            )
        }
    }
}
