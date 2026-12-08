package com.mj.yaja.ui.screens

import android.util.Log
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.mj.yaja.R
import com.mj.yaja.ui.design.AppEntranceStrength
import com.mj.yaja.ui.design.AppStaggeredEntrance
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.enterOrNone
import com.mj.yaja.ui.design.exitOrNone
import com.mj.yaja.ui.design.floatTween
import com.mj.yaja.ui.design.tweenSpec
import com.mj.yaja.ui.design.rememberAppEntrance
import com.mj.yaja.ui.design.AppScreenReveal
import com.mj.yaja.ui.utils.ShortcodeManager
import com.mj.yaja.ui.viewmodel.JournalViewModel
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcodesScreen(
        viewModel: JournalViewModel,
        onOpenDrawer: () -> Unit,
        onNavigateBack: () -> Unit,
        showBackButton: Boolean = false
) {
    val customShortcodes by viewModel.customShortcodes.collectAsStateWithLifecycle()
    var showAddShortcodeDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var editingCode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var editingValue by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    val editingShortcode = editingCode?.let { it to editingValue }
    var showHelpDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val fabPlacement by viewModel.fabPlacement.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val entranceTriggered = rememberAppEntrance()

    val exportLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) {
                    uri ->
                uri?.let {
                    scope.launch {
                        try {
                            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                OutputStreamWriter(outputStream).use { writer ->
                                    customShortcodes.forEach { (code, value) ->
                                        writer.write(encodeCsvRow(code, value))
                                        writer.write("\n")
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("ShortcodesScreen", "Failed to export shortcodes", e)
                        }
                    }
                }
            }

    val importLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                uri?.let {
                    scope.launch {
                        try {
                            context.contentResolver.openInputStream(it)?.use { inputStream ->
                                val imported = mutableMapOf<String, String>()
                                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                                    parseCsvRows(reader.readText()).forEach { row ->
                                        if (row.size >= 2) {
                                            imported[row[0].trim()] = row[1]
                                        }
                                    }
                                }
                                if (imported.isNotEmpty()) {
                                    viewModel.importCustomShortcodes(imported)
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("ShortcodesScreen", "Failed to import shortcodes", e)
                        }
                    }
                }
            }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ShortcodesTopBar(
                        onOpenDrawer = onOpenDrawer,
                        onNavigateBack = if (showBackButton) onNavigateBack else null,
                        onImport = {
                                importLauncher.launch(
                                        arrayOf(
                                                "text/comma-separated-values",
                                                "text/csv",
                                                "application/csv"
                                        )
                                )
                        },
                        onExport = { exportLauncher.launch("shortcodes.csv") },
                        onHelp = { showHelpDialog = true },
                        scrollBehavior = scrollBehavior
                )
            },
            floatingActionButton = {
                Box(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                ) {
                        ShortcodesFab(
                                visible = entranceTriggered,
                                onClick = { showAddShortcodeDialog = true },
                                modifier = Modifier.align(fabPlacement.fabAlignment())
                        )
                }
            }
    ) { paddingValues ->
        AppScreenReveal(
            visible = true,
            modifier = Modifier.fillMaxSize()
        ) {
            ShortcodesScreenContent(
                customShortcodes = customShortcodes,
                entranceTriggered = entranceTriggered,
                paddingValues = paddingValues,
                onEdit = { code, value -> editingCode = code; editingValue = value },
                onDelete = { code -> viewModel.removeCustomShortcode(code) },
            )
        }

        ShortcodesDialogs(
                showAddShortcodeDialog = showAddShortcodeDialog,
                editingShortcode = editingShortcode,
                showHelpDialog = showHelpDialog,
                onDismissEdit = {
                        showAddShortcodeDialog = false
                        editingCode = null
                },
                onConfirmEdit = { code, value ->
                        val originalCode = editingShortcode?.first
                        if (originalCode != null && originalCode != code) {
                                viewModel.removeCustomShortcode(originalCode)
                        }
                        viewModel.setCustomShortcode(code, value)
                        showAddShortcodeDialog = false
                        editingCode = null
                },
                onDismissHelp = { showHelpDialog = false }
        )
    }
}

