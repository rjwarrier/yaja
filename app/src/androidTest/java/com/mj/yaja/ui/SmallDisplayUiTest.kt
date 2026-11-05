package com.mj.yaja.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.mj.yaja.R
import com.mj.yaja.data.*
import com.mj.yaja.ui.design.ProvideAnimationPreference
import com.mj.yaja.ui.screens.*
import com.mj.yaja.ui.theme.JournalTheme
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Synthetic previews only: no journal repository or personal entries are loaded. */
class SmallDisplayUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before fun showSyntheticPreview() {
        compose.activity.runOnUiThread {
            // Only the synthetic test host is visible; the device and journal stay locked.
            compose.activity.setShowWhenLocked(true)
            compose.activity.setTurnScreenOn(true)
            compose.activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private var searchFocusConsumptions = 0

    private fun showJournal(
        smallDisplay: Boolean,
        widthDp: Float = 320f,
        heightDp: Float = 568f,
        pixelDensity: Float? = null
    ) {
        compose.setContent {
            val density = pixelDensity?.let { Density(it) } ?: LocalDensity.current
            val hostConfiguration = LocalConfiguration.current
            val configuration = remember(hostConfiguration, widthDp, heightDp, pixelDensity) {
                if (pixelDensity == null) hostConfiguration else android.content.res.Configuration(hostConfiguration).apply {
                    screenWidthDp = widthDp.toInt()
                    screenHeightDp = heightDp.toInt()
                    densityDpi = (pixelDensity * 160).toInt()
                    orientation = if (widthDp > heightDp) android.content.res.Configuration.ORIENTATION_LANDSCAPE
                        else android.content.res.Configuration.ORIENTATION_PORTRAIT
                }
            }
            CompositionLocalProvider(LocalDensity provides density, LocalConfiguration provides configuration) {
            JournalTheme(darkTheme = true, smallDisplay = smallDisplay) {
                ProvideAnimationPreference(AnimationPreference.OFF) {
                    var query by remember { mutableStateOf("") }
                    // Pixel profiles use representative 24 dp system bars, not the host phone's insets.
                    val previewInsets = if (pixelDensity != null) {
                        Modifier.consumeWindowInsets(WindowInsets.systemBars.union(WindowInsets.ime))
                            .padding(vertical = 24.dp)
                    } else Modifier
                    Box(Modifier.requiredSize(widthDp.dp, heightDp.dp).testTag("preview").then(previewInsets)) {
                        HomeScreenContent(
                            selectedDate = LocalDate.of(2026, 11, 3), isLoading = false,
                            entries = listOf("<!--time:09:00-->\nA quiet start to the morning.",
                                "<!--time:12:30-->\nA short walk outside.", "<!--time:18:00-->\nFinished the first draft."),
                            onDeleteEntry = {}, onOpenDrawer = {}, onNavigateToAddEntry = {},
                            onPreviousDate = {}, onNextDate = {}, onJumpToToday = {},
                            onStartEditing = { _, _ -> }, onClearEditing = {},
                            searchQuery = query, onSearchQueryChanged = { query = it },
                            onClearSearch = { query = "" }, dayLabel = "A good day",
                            onSearchFocusConsumed = { searchFocusConsumptions++ }
                        )
                    }
                }
            }
            }
        }
    }

    @Test fun lowResolution320x480() = verifyResolution(320, 480, 1f)

    @Test fun lowResolution480x800() = verifyResolution(480, 800, 1.5f)

    @Test fun lowResolution720x1280() = verifyResolution(720, 1280, 2f)

    @Test fun lowResolutionLandscape800x480() = verifyResolution(800, 480, 1.5f)

    private fun verifyResolution(widthPx: Int, heightPx: Int, density: Float) {
        showJournal(true, widthPx / density, heightPx / density, density)
        compose.onNodeWithContentDescription(context.getString(R.string.home_cd_add_entry)).assertIsDisplayed()
        compose.onNodeWithText("A good day").assertIsDisplayed()
        compose.onNodeWithText("A quiet start to the morning.").assertIsDisplayed()
        val preview = compose.onNodeWithTag("preview").captureToImage()
        org.junit.Assert.assertEquals(widthPx, preview.width)
        org.junit.Assert.assertEquals(heightPx, preview.height)
        savePreview("small-display-${widthPx}x${heightPx}.png")
        // Bottom spacing must let the final entry clear the floating Add button.
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(3)
        compose.waitForIdle()
        val lastEntry = compose.onNodeWithText("Finished the first draft.").fetchSemanticsNode().boundsInRoot
        val addButton = compose.onNode(
            hasContentDescription(context.getString(R.string.home_cd_add_entry)) and hasClickAction()
        ).fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue("Last entry must scroll above Add", lastEntry.bottom <= addButton.top + 1f)
        savePreview("small-display-${widthPx}x${heightPx}-scrolled.png")
    }

    @Test fun regularJournalRetainsSearchAndTodayButton() {
        showJournal(smallDisplay = false)
        compose.onNodeWithContentDescription(context.getString(R.string.addentry_cd_jump_to_today)).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).assertIsNotFocused()
        savePreview("regular-display-journal.png")
    }

