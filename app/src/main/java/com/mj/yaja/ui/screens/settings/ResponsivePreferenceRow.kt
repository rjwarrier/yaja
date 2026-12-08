package com.mj.yaja.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** A readable current-value row with a focused, cancellable choice editor. */
@Composable
internal fun <T> PreferenceChoiceRow(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    options: List<Pair<Int, T>>,
    selected: T,
    onSelected: (T) -> Unit,
    enabled: (T) -> Boolean = { true }
) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var draftIndex by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    val label = stringResource(title)
    Column(Modifier.fillMaxWidth().settingsSearchAnchor(label).clickable {
        draftIndex = options.indexOfFirst { it.second == selected }.coerceAtLeast(0)
        open = true
    }.padding(horizontal = 16.dp, vertical = 16.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        options.firstOrNull { it.second == selected }?.let {
            Text(stringResource(it.first), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (open) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(label) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(subtitle), style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 12.dp))
                    Column(Modifier.selectableGroup()) {
                        options.forEachIndexed { index, (text, value) ->
                            Row(Modifier.fillMaxWidth().selectable(
                                selected = draftIndex == index, enabled = enabled(value),
                                role = Role.RadioButton, onClick = { draftIndex = index }
                            ).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.RadioButton(selected = draftIndex == index,
                                    enabled = enabled(value), onClick = null)
                                Text(stringResource(text), Modifier.padding(start = 12.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled(value)) 1f else 0.38f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    enabled = options.getOrNull(draftIndex)?.second?.let(enabled) == true,
                    onClick = {
                    options.getOrNull(draftIndex)?.second?.takeIf { enabled(it) && it != selected }?.let(onSelected)
                    open = false
                }) { Text(stringResource(com.mj.yaja.R.string.action_save)) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { open = false }) {
                    Text(stringResource(com.mj.yaja.R.string.action_cancel))
                }
            }
        )
    }
}
