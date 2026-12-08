package com.mj.yaja.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mj.yaja.R

@Composable
internal fun SettingsTextRow(title: String, value: String, onSave: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(value) }
    SettingsActionRow(title, value, onClick = { draft = value; open = true })
    if (open) AlertDialog(
        onDismissRequest = { open = false }, title = { Text(title) },
        text = { OutlinedTextField(value = draft, onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true) },
        confirmButton = { TextButton(enabled = draft.isNotBlank(), onClick = {
            if (draft != value) onSave(draft)
            open = false
        }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.action_cancel)) } }
    )
}