    @Test fun compactJournalSearchAndSingleFabAt320dp() {
        showJournal(smallDisplay = true)
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        compose.onNodeWithContentDescription(context.getString(R.string.addentry_cd_jump_to_today)).assertDoesNotExist()
        compose.onNodeWithText("A good day").assertIsDisplayed()
        savePreview("small-display-journal.png")
        compose.onNodeWithContentDescription(context.getString(R.string.home_cd_search)).performClick()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(1)
        compose.onNode(hasSetTextAction()).performTextInput("walk")
        compose.onNodeWithContentDescription(context.getString(R.string.home_cd_clear_search)).performClick()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        org.junit.Assert.assertEquals(0, searchFocusConsumptions)
    }

    @Test fun journalChoicesFitNarrowScreen() {
        compose.setContent {
            JournalTheme(darkTheme = true, smallDisplay = true, fontScale = 1.3f) {
                ProvideAnimationPreference(AnimationPreference.OFF) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Column(Modifier.requiredSize(320.dp, 568.dp).testTag("preview").verticalScroll(rememberScrollState())) {
                            var headerMode by remember { mutableStateOf(DayHeaderMode.FULL) }
                            JournalExperienceSection(
                                renderCheckboxesAsText = false, onRenderCheckboxesAsTextChange = {},
                                dayHeaderMode = headerMode, onDayHeaderModeChange = { headerMode = it },
                                showDayHeaderStats = true, onShowDayHeaderStatsChange = {},
                                carryForwardTodosEnabled = false, onCarryForwardTodosEnabledChange = {},
                                entryStyle = EntryStyle.CARDS, onEntryStyleSelected = {},
                                defaultScreenPreference = DefaultScreenPreference.TODAY, onDefaultScreenPreferenceChange = {},
                                calendarDensityPreference = CalendarDensityPreference.COMPACT, onCalendarDensityPreferenceChange = {},
                                dateOrderPreference = DateOrderPreference.AUTO, onDateOrderChange = {},
                                animationPreference = AnimationPreference.OFF, onAnimationPreferenceChange = {},
                                customDateKeywords = emptyList(), onSetCustomDateKeywords = {},
                                fuzzyThreshold = 0.9f, onFuzzyThresholdChange = {},
                                showTimestamps = true, onShowTimestampsChange = {},
                                allowFutureEntries = false, onAllowFutureEntriesChange = {},
                                isPreviewLimitEnabled = true, onIsPreviewLimitEnabledChange = {},
                                previewLimitLength = 200, onPreviewLimitLengthChange = {},
                                firstDayOfWeek = DayOfWeek.MONDAY, onFirstDayOfWeekChange = {}
                            )
                        }
                    }
                }
            }
        }
        savePreview("small-display-settings-top.png")
        compose.onNodeWithTag("preview").performTouchInput { swipeUp(durationMillis = 1000) }
        compose.waitForIdle()
        savePreview("small-display-settings.png")
        compose.onNodeWithText(context.getString(R.string.day_header_hidden)).assertIsDisplayed()
        compose.onAllNodesWithText(context.getString(R.string.settings_journal_animations_full))[0].assertIsNotEnabled()
        compose.onNodeWithText(context.getString(R.string.day_header_hidden)).performClick().assertIsSelected()
    }

    private fun savePreview(name: String) {
        val bitmap = compose.onNodeWithTag("preview").captureToImage().asAndroidBitmap()
        File(context.getExternalFilesDir(null), name).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
