package com.mj.yaja.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.platform.app.InstrumentationRegistry
import com.mj.yaja.R
import com.mj.yaja.data.*
import com.mj.yaja.ui.design.ProvideAnimationPreference
import com.mj.yaja.ui.screens.*
import com.mj.yaja.ui.theme.AppIcon
import com.mj.yaja.ui.theme.JournalTheme
import com.mj.yaja.ui.viewmodel.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.DayOfWeek

/** Exercises settings without constructing the real journal ViewModel or accessing entries. */
class SettingsAuditUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val events = mutableListOf<String>()
    private var journal by mutableStateOf(JournalExperienceSettingsUiState())
    private var appearance by mutableStateOf(AppearanceSettingsUiState(personalThemeSlots = (1..3).map {
        PersonalThemeSlot(it, "Theme $it", 200f, 0.5f, 0.8f, PersonalAccentStyle.COMPLEMENTARY)
    }, activePersonalThemeSlotId = 1))
    private var navigation by mutableStateOf(NavigationGesturesSettingsUiState(
        showTodosInNavBar = false, showStatisticsInNavBar = false))
    private var privacy by mutableStateOf(PrivacySecuritySettingsUiState())
    private var data by mutableStateOf(DataRecoverySettingsUiState())
    private var selectedIcon by mutableStateOf(AppIcon.CLASSIC)

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { Page(content) }
    }
    @Composable private fun Page(content: @Composable () -> Unit) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val width = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
        CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
            androidx.compose.ui.unit.Density(density.density * width / 320f, density.fontScale)) {
        JournalTheme(darkTheme = true, fontScale = 1.3f, appFontFamily = AppFontFamily.SANS_SERIF) {
            ProvideAnimationPreference(AnimationPreference.OFF) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.requiredSize(320.dp, 640.dp).testTag("audit").verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                        content()
                    }
                }
            }
        }
        }
    }
    private fun tap(res: Int) = compose.onNodeWithText(context.getString(res)).performScrollTo().performClick()
    private fun chooseInline(title: Int, option: Int) {
        compose.onNodeWithTag("settings-segment-row-$title").performScrollTo()
        tap(option)
        compose.onNodeWithText(context.getString(option)).assertIsSelected()
    }
    private fun save() = compose.onNodeWithText(context.getString(R.string.action_save)).performClick()
    private fun setSlider(value: Float) = compose.onNode(SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo)).performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
    private fun screenshot(name: String) {
        val bitmap = compose.onNodeWithTag("audit").captureToImage().asAndroidBitmap()
        File(context.getExternalFilesDir(null), "settings-audit-$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun journalDependenciesAndChoiceSaving() {
        show { JournalContent() }
        chooseInline(R.string.settings_journal_entry_style_title, R.string.settings_journal_entry_style_flat)
        compose.runOnIdle { assertEquals(EntryStyle.FLAT, journal.entryStyle) }
        chooseInline(R.string.settings_journal_entry_style_title, R.string.settings_journal_entry_style_cards)
        chooseInline(R.string.settings_default_screen_title, R.string.settings_default_screen_home)
        compose.runOnIdle { assertEquals(DefaultScreenPreference.HOME, journal.defaultScreenPreference) }
        chooseInline(R.string.settings_default_screen_title, R.string.settings_default_screen_today)
        compose.runOnIdle {
            assertEquals(EntryStyle.CARDS, journal.entryStyle)
            assertEquals(DefaultScreenPreference.TODAY, journal.defaultScreenPreference)
        }
        chooseInline(R.string.settings_calendar_density_title, R.string.settings_calendar_density_dense)
        compose.runOnIdle { assertEquals(CalendarDensityPreference.DENSE, journal.calendarDensityPreference) }
        chooseInline(R.string.settings_day_header_mode, R.string.day_header_hidden)
        compose.onNodeWithText(context.getString(R.string.settings_journal_day_header_counts_title)).assertDoesNotExist()
        compose.runOnIdle { assertTrue(journal.showDayHeaderStats) }
        tap(R.string.settings_journal_truncate_title)
        tap(R.string.settings_journal_char_limit_title)
        setSlider(150f); save()
        compose.runOnIdle { assertEquals(150, journal.previewLimitLength) }
        tap(R.string.settings_journal_truncate_title)
        compose.onNodeWithText(context.getString(R.string.settings_journal_char_limit_title)).assertDoesNotExist()
        compose.runOnIdle { assertEquals(150, journal.previewLimitLength) }
        screenshot("journal")
    }

    @Test fun appearanceControlsAndDependentFontSettings() {
        show { AppearanceContent() }
        screenshot("appearance-top")
        chooseInline(R.string.settings_font, R.string.settings_font_mono)
        tap(R.string.settings_mono_weight_title); setSlider(600f); save()
        tap(R.string.settings_follow_ui_font_scale_label)
        compose.onAllNodesWithText(context.getString(R.string.settings_data_font_size_label)).onLast().performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.settings_size_larger)).performClick(); save()
        chooseInline(R.string.settings_layout_label, R.string.settings_fab_side_left_short)
        chooseInline(R.string.settings_journal_animations_title, R.string.settings_journal_animations_reduced)
        compose.runOnIdle {
            assertEquals(AnimationPreference.REDUCED, journal.animationPreference)
            assertEquals(AppFontFamily.MONO, appearance.appFontFamily)
            assertEquals(600, appearance.monoFontWeight)
            assertEquals(FontScalePreference.LARGER, appearance.dataFontScalePreference)
            assertEquals(FabPlacement.LEFT, appearance.fabPlacement)
        }
        screenshot("appearance")
    }

    @Test fun searchOpensAndScrollsComplexColorPanel() {
        show { SettingsSearchFocus(SettingsSearchEntryId.BACKGROUND_TINT.name) { AppearanceContent() } }
        compose.waitUntil(5000) { compose.onAllNodesWithText(context.getString(R.string.settings_background_tint_title)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(context.getString(R.string.settings_background_tint_title)).assertIsDisplayed()
        chooseInline(R.string.settings_background_tint_title, R.string.settings_background_tint_rich)
        compose.runOnIdle { assertEquals(BackgroundTintLevel.RICH, appearance.backgroundTintLevel) }
        val bitmap = compose.onAllNodes(hasScrollAction()).onLast().captureToImage().asAndroidBitmap()
        File(context.getExternalFilesDir(null), "settings-audit-color-panel.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun navigationCapsAndPanelDependency() {
        show { NavigationContent() }
        compose.onNodeWithText(context.getString(R.string.settings_nav_todos_title)).assertIsNotEnabled()
        tap(R.string.settings_review_people_places)
        tap(R.string.settings_nav_todos_title)
        chooseInline(R.string.settings_navigation_mode_title, R.string.settings_nav_mode_panel)
        compose.onNodeWithText(context.getString(R.string.settings_show_labels_bottom_panel_title)).performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertTrue(navigation.showTodosInNavBar); assertFalse(navigation.showKeywordsInNavBar) }
        chooseInline(R.string.settings_navigation_mode_title, R.string.settings_nav_mode_floating)
        compose.onNodeWithText(context.getString(R.string.settings_show_labels_bottom_panel_title)).assertDoesNotExist()
        compose.runOnIdle { assertEquals(NavigationChromeMode.FLOATING_BAR, navigation.navigationChromeMode) }
        chooseInline(R.string.settings_navigation_mode_title, R.string.settings_nav_mode_panel)
        compose.runOnIdle { assertEquals(NavigationChromeMode.EXPRESSIVE_PANEL, navigation.navigationChromeMode) }
        screenshot("navigation")
    }

    @Test fun privacyDependenciesAndTimeoutSave() {
        show { SecurityContent() }
        compose.onNodeWithText(context.getString(R.string.settings_autolock_timeout_title)).assertDoesNotExist()
        tap(R.string.settings_pin_lock_title)
        tap(R.string.settings_biometric_unlock_title)
        tap(R.string.settings_autolock_timeout_title); setSlider(12f); save()
        tap(R.string.settings_hide_text_mode_title)
        tap(R.string.settings_pin_lock_title)
        compose.onNodeWithText(context.getString(R.string.settings_biometric_unlock_title)).assertDoesNotExist()
        compose.runOnIdle { assertEquals(12, privacy.autoLockTimeoutMinutes); assertTrue(privacy.hideTextModeEnabled) }
        screenshot("privacy")
    }

    @Test fun dataActionsAndImportExclusion() {
        show { DataContent() }
        listOf(R.string.settings_choose_folder, R.string.settings_backup_now_button,
            R.string.settings_restore_button, R.string.settings_obsidian_export_button,
            R.string.settings_version_history_title, R.string.settings_rebuild_tools_button,
            R.string.settings_import_source_day_one, R.string.settings_import_source_journalistic,
            R.string.settings_import_source_markdown_folder).forEach { tap(it) }
        compose.runOnIdle {
            assertTrue(events.containsAll(listOf("onChooseFolder", "onBackupNow", "onRestoreBackup", "onExportObsidianVault",
                "onNavigateToVersionHistory", "onRefreshCache", "onLaunchDayOneImport", "onLaunchJournalisticImport", "onLaunchMarkdownFolderImport")))
            data = data.copy(importState = JournalViewModel.ImportState.Running(10, 20))
        }
        compose.onNodeWithText(context.getString(R.string.settings_import_source_day_one)).performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText(context.getString(R.string.settings_choose_folder)).performScrollTo().assertIsNotEnabled()
        tap(R.string.action_cancel)
        compose.runOnIdle { assertEquals(JournalViewModel.ImportState.Idle, data.importState) }
        compose.onNodeWithText(context.getString(R.string.settings_choose_folder)).performScrollTo().assertIsEnabled()
        screenshot("data")
    }

    @Test fun languageChoicesAndKeywordDraftSurviveRestore() {
        val restore = StateRestorationTester(compose)
        restore.setContent { Page { LanguageRegionSection(
            journal.firstDayOfWeek, { journal = journal.copy(firstDayOfWeek = it) },
            journal.dateOrderPreference, { journal = journal.copy(dateOrderPreference = it) },
            journal.customDateKeywords, { journal = journal.copy(customDateKeywords = it) }) } }
        chooseInline(R.string.settings_journal_first_day_title, R.string.settings_journal_day_sun)
        chooseInline(R.string.settings_journal_first_day_title, R.string.settings_journal_day_mon)
        chooseInline(R.string.settings_journal_first_day_title, R.string.settings_journal_day_sun)
        chooseInline(R.string.settings_journal_date_order_title, R.string.settings_journal_date_order_dmy)
        compose.runOnIdle { assertEquals(DateOrderPreference.DMY, journal.dateOrderPreference) }
        chooseInline(R.string.settings_journal_date_order_title, R.string.settings_journal_date_order_mdy)
        compose.runOnIdle { assertEquals(DateOrderPreference.MDY, journal.dateOrderPreference) }
        chooseInline(R.string.settings_journal_date_order_title, R.string.settings_journal_date_order_auto)
        tap(R.string.settings_journal_date_keywords_title)
        compose.onNode(hasSetTextAction()).performTextInput("fixture-day")
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("fixture-day").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.settings_add_button)).performClick()
        compose.runOnIdle {
            assertEquals(DayOfWeek.SUNDAY, journal.firstDayOfWeek)
            assertEquals(DateOrderPreference.AUTO, journal.dateOrderPreference)
            assertEquals("fixture-day", journal.customDateKeywords.single().keyword)
        }
        screenshot("language")
    }

    @Test fun versionHistoryAndTaskerDependenciesRetainValues() {
        var history by mutableStateOf(false)
        var keep by mutableIntStateOf(4)
        var retention by mutableIntStateOf(14)
        var taskerEvents by mutableStateOf(false)
        var shareText by mutableStateOf(true)
        show {
            VersionHistoryPreferences(history, { history = it }, keep, { keep = it }, retention, { retention = it })
            TaskerAccessPreferences(false, {}, taskerEvents, { taskerEvents = it }, shareText, { shareText = it })
        }
        compose.onNodeWithText(context.getString(R.string.version_history_retention_title)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.tasker_screen_include_text_title)).assertDoesNotExist()
        tap(R.string.version_history_keep_copies_title)
        tap(R.string.version_history_retention_title); setSlider(20f); save()
        tap(R.string.version_history_keep_copies_title)
        tap(R.string.tasker_screen_allow_events_title)
        compose.onNodeWithText(context.getString(R.string.tasker_screen_include_text_title)).performScrollTo().assertIsOn()
        compose.runOnIdle { assertEquals(20, retention); assertTrue(shareText) }
        screenshot("secondary")
    }

    @Test fun focusedSliderDraftIsRestoredWithoutSavingEarly() {
        var saved = 200f
        val restore = StateRestorationTester(compose)
        restore.setContent { Page { SettingsSliderRow("Limit", "Test limit", saved, 50f..200f, 14, { saved = it }, { it.toInt().toString() }) } }
        compose.onNodeWithText("Limit").performClick(); setSlider(120f)
        restore.emulateSavedInstanceStateRestore()
        compose.runOnIdle { assertEquals(200f, saved) }
        save(); compose.runOnIdle { assertEquals(120f, saved) }
        compose.onNodeWithText("Limit").performClick(); setSlider(80f)
        compose.onNodeWithText(context.getString(R.string.action_cancel)).performClick()
        compose.runOnIdle { assertEquals(120f, saved) }
    }

    @Test fun shortcodeDraftSurvivesRestore() {
        val restore = StateRestorationTester(compose)
        restore.setContent { JournalTheme { ShortcodeEditDialog("@test", "Original", {}, { _, _ -> }) } }
        compose.onAllNodes(hasSetTextAction()).onLast().performTextReplacement("A saved draft")
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("A saved draft").assertIsDisplayed()
    }

    @Test fun reviewHelpAndIntegrationActionsAreReachable() {
        var highlight by mutableStateOf(true)
        var threshold by mutableFloatStateOf(0.9f)
        show {
            ReviewAndInsightsSection(true, {}, highlight, { highlight = it }, threshold, { threshold = it })
            TaskerIntegrationSection({ events += "tasker" }, { events += "shortcodes" }, false)
            AboutSection({ events += "help" }, { events += "log" }, { events += "share" }, false)
        }
        tap(R.string.settings_review_highlighting_title)
        compose.onNodeWithText(context.getString(R.string.settings_review_match_sensitivity_title)).assertDoesNotExist()
        tap(R.string.settings_review_highlighting_title)
        tap(R.string.settings_review_match_sensitivity_title); setSlider(0.8f); save()
        tap(R.string.settings_tasker_integration_title); tap(R.string.nav_shortcodes)
        tap(R.string.settings_help_card_title); tap(R.string.settings_app_log_title)
        compose.runOnIdle { assertEquals(0.8f, threshold, 0.0001f); assertTrue(events.containsAll(listOf("tasker", "shortcodes", "help", "log"))) }
        screenshot("help")
    }

    @Test fun helpOpenedFromSettingsUsesBackNavigation() {
        var wentBack = false
        compose.setContent { JournalTheme { ProvideAnimationPreference(AnimationPreference.OFF) {
            HelpScreen(onOpenDrawer = {}, onNavigateBack = { wentBack = true }, showBackButton = true)
        } } }
        compose.onNodeWithContentDescription(context.getString(R.string.action_back)).performClick()
        compose.runOnIdle { assertTrue(wentBack) }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test fun shortcodeOpenedFromSettingsUsesBackNavigation() {
        var wentBack = false
        compose.setContent { JournalTheme {
            ShortcodesTopBar({}, {}, {}, {}, androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
                onNavigateBack = { wentBack = true })
        } }
        compose.onNodeWithContentDescription(context.getString(R.string.action_back)).performClick()
        compose.runOnIdle { assertTrue(wentBack) }
    }

    @Test fun unchangedNumericValuesDoNotWriteAgain() {
        var value by mutableFloatStateOf(100f)
        var writes = 0
        show { SettingsSliderRow("Limit", "Limit", value, 50f..200f, 14,
            { value = it; writes++ }, { it.toInt().toString() }) }
        compose.onNodeWithText("Limit").performClick(); save()
        compose.runOnIdle { assertEquals(0, writes) }
        compose.onNodeWithText("Limit").performClick(); setSlider(150f); save()
        compose.onNodeWithText("Limit").performClick(); save()
        compose.runOnIdle { assertEquals(1, writes); assertEquals(150f, value, 0.0001f) }
    }

    @Test fun textDraftSurvivesRestoreAndOnlySavesChanges() {
        var value by mutableStateOf("Original")
        var writes = 0
        val restore = StateRestorationTester(compose)
        restore.setContent { Page { SettingsTextRow("Name", value, { value = it; writes++ }) } }
        compose.onNodeWithText("Name").performClick()
        compose.onNode(hasSetTextAction()).performTextReplacement("A new name")
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("A new name").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, writes) }
        compose.onNodeWithText(context.getString(R.string.action_cancel)).performClick()
        compose.runOnIdle { assertEquals("Original", value) }
        compose.onNodeWithText("Name").performClick()
        compose.onNode(hasSetTextAction()).performTextReplacement("A new name"); save()
        compose.onNodeWithText("Name").performClick(); save()
        compose.runOnIdle { assertEquals(1, writes); assertEquals("A new name", value) }
    }

    @Test fun personalColorDragSavesOnceOnRelease() {
        appearance = appearance.copy(colorSource = ColorSource.CUSTOM, customPalette = CustomPalette.PERSONAL)
        show { SettingsSearchFocus(SettingsSearchEntryId.PERSONAL_THEMES.name) { AppearanceContent() } }
        val sliders = compose.onAllNodes(SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo))
        sliders.onFirst().performScrollTo().performTouchInput {
            down(center)
            moveBy(androidx.compose.ui.geometry.Offset(20f, 0f))
            moveBy(androidx.compose.ui.geometry.Offset(40f, 0f))
        }
        compose.runOnIdle { assertEquals(0, events.count { it == "onPersonalThemeHueChange" }) }
        sliders.onFirst().performTouchInput { up() }
        compose.runOnIdle { assertEquals(1, events.count { it == "onPersonalThemeHueChange" }) }
    }

    @Test fun appIconsShowPreviewsAndSaveOnlyAfterConfirmation() {
        var writes = 0
        show { AppIconSettingRow(selectedIcon) { selectedIcon = it; writes++ } }
        tap(R.string.settings_app_icon_label)
        compose.onNodeWithTag("app-icon-preview-classic", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("app-icon-preview-notebook", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("app-icon-option-notebook").performClick().assertIsSelected()
        val bitmap = compose.onNodeWithTag("app-icon-options").captureToImage().asAndroidBitmap()
        File(context.getExternalFilesDir(null), "settings-app-icon-previews.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        compose.runOnIdle { assertEquals(0, writes) }
        compose.onNodeWithText(context.getString(R.string.action_cancel)).performClick()
        compose.runOnIdle { assertEquals(AppIcon.CLASSIC, selectedIcon) }
        tap(R.string.settings_app_icon_label)
        compose.onNodeWithTag("app-icon-options").performScrollToNode(hasText(context.getString(AppIcon.WORDMARK.labelRes)))
        compose.onNodeWithTag("app-icon-preview-wordmark", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("app-icon-option-wordmark").performClick(); save()
        compose.runOnIdle { assertEquals(AppIcon.WORDMARK, selectedIcon); assertEquals(1, writes) }
        tap(R.string.settings_app_icon_label); save()
        compose.runOnIdle { assertEquals(1, writes) }
    }

    @Test fun inlineAppearanceChoicesApplyOnceAndKeepAllOptionsReachable() {
        var selected by mutableStateOf(ThemePreference.SYSTEM)
        var writes = 0
        show { SettingsSegmentedChoiceRow(R.string.settings_theme,
            listOf(R.string.settings_theme_system to ThemePreference.SYSTEM,
                R.string.settings_theme_light to ThemePreference.LIGHT,
                R.string.settings_theme_dark to ThemePreference.DARK,
                R.string.settings_theme_amoled to ThemePreference.AMOLED),
            selected, { selected = it; writes++ }) }
        tap(R.string.settings_theme_amoled)
        compose.onNodeWithText(context.getString(R.string.settings_theme_amoled)).assertIsSelected()
        tap(R.string.settings_theme_amoled)
        tap(R.string.settings_theme_light)
        compose.runOnIdle { assertEquals(2, writes); assertEquals(ThemePreference.LIGHT, selected) }
        screenshot("segmented-theme")
    }

    @Test fun largeRtlSegmentsRevealTheSelectedOptionAndBothEnds() {
        var selected by mutableStateOf(ThemePreference.AMOLED)
        show {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                SettingsSegmentedChoiceRow(R.string.settings_theme,
                    listOf(R.string.settings_theme_system to ThemePreference.SYSTEM,
                        R.string.settings_theme_light to ThemePreference.LIGHT,
                        R.string.settings_theme_dark to ThemePreference.DARK,
                        R.string.settings_theme_amoled to ThemePreference.AMOLED),
                    selected, { selected = it },
                    labelStyle = { MaterialTheme.typography.labelLarge.copy(fontSize = 24.sp) })
            }
        }
        compose.onNodeWithText(context.getString(R.string.settings_theme_amoled)).assertIsDisplayed().assertIsSelected()
        tap(R.string.settings_theme_system)
        compose.onNodeWithText(context.getString(R.string.settings_theme_system)).assertIsSelected()
        tap(R.string.settings_theme_amoled)
        compose.runOnIdle { assertEquals(ThemePreference.AMOLED, selected) }
        screenshot("segmented-rtl")
    }

    @Composable private fun JournalContent() {
        JournalExperienceSection(
            renderCheckboxesAsText = journal.renderCheckboxesAsText,
            onRenderCheckboxesAsTextChange = { journal = journal.copy(renderCheckboxesAsText = it) },
            dayHeaderMode = journal.dayHeaderMode,
            onDayHeaderModeChange = { journal = journal.copy(dayHeaderMode = it) },
            showDayHeaderStats = journal.showDayHeaderStats,
            onShowDayHeaderStatsChange = { journal = journal.copy(showDayHeaderStats = it) },
            carryForwardTodosEnabled = journal.carryForwardTodosEnabled,
            onCarryForwardTodosEnabledChange = { journal = journal.copy(carryForwardTodosEnabled = it) },
            entryStyle = journal.entryStyle,
            onEntryStyleSelected = { journal = journal.copy(entryStyle = it) },
            defaultScreenPreference = journal.defaultScreenPreference,
            onDefaultScreenPreferenceChange = { journal = journal.copy(defaultScreenPreference = it) },
            calendarDensityPreference = journal.calendarDensityPreference,
            onCalendarDensityPreferenceChange = { journal = journal.copy(calendarDensityPreference = it) },
            showTimestamps = journal.showTimestamps,
            onShowTimestampsChange = { journal = journal.copy(showTimestamps = it) },
            allowFutureEntries = journal.allowFutureEntries,
            onAllowFutureEntriesChange = { journal = journal.copy(allowFutureEntries = it) },
            isPreviewLimitEnabled = journal.isPreviewLimitEnabled,
            onIsPreviewLimitEnabledChange = { journal = journal.copy(isPreviewLimitEnabled = it) },
            previewLimitLength = journal.previewLimitLength,
            onPreviewLimitLengthChange = { journal = journal.copy(previewLimitLength = it) },
        )
    }

    @Composable private fun AppearanceContent() {
        AppearanceSection(
            animationPreference = journal.animationPreference,
            onAnimationPreferenceChange = { journal = journal.copy(animationPreference = it) },
            smallDisplay = appearance.smallDisplay,
            onSmallDisplayChange = { appearance = appearance.copy(smallDisplay = it) },
            themePreference = appearance.themePreference,
            onThemeSelected = { appearance = appearance.copy(themePreference = it) },
            colorSource = appearance.colorSource,
            onColorSourceSelected = { appearance = appearance.copy(colorSource = it) },
            customPalette = appearance.customPalette,
            onCustomPaletteSelected = { appearance = appearance.copy(customPalette = it) },
            themeColorIntensity = appearance.themeColorIntensity,
            onThemeColorIntensitySelected = { appearance = appearance.copy(themeColorIntensity = it) },
            backgroundTintLevel = appearance.backgroundTintLevel,
            onBackgroundTintLevelSelected = { appearance = appearance.copy(backgroundTintLevel = it) },
            personalThemeSlots = appearance.personalThemeSlots,
            activePersonalThemeSlotId = appearance.activePersonalThemeSlotId,
            onActivePersonalThemeSlotSelected = { appearance = appearance.copy(activePersonalThemeSlotId = it) },
            onRenamePersonalThemeSlot = { _, _ -> events += "onRenamePersonalThemeSlot" },
            onPersonalThemeHueChange = { _, _ -> events += "onPersonalThemeHueChange" },
            onPersonalThemeSaturationChange = { _, _ -> events += "onPersonalThemeSaturationChange" },
            onPersonalThemeBrightnessChange = { _, _ -> events += "onPersonalThemeBrightnessChange" },
            onPersonalThemeAccentStyleSelected = { _, _ -> events += "onPersonalThemeAccentStyleSelected" },
            appFontFamily = appearance.appFontFamily,
            onFontFamilySelected = { appearance = appearance.copy(appFontFamily = it) },
            monoFontWeight = appearance.monoFontWeight,
            onMonoFontWeightChange = { appearance = appearance.copy(monoFontWeight = it) },
            customFontPath = appearance.customFontPath,
            customFontName = appearance.customFontName,
            onPickCustomFont = { events += "onPickCustomFont" },
            onClearCustomFont = { events += "onClearCustomFont" },
            fabPlacement = appearance.fabPlacement,
            onFabPlacementSelected = { appearance = appearance.copy(fabPlacement = it) },
            uiScalePreference = appearance.uiScalePreference,
            onUiScaleSelected = { appearance = appearance.copy(uiScalePreference = it) },
            fontScalePreference = appearance.fontScalePreference,
            onFontScaleSelected = { appearance = appearance.copy(fontScalePreference = it) },
            dataFontScalePreference = appearance.dataFontScalePreference,
            onDataFontScaleSelected = { appearance = appearance.copy(dataFontScalePreference = it) },
            followUiFontScale = appearance.followUiFontScale,
            onFollowUiFontScaleChanged = { appearance = appearance.copy(followUiFontScale = it) },
            selectedAppIcon = selectedIcon,
            onAppIconSelected = { selectedIcon = it },
        )
    }

    @Composable private fun NavigationContent() {
        NavigationSection(
            navigationChromeMode = navigation.navigationChromeMode,
            onNavigationChromeModeChange = { navigation = navigation.copy(navigationChromeMode = it) },
            showBottomPanelLabels = navigation.showBottomPanelLabels,
            onShowBottomPanelLabelsChange = { navigation = navigation.copy(showBottomPanelLabels = it) },
            adaptiveBottomNav = navigation.adaptiveBottomNav,
            onAdaptiveBottomNavChange = { navigation = navigation.copy(adaptiveBottomNav = it) },
            showLookbackInNavBar = navigation.showLookbackInNavBar,
            onShowLookbackChange = { navigation = navigation.copy(showLookbackInNavBar = it) },
            showKeywordsInNavBar = navigation.showKeywordsInNavBar,
            onShowKeywordsChange = { navigation = navigation.copy(showKeywordsInNavBar = it) },
            showTodosInNavBar = navigation.showTodosInNavBar,
            onShowTodosChange = { navigation = navigation.copy(showTodosInNavBar = it) },
            showStatistics = navigation.showStatistics,
            showStatisticsInNavBar = navigation.showStatisticsInNavBar,
            onShowStatisticsInNavBarChange = { navigation = navigation.copy(showStatisticsInNavBar = it) },
        )
    }

    @Composable private fun SecurityContent() {
        SecuritySection(
            isPinEnabled = privacy.isPinEnabled,
            onEnablePin = { privacy = privacy.copy(isPinEnabled = true) },
            onDisablePin = { privacy = privacy.copy(isPinEnabled = false) },
            onChangePin = { events += "onChangePin" },
            isBiometricEnabled = privacy.isBiometricEnabled,
            onEnableBiometric = { privacy = privacy.copy(isBiometricEnabled = true) },
            onDisableBiometric = { privacy = privacy.copy(isBiometricEnabled = false) },
            autoLockTimeoutMinutes = privacy.autoLockTimeoutMinutes,
            onAutoLockTimeoutChange = { privacy = privacy.copy(autoLockTimeoutMinutes = it) },
            hideTextModeEnabled = privacy.hideTextModeEnabled,
            onHideTextModeEnabledChange = { privacy = privacy.copy(hideTextModeEnabled = it) },
            onNavigateToPrivacyDashboard = { events += "onNavigateToPrivacyDashboard" },
        )
    }

    @Composable private fun DataContent() {
        DataAndStorageSection(
            storageLocationText = "Synthetic storage",
            hasCustomStorage = true,
            storageMigrationInProgress = data.storageMigrationInProgress,
            onResetStorage = { events += "onResetStorage" },
            onChooseFolder = { events += "onChooseFolder" },
            formattedBackupDate = "Never",
            backupReminderDays = data.backupReminderDays,
            onBackupNow = { events += "onBackupNow" },
            onBackupReminderDaysChange = { data = data.copy(backupReminderDays = it) },
            onRestoreBackup = { events += "onRestoreBackup" },
            onExportObsidianVault = { events += "onExportObsidianVault" },
            onRefreshCache = { events += "onRefreshCache" },
            swipeToSyncEnabled = data.swipeToSyncEnabled,
            onSwipeToSyncEnabledChange = { data = data.copy(swipeToSyncEnabled = it) },
            largeJournalSafeMode = data.largeJournalSafeMode,
            onLargeJournalSafeModeChange = { data = data.copy(largeJournalSafeMode = it) },
            showOnboardingNextLaunch = data.showOnboardingNextLaunch,
            onShowOnboardingNextLaunchChange = { data = data.copy(showOnboardingNextLaunch = it) },
            onNavigateToVersionHistory = { events += "onNavigateToVersionHistory" },
            importState = data.importState,
            onLaunchDayOneImport = { events += "onLaunchDayOneImport" },
            onLaunchJournalisticImport = { events += "onLaunchJournalisticImport" },
            onLaunchMarkdownFolderImport = { events += "onLaunchMarkdownFolderImport" },
            onCancelImport = { data = data.copy(importState = JournalViewModel.ImportState.Idle) },
            onResetImportState = { data = data.copy(importState = JournalViewModel.ImportState.Idle) },
        )
    }
}
