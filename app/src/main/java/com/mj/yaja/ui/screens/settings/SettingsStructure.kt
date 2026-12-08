package com.mj.yaja.ui.screens

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.mj.yaja.R

internal data class SettingsCategory(
    val destination: SettingsDestinationId,
    @param:StringRes val title: Int,
    @param:StringRes val summary: Int,
    val icon: ImageVector
)
internal data class SettingsPurpose(@param:StringRes val title: Int, val categories: List<SettingsCategory>)

internal object SettingsStructure {
    val purposes = listOf(
        SettingsPurpose(R.string.settings_purpose_journaling, listOf(
            SettingsCategory(SettingsDestinationId.JOURNAL_EXPERIENCE, R.string.settings_section_journal_experience, R.string.settings_journal_experience_subtitle, Icons.Rounded.EditNote),
            SettingsCategory(SettingsDestinationId.NAVIGATION_GESTURES, R.string.settings_section_navigation_gestures, R.string.settings_navigation_gestures_subtitle, Icons.Rounded.ViewAgenda),
            SettingsCategory(SettingsDestinationId.REVIEW_INSIGHTS, R.string.settings_section_review_insights, R.string.settings_review_insights_summary, Icons.Rounded.Insights)
        )),
        SettingsPurpose(R.string.settings_purpose_personalization, listOf(
            SettingsCategory(SettingsDestinationId.APPEARANCE, R.string.settings_appearance, R.string.settings_appearance_summary, Icons.Rounded.Palette),
            SettingsCategory(SettingsDestinationId.LANGUAGE, R.string.settings_language_region, R.string.settings_language_region_summary, Icons.Rounded.Language)
        )),
        SettingsPurpose(R.string.settings_purpose_data_privacy, listOf(
            SettingsCategory(SettingsDestinationId.PRIVACY_SECURITY, R.string.settings_privacy_security_title, R.string.settings_privacy_summary, Icons.Rounded.Lock),
            SettingsCategory(SettingsDestinationId.DATA_RECOVERY, R.string.settings_data_recovery_title, R.string.settings_data_summary, Icons.Rounded.Storage),
            SettingsCategory(SettingsDestinationId.ADVANCED_INTEGRATIONS, R.string.settings_advanced_integrations_title, R.string.settings_tasker_integration_subtitle, Icons.Rounded.Settings)
        )),
        SettingsPurpose(R.string.settings_purpose_help, listOf(
            SettingsCategory(SettingsDestinationId.HELP_ABOUT, R.string.settings_help_about, R.string.settings_help_subtitle, Icons.AutoMirrored.Rounded.HelpOutline)
        ))
    )
}
