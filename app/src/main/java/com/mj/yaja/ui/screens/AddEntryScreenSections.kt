package com.mj.yaja.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mj.yaja.data.AnimationPreference
import com.mj.yaja.data.DateKeywordEntry
import com.mj.yaja.data.DateOrderPreference
import com.mj.yaja.data.EntryKind
import com.mj.yaja.data.EntryRevisitMetadata
import com.mj.yaja.data.EntryTemplate
import com.mj.yaja.data.FabPlacement
import com.mj.yaja.data.KeywordDefinition
import com.mj.yaja.data.parseEntryKind
import com.mj.yaja.data.parseEntryRevisitMetadata
import com.mj.yaja.data.stripEntryKindMetadata
import com.mj.yaja.data.stripEntryRevisitMetadata
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEntryTransientSheets(
    showHelpDialog: Boolean,
    onDismissHelp: () -> Unit,
    showTemplateSheet: Boolean,
    onDismissTemplateSheet: () -> Unit,
    entryTemplates: List<EntryTemplate>,
    recentTemplateIds: List<String>,
    favoriteTemplateIds: Set<String>,
    onToggleFavoriteTemplate: (String) -> Unit,
    onTemplatePreview: (EntryTemplate) -> Unit,
    onTemplateSelected: (EntryTemplate) -> Unit,
    templatePreview: EntryTemplate?,
    onDismissTemplatePreview: () -> Unit,
    onUsePreviewTemplate: (EntryTemplate) -> Unit,
    showTemplateMergeDialog: Boolean,
    pendingTemplate: EntryTemplate?,
    onDismissTemplateMerge: () -> Unit,
    onInsertBelow: () -> Unit,
    onInsertAtCursor: () -> Unit,
    onReplaceDraft: () -> Unit,
    showReviewSheet: Boolean,
    onDismissReviewSheet: () -> Unit,
    reviewTodos: List<ReviewTodoSuggestion>,
    reviewMentions: List<ReviewMentionSuggestion>,
    isStarred: Boolean,
    onStarredChange: (Boolean) -> Unit,
    dayLabel: String,
    onDayLabelChange: (String) -> Unit,
    revisitDate: LocalDate?,
    onRevisitDateChange: (LocalDate?) -> Unit,
    revisitNote: String,
    onRevisitNoteChange: (String) -> Unit,
    selectedDate: LocalDate,
    onExtractTodos: () -> Unit,
    onSave: () -> Unit,
    showTimePicker: Boolean,
    initialTime: String,
    onDismissTimePicker: () -> Unit,
    onConfirmTimePicker: (String) -> Unit,
    showDiscardDialog: Boolean,
    onDismissDiscardDialog: () -> Unit,
    onConfirmDiscard: () -> Unit
) {
    if (showDiscardDialog) {
        DiscardChangesDialog(
            onDismiss = onDismissDiscardDialog,
            onConfirmDiscard = onConfirmDiscard
        )
    }

    if (showHelpDialog) {
        AddEntryHelpDialog(onDismiss = onDismissHelp)
    }

    if (showTemplateSheet) {
        ModalBottomSheet(onDismissRequest = onDismissTemplateSheet) {
            EntryTemplateSheet(
                templates = entryTemplates,
                recentTemplateIds = recentTemplateIds,
                favoriteTemplateIds = favoriteTemplateIds,
                onToggleFavorite = onToggleFavoriteTemplate,
                onTemplatePreview = onTemplatePreview,
                onTemplateSelected = onTemplateSelected
            )
        }
    }

    if (templatePreview != null) {
        ModalBottomSheet(onDismissRequest = onDismissTemplatePreview) {
            TemplatePreviewSheet(
                template = templatePreview,
                isFavorited = favoriteTemplateIds.contains(templatePreview.id),
                onToggleFavorite = { onToggleFavoriteTemplate(templatePreview.id) },
                onUseTemplate = { onUsePreviewTemplate(templatePreview) }
            )
        }
    }

    if (showTemplateMergeDialog && pendingTemplate != null) {
        TemplateMergeDialog(
            template = pendingTemplate,
            onDismiss = onDismissTemplateMerge,
            onInsertBelow = onInsertBelow,
            onInsertAtCursor = onInsertAtCursor,
            onReplaceDraft = onReplaceDraft
        )
    }

    if (showReviewSheet) {
        ModalBottomSheet(onDismissRequest = onDismissReviewSheet) {
            EntryReviewSheet(
                reviewTodos = reviewTodos,
                reviewMentions = reviewMentions,
                isStarred = isStarred,
                onStarredChange = onStarredChange,
                dayLabel = dayLabel,
                onDayLabelChange = onDayLabelChange,
                revisitDate = revisitDate,
                onRevisitDateChange = onRevisitDateChange,
                revisitNote = revisitNote,
                onRevisitNoteChange = onRevisitNoteChange,
                selectedDate = selectedDate,
                onExtractTodos = onExtractTodos,
                onSave = onSave
            )
        }
    }

    if (showTimePicker) {
        EntryTimePickerDialog(
            initialTime = initialTime,
            onDismiss = onDismissTimePicker,
            onConfirm = onConfirmTimePicker
        )
    }
}

