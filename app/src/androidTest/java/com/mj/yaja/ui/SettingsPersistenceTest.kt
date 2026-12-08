package com.mj.yaja.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import com.mj.yaja.data.*
import java.time.DayOfWeek
import java.util.UUID
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

/** Repository round trips use a separate preferences namespace; journal_settings is untouched. */
class SettingsPersistenceTest {
    private val target = InstrumentationRegistry.getInstrumentation().targetContext
    private val namespace = "settings_audit_" + UUID.randomUUID().toString()
    private val isolated = object : ContextWrapper(target) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
            target.getSharedPreferences(namespace + "_" + name, mode)
    }
    private fun repository() = SettingsRepository(isolated)
    @After fun cleanup() { target.deleteSharedPreferences(namespace + "_journal_settings") }

    @Test fun journalAndRegionalSettingsRoundTrip() {
        repository().apply {
            setEntryStyle(EntryStyle.FLAT); setDefaultScreenPreference(DefaultScreenPreference.HOME)
            setCalendarDensityPreference(CalendarDensityPreference.DENSE); setDayHeaderMode(DayHeaderMode.HIDDEN)
            setShowDayHeaderStats(false); setShowTimestamps(false); setAllowFutureEntries(false)
            setRenderCheckboxesAsText(true); setCarryForwardTodosEnabled(true)
            setPreviewLimitLength(150); setPreviewLimitEnabled(false)
            setFirstDayOfWeek(DayOfWeek.SUNDAY); setDateOrderPreference(DateOrderPreference.DMY)
            setCustomDateKeywords(listOf(DateKeywordEntry("fixture-day", "tomorrow")))
            setAnimationPreference(AnimationPreference.REDUCED)
        }
        repository().apply {
            assertEquals(EntryStyle.FLAT, entryStyle.value); assertEquals(DefaultScreenPreference.HOME, defaultScreenPreference.value)
            assertEquals(CalendarDensityPreference.DENSE, calendarDensityPreference.value); assertEquals(DayHeaderMode.HIDDEN, dayHeaderMode.value)
            assertFalse(showDayHeaderStats.value); assertFalse(showTimestamps.value); assertFalse(allowFutureEntries.value)
            assertTrue(renderCheckboxesAsText.value); assertTrue(carryForwardTodosEnabled.value)
            assertEquals(150, previewLimitLength.value); assertFalse(isPreviewLimitEnabled.value)
            assertEquals(DayOfWeek.SUNDAY, firstDayOfWeek.value); assertEquals(DateOrderPreference.DMY, dateOrderPreference.value)
            assertEquals("fixture-day", customDateKeywords.value.single().keyword)
            assertEquals(AnimationPreference.REDUCED, animationPreference.value)
        }
    }

    @Test fun appearanceAndHiddenFontValuesRoundTrip() {
        repository().apply {
            setThemePreference(ThemePreference.DARK); setColorSource(ColorSource.CUSTOM)
            setCustomPalette(CustomPalette.PERSONAL); setThemeColorIntensity(ThemeColorIntensity.VIVID)
            setBackgroundTintLevel(BackgroundTintLevel.DEEP); setActivePersonalThemeSlotId(2)
            renamePersonalThemeSlot(2, "Fixture theme"); setPersonalThemeHue(2, 125f)
            setPersonalThemeSaturation(2, 0.4f); setPersonalThemeBrightness(2, 0.7f)
            setPersonalThemeAccentStyle(2, PersonalAccentStyle.SOFT)
            setAppFontFamily(AppFontFamily.MONO); setMonoFontWeight(600)
            setUiScalePreference(UiScalePreference.SMALL); setFontScalePreference(FontScalePreference.LARGE)
            setDataFontScalePreference(FontScalePreference.LARGER); setFollowUiFontScale(true)
            setSmallDisplay(true); setFabPlacement(FabPlacement.LEFT)
        }
        repository().apply {
            assertEquals(ThemePreference.DARK, themePreference.value); assertEquals(ColorSource.CUSTOM, colorSource.value)
            assertEquals(CustomPalette.PERSONAL, customPalette.value); assertEquals(ThemeColorIntensity.VIVID, themeColorIntensity.value)
            assertEquals(BackgroundTintLevel.DEEP, backgroundTintLevel.value); assertEquals(2, activePersonalThemeSlotId.value)
            val slot = personalThemeSlots.value.single { it.slotId == 2 }
            assertEquals("Fixture theme", slot.name); assertEquals(125f, slot.hue)
            assertEquals(0.4f, slot.saturation); assertEquals(0.7f, slot.brightness); assertEquals(PersonalAccentStyle.SOFT, slot.accentStyle)
            assertEquals(AppFontFamily.MONO, appFontFamily.value); assertEquals(600, monoFontWeight.value)
            assertEquals(UiScalePreference.SMALL, uiScalePreference.value); assertEquals(FontScalePreference.LARGE, fontScalePreference.value)
            assertEquals(FontScalePreference.LARGER, dataFontScalePreference.value); assertTrue(followUiFontScale.value)
            assertTrue(smallDisplay.value); assertEquals(FabPlacement.LEFT, fabPlacement.value)
        }
    }

    @Test fun navigationLimitsAndGesturesRoundTrip() {
        repository().apply {
            setNavigationChromeMode(NavigationChromeMode.EXPRESSIVE_PANEL)
            setShowLookbackInNavBar(true); setShowKeywordsInNavBar(true); setShowTodosInNavBar(true); setShowStatisticsInNavBar(true)
            setNavigationChromeMode(NavigationChromeMode.FLOATING_BAR)
            setAdaptiveBottomNav(false); setShowBottomPanelLabels(false)
            setSwipeToNavigateDatesEnabled(false); setEnableDragAndDrop(true); setEntryDeleteSelectionEnabled(true)
        }
        repository().apply {
            assertEquals(NavigationChromeMode.FLOATING_BAR, navigationChromeMode.value)
            assertTrue(listOf(showLookbackInNavBar.value, showKeywordsInNavBar.value, showTodosInNavBar.value,
                showStatistics.value && showStatisticsInNavBar.value).count { it } <= 2)
            assertFalse(adaptiveBottomNav.value); assertFalse(showBottomPanelLabels.value)
            assertFalse(swipeToNavigateDatesEnabled.value); assertTrue(enableDragAndDrop.value); assertTrue(entryDeleteSelectionEnabled.value)
        }
    }

    @Test fun securityDataAndIntegrationSettingsRoundTrip() {
        repository().apply {
            setPin("123456"); assertTrue(checkPin("123456")); assertFalse(checkPin("654321"))
            setAutoLockTimeout(12); setHideTextModeEnabled(true)
            setBackupReminderDays(90); setVersionHistoryMaxVersions(50); setVersionHistoryRetentionDays(1)
            setVersionHistoryEnabled(false); setAllowTaskerAccess(true); setAllowTaskerEvents(false)
            setIncludeEntryTextInTaskerEvents(true); setLargeJournalSafeMode(true)
            setSwipeToSyncEnabled(true); setShowOnboardingNextLaunch(true)
            setEntryReviewEnabled(false); setKeywordHighlightingEnabled(false)
            setCustomShortcodes(mapOf("@fixture" to "Saved expansion"))
        }
        repository().apply {
            assertTrue(checkPin("123456")); assertEquals(12, autoLockTimeoutMinutes.value); assertTrue(hideTextModeEnabled.value)
            assertEquals(60, backupReminderDays.value); assertEquals(10, versionHistoryMaxVersions.value)
            assertEquals(2, versionHistoryRetentionDays.value); assertFalse(versionHistoryEnabled.value)
            assertTrue(allowTaskerAccess.value); assertFalse(allowTaskerEvents.value); assertTrue(includeEntryTextInTaskerEvents.value)
            assertTrue(largeJournalSafeMode.value); assertTrue(swipeToSyncEnabled.value); assertTrue(showOnboardingNextLaunch.value)
            assertFalse(entryReviewEnabled.value); assertFalse(keywordHighlightingEnabled.value)
            assertEquals("Saved expansion", customShortcodes.value["@fixture"])
            clearPin(); assertFalse(isPinEnabled.value)
        }
    }
}
