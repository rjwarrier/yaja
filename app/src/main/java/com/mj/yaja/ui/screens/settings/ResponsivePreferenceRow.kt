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

/** Shared theme, selection semantics and disabled appearance for Journal choices. */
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
    ResponsivePreferenceRow(
        label = {
            Column {
                Text(stringResource(title), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        choices = {
            Row(
                Modifier.selectableGroup()
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEach { (label, value) ->
                    val isSelected = selected == value
                    val isEnabled = enabled(value)
                    Box(
                        Modifier.background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            MaterialTheme.shapes.small
                        ).selectable(
                            selected = isSelected, enabled = isEnabled, role = Role.RadioButton,
                            onClick = { onSelected(value) }
                        ).padding(horizontal = optionPadding, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(label), style = MaterialTheme.typography.labelLarge,
                            color = when {
                                !isEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    )
}