@Composable
fun ShortcodeItem(
        code: String,
        value: String,
        index: Int,
        animateIn: Boolean,
        onEdit: () -> Unit,
        onDelete: () -> Unit,
        modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val preference = LocalAnimationPreference.current
    val isDynamic = value.contains("{{")

    AppStaggeredEntrance(
            visible = animateIn,
            index = index,
            strength = if (index == 0) AppEntranceStrength.HERO else AppEntranceStrength.SECTION,
            modifier = modifier
    ) {
        ElevatedCard(
                onClick = { expanded = !expanded },
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .animateContentSize(animationSpec = preference.tweenSpec(200)),
                colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.large
        ) {
                Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.size(40.dp)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                        Icons.AutoMirrored.Rounded.ShortText,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.size(20.dp)
                                                )
                                        }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = code,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                                text = value,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                        )
                                        if (isDynamic) {
                                                Surface(
                                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                                                        shape = RoundedCornerShape(999.dp),
                                                        modifier = Modifier.padding(top = 6.dp)
                                                ) {
                                                        Text(
                                                                text = stringResource(R.string.shortcodes_dynamic_badge),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                        )
                                                }
                                        }
                                }
                                Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                        }

                        AnimatedVisibility(
                                visible = expanded,
                                enter = preference.enterOrNone(
                                        fadeIn(preference.floatTween(150)) + expandVertically(preference.tweenSpec(200))
                                ),
                                exit = preference.exitOrNone(
                                        fadeOut(preference.floatTween(100)) + shrinkVertically(preference.tweenSpec(180))
                                )
                        ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                        ) {
                                                TextButton(
                                                        onClick = onDelete,
                                                        colors = ButtonDefaults.textButtonColors(
                                                                contentColor = MaterialTheme.colorScheme.error
                                                        ),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                        Text(stringResource(R.string.action_delete), style = MaterialTheme.typography.labelLarge)
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                TextButton(
                                                        onClick = onEdit,
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                        Text(stringResource(R.string.action_edit), style = MaterialTheme.typography.labelLarge)
                                                }
                                        }
                                }
                        }
                }
        }
    }
}

@Composable
fun ShortcodeEditDialog(
        initialCode: String,
        initialValue: String,
        onDismiss: () -> Unit,
        onConfirm: (String, String) -> Unit
) {
    var code by androidx.compose.runtime.saveable.rememberSaveable(initialCode) { mutableStateOf(initialCode) }
    var value by androidx.compose.runtime.saveable.rememberSaveable(initialValue, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(initialValue)) }
    // While true the expansion is still the generated scaffold, so it keeps tracking the code.
    // The first hand edit hands ownership to the user and stops the regeneration for good.
    var scaffolded by androidx.compose.runtime.saveable.rememberSaveable(initialValue) { mutableStateOf(initialValue.isEmpty()) }
    val expansionFocus = remember { FocusRequester() }

    AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
            title = {
                Text(
                    if (initialCode.isEmpty()) {
                        stringResource(R.string.shortcodes_add_title)
                    } else {
                        stringResource(R.string.shortcodes_edit_title)
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                            value = code,
                            onValueChange = { newCode ->
                                code = newCode
                                if (scaffolded) {
                                    value = dynamicScaffoldValue(newCode)
                                }
                            },
                            label = { Text(stringResource(R.string.shortcodes_code_label)) },
                            supportingText = { Text(stringResource(R.string.shortcodes_code_hint)) },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Rounded.ShortText, contentDescription = null)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                    )
                    OutlinedTextField(
                            value = value,
                            onValueChange = { newValue ->
                                // Caret moves alone must not count as taking ownership, or simply
                                // tapping into the field would freeze the scaffold.
                                if (newValue.text != value.text) {
                                    scaffolded = false
                                }
                                value = newValue
                            },
                            label = { Text(stringResource(R.string.shortcodes_expansion_label)) },
                            supportingText = { Text(stringResource(R.string.shortcodes_expansion_hint)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Description, contentDescription = null)
                            },
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(expansionFocus)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused && scaffolded) {
                                            value = value.copy(selection = formatSlotOf(value.text))
                                        }
                                    },
                            shape = MaterialTheme.shapes.medium
                    )
                    val unknownType = ShortcodeManager.unresolvedPlaceholderType(value.text)
                    val accent =
                            if (unknownType != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                    Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                    imageVector =
                                            if (unknownType != null) Icons.Rounded.Warning
                                            else Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                            )
                            Text(
                                    text =
                                            if (unknownType != null) {
                                                stringResource(
                                                        R.string.shortcodes_unknown_placeholder,
                                                        unknownType,
                                                        ShortcodeManager.PLACEHOLDER_TYPES.joinToString(", ")
                                                )
                                            } else {
                                                stringResource(R.string.shortcodes_dynamic_dates_hint)
                                            },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                        onClick = { if (code.isNotBlank()) onConfirm(code, value.text) },
                        enabled = code.startsWith("@") && code.length > 1
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

/**
 * Seeds the expansion field when the code names one of [ShortcodeManager.PLACEHOLDER_TYPES],
 * parking the caret between the colon and the closing braces so the next keystrokes land in the
 * format slot. Any other code seeds nothing: a placeholder named after it could never resolve, so
 * pre-filling one would only be text to delete.
 */
internal fun dynamicScaffoldValue(code: String): TextFieldValue {
    if (!code.startsWith("@")) return TextFieldValue("")
    val token = code.removePrefix("@")
    // Matched loosely but seeded canonically, so @Today still yields a placeholder that resolves.
    val type = ShortcodeManager.PLACEHOLDER_TYPES.firstOrNull { it.equals(token, ignoreCase = true) }
            ?: return TextFieldValue("")
    val scaffold = "{{$type:}}"
    return TextFieldValue(scaffold, selection = formatSlotOf(scaffold))
}

/**
 * The collapsed caret position between a placeholder's colon and its closing braces — the slot the
 * format pattern goes in. Falls back to the end of [text] when there is no placeholder to aim at.
 */
internal fun formatSlotOf(text: String): TextRange {
    val colon = text.lastIndexOf(':')
    return if (colon < 0) TextRange(text.length) else TextRange(colon + 1)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShortcodeHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null) },
            title = { Text(stringResource(R.string.shortcodes_help_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                            stringResource(R.string.shortcodes_help_built_in),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                            stringResource(R.string.shortcodes_help_built_in_examples),
                            style = MaterialTheme.typography.bodyMedium
                    )

                    HorizontalDivider()

                    Text(
                            stringResource(R.string.shortcodes_help_dynamic_patterns),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                            stringResource(R.string.shortcodes_help_dynamic_desc),
                            style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                            stringResource(R.string.shortcodes_help_example),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    Text(
                            stringResource(R.string.shortcodes_help_format_codes_title),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                    )
                    // Each code is shown against the current date/time rather than a written
                    // description: the sample is self-explanatory, and it localises itself
                    // through the formatter instead of needing 14 translated strings.
                    val sample = remember { LocalDateTime.now() }
                    FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FORMAT_CODE_SAMPLES.forEach { pattern ->
                            FormatCodeChip(pattern = pattern, sample = sample)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } }
    )
}

