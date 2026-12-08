package com.mj.yaja.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mj.yaja.ui.theme.LocalSmallDisplay
import com.mj.yaja.ui.theme.stackSettingsChoices

/** Only measure constraints when Small Display actually needs width-dependent layout. */
@Composable
internal fun ResponsivePreferenceRow(label: @Composable () -> Unit, choices: @Composable () -> Unit) {
    val smallDisplay = LocalSmallDisplay.current
    val modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = if (smallDisplay) 10.dp else 14.dp)
    val largeText = LocalDensity.current.fontScale > 1.15f
    if (!smallDisplay || largeText) {
        PreferenceRowContent(stacked = smallDisplay, modifier = modifier, label = label, choices = choices)
    } else {
        BoxWithConstraints(modifier) {
            PreferenceRowContent(
                stacked = stackSettingsChoices(true, maxWidth.value, LocalDensity.current.fontScale),
                label = label,
                choices = choices
            )
        }
    }
}

@Composable
private fun PreferenceRowContent(
    stacked: Boolean,
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit,
    choices: @Composable () -> Unit
) {
    if (stacked) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            label()
            Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) { choices() }
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { label() }
            choices()
        }
    }
}

/** A readable current-value row with a focused, cancellable choice editor. */
@Composable
internal fun <T> PreferenceChoiceRow(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    options: List<Pair<Int, T>>,
    selected: T,
    onSelected: (T) -> Unit,
    optionPadding: Dp = 12.dp,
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
                androidx.compose.material3.TextButton(onClick = {
                    options.getOrNull(draftIndex)?.second?.takeIf(enabled)?.let(onSelected)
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
