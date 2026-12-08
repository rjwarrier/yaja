package com.mj.yaja.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mj.yaja.R

@Composable
internal fun SettingsSliderRow(
    title: String, summary: String, value: Float,
    range: ClosedFloatingPointRange<Float>, steps: Int = 0,
    onSave: (Float) -> Unit, format: (Float) -> String
) {
    var open by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableFloatStateOf(value) }
    Column(Modifier.fillMaxWidth().settingsSearchAnchor(title).clickable { draft = value.coerceIn(range); open = true }
        .padding(horizontal = 16.dp, vertical = 16.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(format(value), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false }, title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(summary)
            Text(format(draft), Modifier.padding(top = 16.dp), color = MaterialTheme.colorScheme.primary)
            Slider(value = draft.coerceIn(range), onValueChange = { draft = it }, valueRange = range, steps = steps)
        } },
        confirmButton = { TextButton(onClick = {
            val clamped = draft.coerceIn(range)
            if (kotlin.math.abs(clamped - value) > 0.0001f) {
                val next = snapSettingsSliderValue(clamped, range, steps)
                if (kotlin.math.abs(next - value) > 0.0001f) onSave(next)
            }
            open = false
        }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.action_cancel)) } }
    )
}