// Vertical room the full editor chrome needs at font scale 1, itemised so the total can
// be audited against the layout instead of being a single unexplained number.
//
// The top bar pads itself by the status-bar inset. Whether that inset lands inside the
// height the editor measures depends on how the activity fits system windows, so this
// term is an allowance rather than a measurement: real padding in one mode, slack in
// the other. The estimate is coarse either way — the threshold only has to separate a
// usable editor from an unusable one.
private val EDITOR_STATUS_BAR_ALLOWANCE = 28.dp
private val EDITOR_TOP_BAR_HEIGHT = 62.dp
private val EDITOR_DATE_CARD_HEIGHT = 100.dp
private val EDITOR_QUICK_INSERT_HEIGHT = 70.dp
private val EDITOR_COUNT_FOOTER_HEIGHT = 52.dp

/** Total chrome above and below the editor at font scale 1. */
internal val EDITOR_CHROME_HEIGHT =
    EDITOR_STATUS_BAR_ALLOWANCE +
        EDITOR_TOP_BAR_HEIGHT +
        EDITOR_DATE_CARD_HEIGHT +
        EDITOR_QUICK_INSERT_HEIGHT +
        EDITOR_COUNT_FOOTER_HEIGHT

/** Editor height worth keeping at font scale 1: three lines of the 24sp editor text. */
internal val EDITOR_MIN_VISIBLE_HEIGHT = 72.dp

/**
 * Whether the editor is squeezed hard enough to turn focus mode on for the user.
 *
 * Deliberately takes the window and keyboard heights only, never the height of the
 * chrome that focus mode would hide, so enabling focus mode cannot change the answer
 * and flip the layout back and forth.
 */
internal fun shouldAutoEnableFocusMode(
    isEditingMode: Boolean,
    imeHeight: Dp,
    availableHeight: Dp,
    fontScale: Float
): Boolean =
    isEditingMode &&
        imeHeight > 0.dp &&
        availableHeight < (EDITOR_CHROME_HEIGHT + EDITOR_MIN_VISIBLE_HEIGHT) * fontScale

@Composable
internal fun AddEntryTopSection(
    headerMode: String,
    isEditingMode: Boolean,
    isSaving: Boolean,
    canDelete: Boolean,
    showJumpToToday: Boolean,
    onBack: () -> Unit,
    onShowHelp: () -> Unit,
    onShowTemplates: () -> Unit,
    onDelete: () -> Unit,
    isFocusMode: Boolean,
    isFocusModeAuto: Boolean,
    onToggleFocusMode: () -> Unit,
    onJumpToToday: () -> Unit,
    shareText: String,
    showDateHeader: Boolean,
    selectedDate: LocalDate,
    dayLabel: String,
    recordedTime: String,
    selectedEntryKind: EntryKind,
    entryText: String,
    onRecordedTimeClick: () -> Unit,
    dayFormatter: DateTimeFormatter,
    weekdayFormatter: DateTimeFormatter,
    monthYearFormatter: DateTimeFormatter
) {
    Column {
        AddEntryTopBar(
            headerMode = headerMode,
            isEditingMode = isEditingMode,
            isSaving = isSaving,
            canDelete = canDelete,
            showJumpToToday = showJumpToToday,
            onBack = onBack,
            onShowHelp = onShowHelp,
            onShowTemplates = onShowTemplates,
            onDelete = onDelete,
            isFocusMode = isFocusMode,
            isFocusModeAuto = isFocusModeAuto,
            onToggleFocusMode = onToggleFocusMode,
            onJumpToToday = onJumpToToday,
            shareText = shareText
        )

        if (showDateHeader) {
            EditorDateHeaderCard(
                selectedDate = selectedDate,
                dayLabel = dayLabel,
                recordedTime = recordedTime,
                selectedEntryKind = selectedEntryKind,
                entryText = entryText,
                isEditingMode = isEditingMode,
                onRecordedTimeClick = onRecordedTimeClick,
                dayFormatter = dayFormatter,
                weekdayFormatter = weekdayFormatter,
                monthYearFormatter = monthYearFormatter
            )
        }
    }
}

internal fun AddEntryReviewExtractAction(
    textFieldValue: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit
) {
    val updatedText = convertReviewTodosToChecklist(textFieldValue.text)
    onValueChange(
        textFieldValue.copy(
            text = updatedText,
            selection = TextRange(updatedText.length)
        )
    )
}

