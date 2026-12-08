package com.mj.yaja.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mj.yaja.R
import com.mj.yaja.ui.viewmodel.JournalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskerIntegrationScreen(
    viewModel: JournalViewModel,
    onNavigateBack: () -> Unit
) {
    val allowTaskerAccess by viewModel.allowTaskerAccess.collectAsStateWithLifecycle()
    val allowTaskerEvents by viewModel.allowTaskerEvents.collectAsStateWithLifecycle()
    val includeEntryTextInTaskerEvents by viewModel.includeEntryTextInTaskerEvents.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings_tasker_integration_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            TaskerAccessPreferences(
                allowTaskerAccess = allowTaskerAccess, onAllowTaskerAccessChange = viewModel::setAllowTaskerAccess,
                allowTaskerEvents = allowTaskerEvents, onAllowTaskerEventsChange = viewModel::setAllowTaskerEvents,
                includeEntryText = includeEntryTextInTaskerEvents, onIncludeEntryTextChange = viewModel::setIncludeEntryTextInTaskerEvents
            )

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RowTitle(stringResource(R.string.tasker_screen_section_what))
                    BodyText(
                        stringResource(R.string.tasker_screen_body_what)
                    )

                    RowTitle(stringResource(R.string.tasker_screen_section_how))
                    BodyText(
                        stringResource(R.string.tasker_screen_body_how)
                    )

                    RowTitle(stringResource(R.string.tasker_screen_section_notes))
                    BodyText(
                        stringResource(R.string.tasker_screen_body_notes)
                    )

                    RowTitle(stringResource(R.string.tasker_screen_section_example))
                    BodyText(
                        stringResource(R.string.tasker_screen_body_example)
                    )

                    RowTitle(stringResource(R.string.tasker_screen_section_use_cases))
                    BodyText(
                        stringResource(R.string.tasker_screen_use_case_1)
                    )
                    BodyText(
                        stringResource(R.string.tasker_screen_use_case_2)
                    )
                    BodyText(
                        stringResource(R.string.tasker_screen_use_case_3)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun TaskerAccessPreferences(
    allowTaskerAccess: Boolean, onAllowTaskerAccessChange: (Boolean) -> Unit,
    allowTaskerEvents: Boolean, onAllowTaskerEventsChange: (Boolean) -> Unit,
    includeEntryText: Boolean, onIncludeEntryTextChange: (Boolean) -> Unit
) {
    SettingsConnectedGroup {
        PreferencesSwitchRow(title = stringResource(R.string.tasker_screen_allow_add_entry_title),
            subtitle = stringResource(R.string.tasker_screen_allow_add_entry_subtitle),
            checked = allowTaskerAccess, onCheckedChange = onAllowTaskerAccessChange)
        PreferencesSwitchRow(title = stringResource(R.string.tasker_screen_allow_events_title),
            subtitle = stringResource(R.string.tasker_screen_allow_events_subtitle),
            checked = allowTaskerEvents, onCheckedChange = onAllowTaskerEventsChange)
        if (allowTaskerEvents) PreferencesSwitchRow(title = stringResource(R.string.tasker_screen_include_text_title),
            subtitle = stringResource(R.string.tasker_screen_include_text_subtitle),
            checked = includeEntryText, onCheckedChange = onIncludeEntryTextChange)
    }
}

@Composable
private fun RowTitle(text: String) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 22.sp
    )
}