/** Pattern letters worth showing, ordered coarsest unit first. */
private val FORMAT_CODE_SAMPLES =
        listOf("yyyy", "yy", "MM", "MMM", "MMMM", "dd", "EEE", "EEEE", "HH", "hh", "mm", "ss", "a", "ww")

@Composable
private fun FormatCodeChip(pattern: String, sample: LocalDateTime) {
    // 'ww' needs week fields some locales resolve differently, so a pattern that cannot be
    // rendered is shown bare rather than taking the dialog down with it.
    val rendered = remember(pattern, sample) {
        runCatching {
            sample.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
        }.getOrNull()
    }
    Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(999.dp)
    ) {
        Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = pattern,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
            )
            if (rendered != null) {
                Text(
                        text = rendered,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun encodeCsvField(value: String): String {
    val escaped = value.replace("\"", "\"\"")
    return "\"$escaped\""
}

private fun encodeCsvRow(code: String, value: String): String =
    "${encodeCsvField(code)},${encodeCsvField(value)}"

private fun parseCsvRows(text: String): List<List<String>> {
    if (text.isBlank()) return emptyList()

    val rows = mutableListOf<List<String>>()
    val row = mutableListOf<String>()
    val field = StringBuilder()
    var inQuotes = false
    var index = 0

    fun flushField() {
        row.add(field.toString())
        field.setLength(0)
    }

    fun flushRow() {
        if (row.isNotEmpty()) {
            rows.add(row.toList())
            row.clear()
        }
    }

    while (index < text.length) {
        val ch = text[index]
        when {
            ch == '"' -> {
                if (inQuotes && index + 1 < text.length && text[index + 1] == '"') {
                    field.append('"')
                    index++
                } else {
                    inQuotes = !inQuotes
                }
            }
            ch == ',' && !inQuotes -> flushField()
            ch == '\r' && !inQuotes -> {
                flushField()
                flushRow()
                if (index + 1 < text.length && text[index + 1] == '\n') {
                    index++
                }
            }
            ch == '\n' && !inQuotes -> {
                flushField()
                flushRow()
            }
            else -> field.append(ch)
        }
        index++
    }

    if (field.isNotEmpty() || row.isNotEmpty()) {
        flushField()
        flushRow()
    }

    return rows.filter { it.size >= 2 }
}