internal fun buildInitialEntryEditorText(
    editingEntry: String?,
    entryTimeMarkerRegex: Regex
): String {
    var text = editingEntry ?: ""
    text = stripEntryRevisitMetadata(text)
    text = stripEntryKindMetadata(text)
    text = text.replace(entryTimeMarkerRegex, "")
    return text
}

internal fun buildInitialEntryKind(
    editingEntry: String?
): EntryKind =
    editingEntry?.let(::parseEntryKind) ?: EntryKind.NORMAL

internal fun buildInitialEntryTextFieldValue(
    initialText: String
): TextFieldValue =
    TextFieldValue(
        initialText,
        selection = TextRange(initialText.length)
    )

internal fun buildAddEntryHeaderMode(
    editingEntry: String?,
    isEditingMode: Boolean
): String =
    when {
        editingEntry == null -> "New Entry"
        isEditingMode -> "Edit Entry"
        else -> "View Entry"
    }

internal fun buildSaveMutationLabel(
    editingEntry: String?
): String =
    if (editingEntry != null) {
        "Updating..."
    } else {
        "Saving..."
    }

/** Above this a draft isn't kept: Android rejects saved state much past a megabyte. */
private const val MAX_SAVED_DRAFT_CHARS = 100_000

internal val DraftTextSaver = androidx.compose.runtime.saveable.Saver<androidx.compose.ui.text.input.TextFieldValue, Any>(
    save = { value ->
        if (value.text.length > MAX_SAVED_DRAFT_CHARS) null
        else with(androidx.compose.ui.text.input.TextFieldValue.Saver) { save(value) }
    },
    restore = { androidx.compose.ui.text.input.TextFieldValue.Saver.restore(it) }
)

internal fun buildDefaultRecordedTime(
    editingEntry: String?,
    recordedTimeFormatter: DateTimeFormatter,
    extractRecordedTime: (String?) -> String?
): String {
    val timeMatch = editingEntry?.let { Regex("<!--time:(.*?)-->").find(it) }
    val timeStr = timeMatch?.groupValues?.get(1)
    return extractRecordedTime(timeStr) ?: LocalTime.now().format(recordedTimeFormatter)
}

internal fun buildEntryRevisitMetadata(
    editingEntry: String?
): EntryRevisitMetadata =
    editingEntry?.let(::parseEntryRevisitMetadata) ?: EntryRevisitMetadata()

internal fun shouldUseLegacyDayRevisitFallback(
    editingEntry: String?,
    editingIndex: Int,
    entryRevisitMetadata: EntryRevisitMetadata,
    currentRevisitDate: LocalDate?
): Boolean =
    editingEntry != null &&
        editingIndex == 0 &&
        entryRevisitMetadata.revisitOn == null &&
        currentRevisitDate != null

internal fun isDateFavorited(
    selectedDate: LocalDate,
    favoritedDates: Set<String>
): Boolean = favoritedDates.contains(selectedDate.toString())

internal fun buildInitialReviewRevisitDate(
    entryRevisitMetadata: EntryRevisitMetadata,
    currentRevisitDate: LocalDate?,
    shouldUseLegacyDayRevisitFallback: Boolean
): LocalDate? =
    entryRevisitMetadata.revisitOn
        ?: if (shouldUseLegacyDayRevisitFallback) currentRevisitDate else null

internal fun buildInitialReviewRevisitNote(
    entryRevisitMetadata: EntryRevisitMetadata,
    currentRevisitNote: String,
    shouldUseLegacyDayRevisitFallback: Boolean
): String =
    if (entryRevisitMetadata.revisitOn != null) {
        entryRevisitMetadata.note
    } else if (shouldUseLegacyDayRevisitFallback) {
        currentRevisitNote
    } else {
        ""
    }

internal fun resolvePrimaryEditorAction(
    isEditingMode: Boolean,
    hasText: Boolean,
    isSaving: Boolean,
    entryReviewEnabled: Boolean,
    onEnterEditMode: () -> Unit,
    onOpenReview: () -> Unit,
    onCommitSave: () -> Unit
) {
    if (!isEditingMode) {
        onEnterEditMode()
    } else if (hasText && !isSaving) {
        if (entryReviewEnabled) {
            onOpenReview()
        } else {
            onCommitSave()
        }
    }
}

internal fun finishTemplateSelectionFlow(
    updatePendingTemplate: (EntryTemplate?) -> Unit,
    updateShowTemplateMergeDialog: (Boolean) -> Unit,
    updateShowTemplateSheet: (Boolean) -> Unit
) {
    updatePendingTemplate(null)
    updateShowTemplateMergeDialog(false)
    updateShowTemplateSheet(false)
}

