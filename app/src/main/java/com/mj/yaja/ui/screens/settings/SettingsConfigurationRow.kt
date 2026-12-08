package com.mj.yaja.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mj.yaja.R

/** Complex configuration uses a dedicated, scrollable panel with live previews. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsConfigurationRow(title: String, summary: String, searchEntries: Set<SettingsSearchEntryId> = emptySet(), content: @Composable () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val target = LocalSettingsSearchId.current
    LaunchedEffect(target) { if (target in searchEntries) open = true }
    Column(Modifier.fillMaxWidth().settingsSearchAnchor(title).clickable { open = true }.padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (open) ModalBottomSheet(onDismissRequest = { open = false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
            val panelTitle = SettingsSearchRegistry.entriesByName[target?.name]?.let { stringResource(it.titleRes) }
            CompositionLocalProvider(LocalSettingsSearchTitle provides panelTitle) { content() }
            TextButton(onClick = { open = false }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.settings_search_close))
            }
        }
    }
}
