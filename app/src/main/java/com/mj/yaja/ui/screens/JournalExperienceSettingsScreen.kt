package com.mj.yaja.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mj.yaja.R
import com.mj.yaja.ui.design.AppScreenReveal
import com.mj.yaja.ui.viewmodel.JournalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalExperienceSettingsScreen(
        viewModel: JournalViewModel,
        onNavigateBack: () -> Unit
) {
        val uiState by viewModel.journalExperienceSettingsUiState.collectAsStateWithLifecycle()

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                stringResource(
                                                        R.string.settings_section_journal_experience
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                        )
                                },
                                navigationIcon = {
                                        IconButton(onClick = onNavigateBack) {
                                                Icon(
                                                        imageVector =
                                                                Icons.AutoMirrored.Rounded.ArrowBack,
                                                        contentDescription =
                                                                stringResource(R.string.action_back)
                                                )
                                        }
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor =
                                                        MaterialTheme.colorScheme.background
                                        )
                        )
                },
                containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
                AppScreenReveal(visible = true, modifier = Modifier.fillMaxSize()) {
                        Column(
                                modifier =
                                        Modifier
                                                .fillMaxSize()
                                                .padding(paddingValues)
                                                .padding(horizontal = 12.dp)
                                                .verticalScroll(rememberScrollState())
                        ) {
                                JournalExperienceSection(
                                        renderCheckboxesAsText = uiState.renderCheckboxesAsText,
                                        onRenderCheckboxesAsTextChange = {
                                                viewModel.setRenderCheckboxesAsText(it)
                                        },
                                        dayHeaderMode = uiState.dayHeaderMode,
                                        onDayHeaderModeChange = viewModel::setDayHeaderMode,
                                        showDayHeaderStats = uiState.showDayHeaderStats,
                                        onShowDayHeaderStatsChange = {
                                                viewModel.setShowDayHeaderStats(it)
                                        },
                                        carryForwardTodosEnabled = uiState.carryForwardTodosEnabled,
                                        onCarryForwardTodosEnabledChange = {
                                                viewModel.setCarryForwardTodosEnabled(it)
                                        },
                                        entryStyle = uiState.entryStyle,
                                        onEntryStyleSelected = { viewModel.setEntryStyle(it) },
                                        defaultScreenPreference = uiState.defaultScreenPreference,
                                        onDefaultScreenPreferenceChange = {
                                                viewModel.setDefaultScreenPreference(it)
                                        },
                                        calendarDensityPreference = uiState.calendarDensityPreference,
                                        onCalendarDensityPreferenceChange = {
                                                viewModel.setCalendarDensityPreference(it)
                                        },
                                        showTimestamps = uiState.showTimestamps,
                                        onShowTimestampsChange = {
                                                viewModel.setShowTimestamps(it)
                                        },
                                        allowFutureEntries = uiState.allowFutureEntries,
                                        onAllowFutureEntriesChange = {
                                                viewModel.setAllowFutureEntries(it)
                                        },
                                        isPreviewLimitEnabled = uiState.isPreviewLimitEnabled,
                                        onIsPreviewLimitEnabledChange = {
                                                viewModel.setPreviewLimitEnabled(it)
                                        },
                                        previewLimitLength = uiState.previewLimitLength,
                                        onPreviewLimitLengthChange = {
                                                viewModel.setPreviewLimitLength(it)
                                        },
                                )
                        }
                }
        }
}
