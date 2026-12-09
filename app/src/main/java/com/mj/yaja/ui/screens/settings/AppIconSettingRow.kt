package com.mj.yaja.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mj.yaja.R
import com.mj.yaja.ui.theme.AppIcon

@Composable
internal fun AppIconSettingRow(selected: AppIcon, onSelected: (AppIcon) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var draftId by rememberSaveable { mutableStateOf(selected.id) }
    val title = stringResource(R.string.settings_app_icon_label)
    Row(Modifier.fillMaxWidth().settingsSearchAnchor(title).clickable {
        draftId = selected.id
        open = true
    }.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(selected.labelRes), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AppIconPreview(selected, Modifier.size(40.dp).testTag("app-icon-current-preview"))
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.settings_app_icon_desc), style = MaterialTheme.typography.bodyMedium)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(80.dp),
                    state = rememberLazyGridState(initialFirstVisibleItemIndex = selected.ordinal),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
                        .selectableGroup().testTag("app-icon-options"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AppIcon.entries, key = { it.id }) { icon ->
                        val checked = draftId == icon.id
                        val shape = RoundedCornerShape(16.dp)
                        Column(Modifier.fillMaxWidth().clip(shape)
                            .background(if (checked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(if (checked) 2.dp else 0.dp,
                                if (checked) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent, shape)
                            .selectable(selected = checked, role = Role.RadioButton, onClick = { draftId = icon.id })
                            .testTag("app-icon-option-${icon.id}").padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppIconPreview(icon, Modifier.size(56.dp).testTag("app-icon-preview-${icon.id}"))
                            Text(stringResource(icon.labelRes), style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                color = if (checked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = {
            AppIcon.entries.firstOrNull { it.id == draftId }?.takeIf { it != selected }?.let(onSelected)
            open = false
        }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.action_cancel)) } }
    )
}

/** Preview the launcher artwork with its background and adaptive-icon safe area. */
@Composable
private fun AppIconPreview(icon: AppIcon, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(14.dp)).background(colorResource(R.color.ic_launcher_background))) {
        Image(painterResource(icon.foregroundRes), contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.5f; scaleY = 1.5f })
    }
}
