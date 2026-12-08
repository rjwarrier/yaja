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
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.mj.yaja.R
import com.mj.yaja.ui.screens.*
import com.mj.yaja.ui.theme.JournalTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Synthetic settings only: does not open or mutate the user's journal. */
class SettingsRedesignUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun choicesSaveOnlyAfterConfirmation() {
        var saved = 0
        var writes = 0
        compose.setContent {
            var selection by remember { mutableIntStateOf(0) }
            JournalTheme(darkTheme = true) {
                Surface { SettingsConnectedGroup {
                    PreferenceChoiceRow(title = R.string.settings_theme, subtitle = R.string.settings_theme,
                        options = listOf(R.string.settings_theme_system to 0, R.string.settings_theme_dark to 1),
                        selected = selection, onSelected = { selection = it; saved = it; writes++ })
                } }
            }
        }
        compose.onNodeWithText(context.getString(R.string.settings_theme)).performClick()
        compose.onNodeWithText(context.getString(R.string.settings_theme_dark)).performClick()
        compose.onNodeWithText(context.getString(R.string.action_cancel)).performClick()
        compose.runOnIdle { assertEquals(0, saved) }
        compose.onNodeWithText(context.getString(R.string.settings_theme_system)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.settings_theme)).performClick()
        compose.onNodeWithText(context.getString(R.string.settings_theme_dark)).performClick()
        compose.onNodeWithText(context.getString(R.string.action_save)).performClick()
        compose.runOnIdle { assertEquals(1, saved) }
        compose.onNodeWithText(context.getString(R.string.settings_theme_dark)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.settings_theme)).performClick()
        compose.onNodeWithText(context.getString(R.string.action_save)).performClick()
        compose.runOnIdle { assertEquals(1, writes) }
    }

    @Test fun switchCanBeToggledFromItsLabel() {
        var saved = false
        compose.setContent {
            var checked by remember { mutableStateOf(false) }
            JournalTheme(darkTheme = true) { Surface { SettingsConnectedGroup {
                PreferencesSwitchRow("Timestamps", "Show entry times", checked,
                    onCheckedChange = { checked = it; saved = it })
            } } }
        }
        compose.onNodeWithText("Timestamps").performClick()
        compose.runOnIdle { assertTrue(saved) }
        compose.onNode(isToggleable()).assertIsOn()
    }

    @Test fun settingsHomePreview() {
        compose.setContent {
            JournalTheme(darkTheme = true) {
                com.mj.yaja.ui.design.ProvideAnimationPreference(com.mj.yaja.data.AnimationPreference.OFF) {
                    SettingsScreen(
                        onOpenDrawer = {}, onNavigateBack = {}, onNavigateToPinDisable = {},
                        onNavigateToTaskerIntegration = {}, onNavigateToRebuildCache = {},
                        onNavigateToVersionHistory = {}, onNavigateToAppearance = {},
                        onNavigateToJournalExperience = {}, onNavigateToNavigationGestures = {},
                        onNavigateToPrivacySecurity = {}, onNavigateToDataRecovery = {},
                        onNavigateToLanguage = {}, onNavigateToReviewInsights = {},
                        onNavigateToAdvancedIntegrations = {}, onNavigateToHelpAbout = {},
                        onNavigateToHelp = {}, onNavigateToAppLog = {}, onNavigateToShortcodes = {},
                        onNavigateToPrivacyDashboard = {}, onNavigateToJournal = {},
                        onNavigateToCalendar = {}, onNavigateToLookback = {}
                    )
                }
            }
        }
        compose.onNodeWithText(context.getString(R.string.settings_purpose_journaling)).assertIsDisplayed()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(context.getExternalFilesDir(null), "settings-redesign-home.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        compose.onNodeWithText(context.getString(R.string.settings_language_region)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.settings_help_about)).performScrollTo().assertIsDisplayed()
    }
}