internal fun applyEditorTemplate(
    template: EntryTemplate,
    mode: TemplateInsertMode,
    onTemplateUsed: (String) -> Unit,
    currentValue: TextFieldValue,
    updateValue: (TextFieldValue) -> Unit,
    onFinish: () -> Unit
) {
    applyTemplate(
        template = template,
        mode = mode,
        onTemplateUsed = onTemplateUsed,
        currentValue = currentValue,
        updateValue = updateValue,
        onFinish = onFinish
    )
}

internal fun stageEditorTemplateSelection(
    template: EntryTemplate,
    currentValue: TextFieldValue,
    onApplyImmediately: (EntryTemplate) -> Unit,
    onRequireMergeChoice: (EntryTemplate) -> Unit
) {
    if (currentValue.text.isBlank()) {
        onApplyImmediately(template)
    } else {
        onRequireMergeChoice(template)
    }
}

@Composable
internal fun AddEntryBodySection(
    paddingValues: PaddingValues,
    isEditingMode: Boolean,
    textFieldValue: TextFieldValue,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    isFocusMode: Boolean,
    selectedDate: LocalDate,
    keywords: List<KeywordDefinition>,
    keywordHighlightingEnabled: Boolean,
    dateOrderPreference: DateOrderPreference,
    customDateKeywords: List<DateKeywordEntry>,
    onDateClick: (LocalDate) -> Unit,
    customShortcodes: Map<String, String>,
    motionPreference: AnimationPreference,
    isSaving: Boolean,
    mutationLabel: String?,
    fabPlacement: FabPlacement = FabPlacement.RIGHT,
    hasContentToSave: Boolean,
    selectedEntryKind: EntryKind,
    selectedListMode: ListInsertMode,
    onSelectEvent: () -> Unit,
    onInsertTodo: () -> Unit,
    onToggleNumberedList: () -> Unit,
    onToggleBulletedList: () -> Unit,
    onInsertNumericList: () -> Unit,
    onInsertAlphabeticList: () -> Unit,
    onInsertPlusBullet: () -> Unit,
    onInsertQuoteBullet: () -> Unit,
    onBold: () -> Unit,
    onItalic: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val isFormattingBarVisible = isEditingMode && !textFieldValue.selection.collapsed

    Box(
        modifier =
            Modifier.fillMaxSize()
                .padding(paddingValues)
                .then(
                    if (isFormattingBarVisible) Modifier
                    else Modifier.navigationBarsPadding()
                )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier.fillMaxSize().padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                if (!isEditingMode) {
                    EntryViewBody(
                        text = textFieldValue.text,
                        entryDate = selectedDate,
                        keywords = keywords,
                        keywordHighlightingEnabled = keywordHighlightingEnabled,
                        dateOrderPreference = dateOrderPreference,
                        customDateKeywords = customDateKeywords,
                        onDateClick = onDateClick,
                        modifier =
                            Modifier.fillMaxWidth()
                                .weight(1f)
                    )
                } else {
                    if (!isFocusMode) {
                        EntryQuickInsertChips(
                            selectedEntryKind = selectedEntryKind,
                            selectedListMode = selectedListMode,
                            onSelectEvent = onSelectEvent,
                            onInsertTodo = onInsertTodo,
                            onToggleNumberedList = onToggleNumberedList,
                            onToggleBulletedList = onToggleBulletedList,
                            onInsertNumericList = onInsertNumericList,
                            onInsertAlphabeticList = onInsertAlphabeticList,
                            onInsertPlusBullet = onInsertPlusBullet,
                            onInsertQuoteBullet = onInsertQuoteBullet,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    EntryEditorField(
                        value = textFieldValue,
                        customShortcodes = customShortcodes,
                        onValueChange = onTextFieldValueChange,
                        autoFocus = isEditingMode,
                        modifier =
                            Modifier.fillMaxWidth()
                                .weight(1f)
                    )
                }

                if (!isFocusMode) {
                    EntryCountFooter(
                        text = textFieldValue.text,
                        motionPreference = motionPreference,
                        modifier =
                            Modifier.padding(bottom = 16.dp)
                                .align(Alignment.CenterHorizontally)
                    )
                }
            }

            AddEntryFloatingChrome(
                isFormattingBarVisible = isFormattingBarVisible && !isFocusMode,
                motionPreference = motionPreference,
                onBold = onBold,
                onItalic = onItalic,
                isSaving = isSaving,
                mutationLabel = mutationLabel,
                fabPlacement = fabPlacement,
                isEditingMode = isEditingMode,
                hasContentToSave = hasContentToSave,
                onPrimaryAction = onPrimaryAction
            )
        }
    }
}
