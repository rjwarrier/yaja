package com.mj.yaja.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

internal val LocalSettingsSearchId = compositionLocalOf<SettingsSearchEntryId?> { null }

internal val LocalSettingsSearchTitle = compositionLocalOf<String?> { null }

@Composable
internal fun SettingsSearchFocus(targetId: String?, content: @Composable () -> Unit) {
    val target = SettingsSearchRegistry.entriesByName[targetId]
    val title = target?.let {
        val resource = when (it.id) {
            SettingsSearchEntryId.PERSONAL_THEMES -> com.mj.yaja.R.string.settings_colors_label
            SettingsSearchEntryId.FONT_SIZE -> com.mj.yaja.R.string.settings_ui_font_size_label
            SettingsSearchEntryId.RESTORE_BACKUP -> com.mj.yaja.R.string.settings_backup
            SettingsSearchEntryId.REBUILD_CACHE -> com.mj.yaja.R.string.rebuild_tools_title
            SettingsSearchEntryId.MONO_WEIGHT, SettingsSearchEntryId.CUSTOM_FONT -> com.mj.yaja.R.string.settings_font
            SettingsSearchEntryId.DATA_FONT_SIZE -> com.mj.yaja.R.string.settings_follow_ui_font_scale_label
            SettingsSearchEntryId.HEADER_STATS -> com.mj.yaja.R.string.settings_day_header_mode
            SettingsSearchEntryId.PREVIEW_LENGTH -> com.mj.yaja.R.string.settings_journal_truncate_title
            SettingsSearchEntryId.MATCH_SENSITIVITY -> com.mj.yaja.R.string.settings_review_highlighting_title
            SettingsSearchEntryId.PANEL_LABELS -> com.mj.yaja.R.string.settings_navigation_mode_title
            SettingsSearchEntryId.COLOR_INTENSITY, SettingsSearchEntryId.BACKGROUND_TINT -> com.mj.yaja.R.string.settings_colors_label
            SettingsSearchEntryId.TASKER_TEXT -> com.mj.yaja.R.string.tasker_screen_allow_events_title
            else -> it.titleRes
        }
        stringResource(resource)
    }
    CompositionLocalProvider(LocalSettingsSearchTitle provides title, LocalSettingsSearchId provides target?.id, content = content)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.settingsSearchAnchor(title: String): Modifier {
    // Ordinary navigation needs neither a requester nor a coroutine for each row.
    if (LocalSettingsSearchTitle.current != title) return this
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(requester, title) {
        kotlinx.coroutines.delay(350)
        requester.bringIntoView()
    }
    return bringIntoViewRequester(requester)
}
