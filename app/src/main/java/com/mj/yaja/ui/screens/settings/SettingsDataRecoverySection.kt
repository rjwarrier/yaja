package com.mj.yaja.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mj.yaja.R
import com.mj.yaja.ui.viewmodel.JournalViewModel
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.enterOrNone
import com.mj.yaja.ui.design.exitOrNone
import com.mj.yaja.ui.design.floatTween
import com.mj.yaja.ui.design.tweenSpec
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

@Composable
fun DataAndStorageSection(
    storageLocationText: String,
    hasCustomStorage: Boolean,
    storageMigrationInProgress: Boolean,
    onResetStorage: () -> Unit,
    onChooseFolder: () -> Unit,
    formattedBackupDate: String,
    backupReminderDays: Int,
    onBackupNow: () -> Unit,
    onBackupReminderDaysChange: (Int) -> Unit,
    onRestoreBackup: () -> Unit,
    onExportObsidianVault: () -> Unit,
    onRefreshCache: () -> Unit,
    swipeToSyncEnabled: Boolean,
    onSwipeToSyncEnabledChange: (Boolean) -> Unit,
    largeJournalSafeMode: Boolean,
    onLargeJournalSafeModeChange: (Boolean) -> Unit,
    showOnboardingNextLaunch: Boolean,
    onShowOnboardingNextLaunchChange: (Boolean) -> Unit,
    onNavigateToVersionHistory: () -> Unit,
    importState: JournalViewModel.ImportState,
    onLaunchDayOneImport: () -> Unit,
    onLaunchJournalisticImport: () -> Unit,
    onLaunchMarkdownFolderImport: () -> Unit,
    onCancelImport: () -> Unit,
    onResetImportState: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val storageBusy = storageMigrationInProgress || importState is JournalViewModel.ImportState.Running
    SettingsGroupHeading(stringResource(R.string.settings_storage_location_label))
    SettingsConnectedGroup {
        SettingsActionRow(
            title = stringResource(R.string.settings_choose_folder), summary = storageLocationText,
            onClick = onChooseFolder, enabled = !storageBusy
        )
        if (hasCustomStorage) SettingsActionRow(
            title = stringResource(R.string.settings_reset_to_default), onClick = onResetStorage,
            enabled = !storageBusy
        )
    }
    SettingsGroupHeading(stringResource(R.string.settings_backup))
    SettingsConnectedGroup {
        SettingsActionRow(
            title = stringResource(R.string.settings_backup_now_button),
            summary = stringResource(R.string.settings_last_backup, formattedBackupDate),
            onClick = onBackupNow, enabled = !storageBusy
        )
        SettingsSliderRow(
            title = stringResource(R.string.settings_backup_reminder_age_label),
            summary = stringResource(R.string.settings_backup_description),
            value = backupReminderDays.toFloat(), range = 0f..60f, steps = 59,
            onSave = { onBackupReminderDaysChange(it.toInt()) },
            format = { if (it.toInt() == 0) context.getString(R.string.settings_backup_reminder_days_disabled)
                else context.getString(R.string.settings_backup_reminder_days, it.toInt()) }
        )
        SettingsActionRow(title = stringResource(R.string.settings_restore_button),
            onClick = onRestoreBackup, enabled = !storageBusy)
    }
    SettingsGroupHeading(stringResource(R.string.settings_obsidian_export_title))
    SettingsConnectedGroup {
        SettingsActionRow(title = stringResource(R.string.settings_obsidian_export_button),
            summary = stringResource(R.string.settings_obsidian_export_description),
            onClick = onExportObsidianVault, enabled = !storageBusy)
    }
    var showImportInfo by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.settingsSearchAnchor(stringResource(R.string.settings_import_label)).padding(start = 6.dp, top = 24.dp, bottom = 10.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_import_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(
            onClick = { showImportInfo = true },
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = stringResource(R.string.settings_import_info_cd),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showImportInfo) {
        AlertDialog(
            onDismissRequest = { showImportInfo = false },
            title = { Text(stringResource(R.string.settings_import_info_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.settings_import_day_one_title), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.settings_import_day_one_bullet1), style = MaterialTheme.typography.bodySmall)
                        Text(stringResource(R.string.settings_import_day_one_bullet2), style = MaterialTheme.typography.bodySmall)
                        Text(stringResource(R.string.settings_import_day_one_bullet3), style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.settings_import_perf_warning_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        stringResource(R.string.settings_import_perf_warning_desc),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showImportInfo = false }) { Text(stringResource(R.string.settings_got_it)) }
            }
        )
    }

    Spacer(modifier = Modifier.height(6.dp))

    SettingsConnectedGroup {
            val preference = LocalAnimationPreference.current
            androidx.compose.animation.AnimatedVisibility(
                visible = importState !is JournalViewModel.ImportState.Idle,
                enter = preference.enterOrNone(
                    fadeIn(preference.floatTween(150)) + expandVertically(preference.tweenSpec(200))
                ),
                exit = preference.exitOrNone(
                    fadeOut(preference.floatTween(100)) + shrinkVertically(preference.tweenSpec(180))
                )
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (val s = importState) {
                            is JournalViewModel.ImportState.Running -> {
                                Column(Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 1.5.dp
                                        )
                                        Text(
                                            stringResource(
                                                R.string.settings_import_progress_count_format,
                                                s.current,
                                                s.total
                                            ),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    LinearProgressIndicator(
                                        progress = { s.progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp),
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                                TextButton(
                                    onClick = onCancelImport,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) { Text(stringResource(R.string.action_cancel), style = MaterialTheme.typography.labelSmall) }
                            }
                            is JournalViewModel.ImportState.Success -> {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    stringResource(R.string.settings_import_success, s.newDays, s.mergedDays, s.skippedEntries),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onResetImportState,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) { Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelSmall) }
                            }
                            is JournalViewModel.ImportState.Error -> {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    s.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onResetImportState,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) { Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelSmall) }
                            }
                            else -> Unit
                        }
                    }

                }
            }

            ImportSourceRow(
                title = stringResource(R.string.settings_import_source_day_one),
                subtitle = stringResource(R.string.settings_import_source_day_one_subtitle),
                enabled = !storageBusy,
                onClick = onLaunchDayOneImport
            )

            ImportSourceRow(
                title = stringResource(R.string.settings_import_source_journalistic),
                subtitle = stringResource(R.string.settings_import_source_journalistic_subtitle),
                enabled = !storageBusy,
                onClick = onLaunchJournalisticImport
            )

            ImportSourceRow(
                title = stringResource(R.string.settings_import_source_markdown_folder),
                subtitle = stringResource(R.string.settings_import_source_markdown_folder_subtitle),
                enabled = !storageBusy,
                onClick = onLaunchMarkdownFolderImport
            )
    }

    SettingsGroupHeading(stringResource(R.string.settings_group_maintenance))
    SettingsConnectedGroup {
        SettingsActionRow(title = stringResource(R.string.settings_version_history_title),
            summary = stringResource(R.string.settings_version_history_subtitle), onClick = onNavigateToVersionHistory)
        SettingsActionRow(title = stringResource(R.string.settings_rebuild_tools_button),
            summary = stringResource(R.string.settings_db_index_management_desc),
            onClick = onRefreshCache, enabled = !storageBusy)
        PreferencesSwitchRow(title = stringResource(R.string.settings_swipe_rebuild_index),
            subtitle = stringResource(R.string.settings_swipe_rebuild_index), checked = swipeToSyncEnabled,
            onCheckedChange = onSwipeToSyncEnabledChange)
        PreferencesSwitchRow(title = stringResource(R.string.settings_large_journal_safe_mode_title),
            subtitle = stringResource(R.string.settings_large_journal_safe_mode_subtitle), checked = largeJournalSafeMode,
            onCheckedChange = onLargeJournalSafeModeChange)
        PreferencesSwitchRow(title = stringResource(R.string.settings_onboarding_next_launch_title),
            subtitle = stringResource(R.string.settings_onboarding_next_launch_subtitle), checked = showOnboardingNextLaunch,
            onCheckedChange = onShowOnboardingNextLaunchChange)
    }
    Spacer(Modifier.height(32.dp))
}

@Composable
fun DataRecoveryEntrySection(onNavigateToDataRecovery: () -> Unit) {
    SettingsDestinationEntry(
        icon = Icons.Rounded.Storage,
        title = stringResource(R.string.settings_data_recovery_title),
        subtitle = stringResource(R.string.settings_data_recovery_subtitle),
        onClick = onNavigateToDataRecovery
    )
}

@Composable
private fun ImportSourceRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Rounded.FileOpen,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
