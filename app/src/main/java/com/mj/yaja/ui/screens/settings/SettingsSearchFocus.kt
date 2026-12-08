package com.mj.yaja.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

internal val LocalSettingsSearchTitle = compositionLocalOf<String?> { null }

@Composable
internal fun SettingsSearchFocus(targetId: String?, content: @Composable () -> Unit) {
    val target = SettingsSearchRegistry.entries.firstOrNull { it.id.name == targetId }
    val title = target?.let {
        val resource = when (it.id) {
            SettingsSearchEntryId.PERSONAL_THEMES -> com.mj.yaja.R.string.settings_colors_label
            SettingsSearchEntryId.FONT_SIZE -> com.mj.yaja.R.string.settings_ui_font_size_label
            SettingsSearchEntryId.RESTORE_BACKUP -> com.mj.yaja.R.string.settings_backup
            SettingsSearchEntryId.REBUILD_CACHE -> com.mj.yaja.R.string.settings_db_index_management_label
            SettingsSearchEntryId.VERSION_HISTORY -> com.mj.yaja.R.string.settings_data_recovery_title
            else -> it.titleRes
        }
        stringResource(resource)
    }
    CompositionLocalProvider(LocalSettingsSearchTitle provides title, content = content)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.settingsSearchAnchor(title: String): Modifier {
    val requester = remember { BringIntoViewRequester() }
    val target = LocalSettingsSearchTitle.current
    LaunchedEffect(target, title) {
        if (target == title) {
            kotlinx.coroutines.delay(350)
            requester.bringIntoView()
        }
    }
    return bringIntoViewRequester(requester)
}
