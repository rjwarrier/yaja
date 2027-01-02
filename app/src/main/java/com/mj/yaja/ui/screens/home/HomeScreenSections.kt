package com.mj.yaja.ui.screens

import androidx.compose.animation.core.Spring
import com.mj.yaja.ui.design.itemSpring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.State
import com.mj.yaja.ui.theme.LocalSmallDisplay
import com.mj.yaja.data.DayHeaderMode
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import com.mj.yaja.data.AnimationPreference
import com.mj.yaja.data.KeywordMatch
import com.mj.yaja.ui.components.AnimatedMenuButton
import com.mj.yaja.ui.design.AppStaggeredEntrance
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.enterOrNone
import com.mj.yaja.ui.design.expressiveFabMotion
import com.mj.yaja.ui.design.exitOrNone
import com.mj.yaja.ui.design.floatSpring
import com.mj.yaja.ui.design.floatTween
import com.mj.yaja.ui.design.scaledDelay
import com.mj.yaja.ui.design.scaledDuration
import com.mj.yaja.ui.theme.metaSmallTextStyle
import com.mj.yaja.ui.theme.metaTextStyle
import com.mj.yaja.ui.utils.MarkdownUtils
import com.mj.yaja.R
import com.mj.yaja.data.estimateReadingTimeMinutes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DayLabelDialog(
    currentDayLabel: String,
    dayLabelInput: String,
    onDayLabelInputChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (currentDayLabel.isEmpty()) stringResource(R.string.home_add_label_title)
                else stringResource(R.string.home_edit_label_title)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.home_day_label_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextField(
                    value = dayLabelInput,
                    onValueChange = { if (it.length <= 30) onDayLabelInputChange(it) },
                    placeholder = { Text(stringResource(R.string.home_day_label_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text(stringResource(R.string.home_char_count_format, dayLabelInput.length)) }
                )
            }
        },
        confirmButton = { Button(onClick = onSave) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            if (currentDayLabel.isNotEmpty()) {
                TextButton(onClick = onRemove) { Text(stringResource(R.string.action_remove)) }
            } else {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    )
}

@Composable
fun StarLabelDialog(
    labelInput: String,
    onLabelInputChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_star_label_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.home_star_label_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextField(
                    value = labelInput,
                    onValueChange = { if (it.length <= 30) onLabelInputChange(it) },
                    placeholder = { Text(stringResource(R.string.home_star_label_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text(stringResource(R.string.home_char_count_format, labelInput.length)) }
                )
            }
        },
        confirmButton = { Button(onClick = onConfirm) { Text(stringResource(R.string.home_star_button)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
fun UndoDeleteBar(
    visible: Boolean,
    deletedEntryCount: Int,
    undoCountdownValue: () -> Float,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionPreference = LocalAnimationPreference.current
    AnimatedVisibility(
        visible = visible,
        enter = motionPreference.enterOrNone(
            slideInVertically(
                tween(durationMillis = motionPreference.scaledDuration(220))
            ) { it } + fadeIn(motionPreference.floatTween(200))
        ),
        exit = motionPreference.exitOrNone(
            slideOutVertically(
                tween(durationMillis = motionPreference.scaledDuration(180))
            ) { it } + fadeOut(motionPreference.floatTween(150))
        ),
        modifier = modifier
    ) {
        val containerColor = MaterialTheme.colorScheme.errorContainer
        val contentColor = MaterialTheme.colorScheme.onErrorContainer
        val actionColor = MaterialTheme.colorScheme.error
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                    val currentCountdown by rememberUpdatedState(undoCountdownValue)
                    val secondsLeft by remember {
                        derivedStateOf { kotlin.math.ceil((currentCountdown() * 5).toDouble()).toInt() }
                    }
                    CircularProgressIndicator(
                        progress = undoCountdownValue,
                        modifier = Modifier.size(36.dp),
                        color = contentColor,
                        trackColor = contentColor.copy(alpha = 0.22f),
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = "$secondsLeft",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.home_entries_deleted_count,
                            deletedEntryCount,
                            deletedEntryCount
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.86f),
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onUndo,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = actionColor
                    )
                ) {
                    Text(
                        text = stringResource(R.string.home_restore_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    selectedDate: LocalDate,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onClearSearch: () -> Unit,
    searchFocusRequested: Boolean = false,
    onSearchFocusConsumed: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    isFavorited: Boolean,
    onToggleStar: () -> Unit,
    hideTextModeEnabled: Boolean,
    onHideTextModeEnabledChange: (Boolean) -> Unit,
    entryCount: Int,
    totalWords: Int,
    totalChars: Int,
    dayHeaderMode: DayHeaderMode,
    showDayHeaderStats: Boolean,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    swipeToNavigateDatesEnabled: Boolean,
    onEditDayLabel: () -> Unit,
    dayLabel: String,
    starredLabels: Map<LocalDate, String>,
    onOpenVersionSnapshots: () -> Unit,
    showVersionSnapshotsButton: Boolean,
    versionSnapshotsCount: Int
) {
    val motionPreference = LocalAnimationPreference.current
    val dayFormatter = remember { DateTimeFormatter.ofPattern("dd") }
    val monthYearFormatter = remember { DateTimeFormatter.ofPattern("MMMM, yyyy") }
    val weekdayFormatter = remember { DateTimeFormatter.ofPattern("EEEE") }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Measured off the window rather than with BoxWithConstraints: this row recomposes on
            // every search keystroke, and a SubcomposeLayout here would pay for that each time.
            // 16.dp of padding either side, so the row is 32.dp narrower than the window.
            val compactSearch = LocalConfiguration.current.screenWidthDp.dp - 32.dp < 360.dp
            // The dashboard's search button lands here; focusing the field (which raises the
            // keyboard) is what makes that tap read as "search" rather than a plain jump to Today.
            val smallDisplay = LocalSmallDisplay.current
            val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
            val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
            var searchExpanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
            val showSearch = !smallDisplay || searchExpanded || searchQuery.isNotEmpty() || searchFocusRequested
            val searchFocusRequester = remember { FocusRequester() }
            LaunchedEffect(searchFocusRequested, searchExpanded) {
                if (searchFocusRequested || searchExpanded) {
                    searchExpanded = true
                    searchFocusRequester.requestFocus()
                    if (searchFocusRequested) onSearchFocusConsumed()
                }
            }
            val closeSearch: () -> Unit = {
                onClearSearch()
                searchExpanded = false
                focusManager.clearFocus()
                keyboardController?.hide()
            }
            androidx.activity.compose.BackHandler(enabled = smallDisplay && searchExpanded, onBack = closeSearch)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (smallDisplay) 12.dp else 16.dp, vertical = if (smallDisplay) 4.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedMenuButton(onClick = onOpenDrawer)

                if (smallDisplay && !showSearch) {
                    IconButton(onClick = { searchExpanded = true }) {
                        Icon(Icons.Rounded.Search, stringResource(R.string.home_cd_search), tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.weight(1f))
                }
                if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = {
                        Text(
                            // The narrow label deliberately shares the search icon's description:
                            // both want the bare word "Search", already translated everywhere.
                            stringResource(
                                if (compactSearch) R.string.home_cd_search
                                else R.string.home_search_placeholder
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(searchFocusRequester),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.home_cd_search),
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty() || (smallDisplay && searchExpanded)) {
                            IconButton(onClick = if (smallDisplay) closeSearch else onClearSearch) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.home_cd_clear_search),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    singleLine = true
                )
                }

                if (!smallDisplay || !showSearch) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(46.dp),
                    onClick = { onHideTextModeEnabledChange(!hideTextModeEnabled) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector =
                                if (hideTextModeEnabled) Icons.Rounded.VisibilityOff
                                else Icons.Rounded.Visibility,
                            contentDescription =
                                if (hideTextModeEnabled) {
                                    stringResource(R.string.home_cd_disable_hide_text_mode)
                                } else {
                                    stringResource(R.string.home_cd_enable_hide_text_mode)
                                },
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val starScale = remember { Animatable(1f) }
                LaunchedEffect(isFavorited, motionPreference) {
                    if (motionPreference == AnimationPreference.OFF) {
                        starScale.snapTo(1f)
                    } else {
                        starScale.snapTo(1f)
                        starScale.animateTo(
                            targetValue = 1f,
                            animationSpec = keyframes {
                                durationMillis = if (motionPreference == AnimationPreference.REDUCED) 260 else 400
                                if (motionPreference == AnimationPreference.REDUCED) {
                                    1.18f at 70
                                    0.96f at 160
                                    1f at 260
                                } else {
                                    1.45f at 80
                                    0.85f at 180
                                    1.15f at 270
                                    1f at 400
                                }
                            }
                        )
                    }
                }

                val favoriteColor = MaterialTheme.colorScheme.tertiary
                val favoriteContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                Surface(
                    color = if (isFavorited) favoriteContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(46.dp),
                    onClick = onToggleStar
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = isFavorited,
                            transitionSpec = {
                                if (motionPreference == AnimationPreference.OFF) {
                                    androidx.compose.animation.EnterTransition.None togetherWith
                                        androidx.compose.animation.ExitTransition.None
                                } else {
                                    (scaleIn(
                                        motionPreference.floatSpring(
                                            dampingRatio = 0.5f,
                                            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                                        )
                                    ) + fadeIn(motionPreference.floatTween(150))) togetherWith
                                        (scaleOut(
                                            motionPreference.floatSpring(
                                                dampingRatio = 0.8f,
                                                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                                            )
                                        ) + fadeOut(motionPreference.floatTween(100)))
                                }
                            },
                            contentAlignment = Alignment.Center,
                            label = "StarIconMorph"
                        ) { starred ->
                            Icon(
                                imageVector = if (starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = stringResource(R.string.home_cd_favorite),
                                tint = if (starred) favoriteColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = starScale.value
                                    scaleY = starScale.value
                                }
                            )
                        }
                    }
                }
            }
            }

            AnimatedVisibility(
                visible = searchQuery.isEmpty(),
                enter = motionPreference.enterOrNone(
                    fadeIn(motionPreference.floatTween(180)) + slideInVertically(
                        tween(durationMillis = motionPreference.scaledDuration(220))
                    ) { -it / 3 }
                ),
                exit = motionPreference.exitOrNone(
                    fadeOut(motionPreference.floatTween(140)) + slideOutVertically(
                        tween(durationMillis = motionPreference.scaledDuration(180))
                    ) { -it / 3 }
                )
            ) {
                HomeDateNavigator(
                    selectedDate = selectedDate,
                    onPreviousDate = onPreviousDate,
                    onNextDate = onNextDate,
                    onSelectDate = onSelectDate,
                    swipeToNavigateDatesEnabled = swipeToNavigateDatesEnabled,
                    onEditDayLabel = onEditDayLabel,
                    dayLabel = dayLabel,
                    starredLabels = starredLabels,
                    onOpenVersionSnapshots = onOpenVersionSnapshots,
                    showVersionSnapshotsButton = showVersionSnapshotsButton,
                    versionSnapshotsCount = versionSnapshotsCount,
                    entryCount = entryCount,
                    totalWords = totalWords,
                    totalChars = totalChars,
                    dayHeaderMode = dayHeaderMode,
                    showDayHeaderStats = showDayHeaderStats,
                    dayFormatter = dayFormatter,
                    weekdayFormatter = weekdayFormatter,
                    monthYearFormatter = monthYearFormatter
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeDailyInsightsRow(entryCount: Int, totalWords: Int, totalChars: Int) {
    HomeDailyInsightsRow(
        entryCount = entryCount,
        totalWords = totalWords,
        totalChars = totalChars,
        readingTimeMinutes = estimateReadingTimeMinutes(totalWords),
        versionCount = 0,
        onOpenVersionSnapshots = {},
        showVersionSnapshotsButton = false,
        isTodayHighlighted = false
    )
}

@Composable
private fun HomeDailyInsightsRow(
    entryCount: Int,
    totalWords: Int,
    totalChars: Int,
    readingTimeMinutes: Int,
    versionCount: Int,
    onOpenVersionSnapshots: () -> Unit,
    showVersionSnapshotsButton: Boolean,
    isTodayHighlighted: Boolean = false
) {
    val stats = buildList {
        add("Entries" to entryCount.toString())
        add("Words" to totalWords.toString())
        add("Read" to "${readingTimeMinutes}m")
        if (showVersionSnapshotsButton && versionCount > 0) {
            add("Vers" to versionCount.toString())
        }
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (isTodayHighlighted) {
            Color.White.copy(alpha = 0.05f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.06f)
        },
        border = BorderStroke(
            1.dp,
            if (isTodayHighlighted) {
                Color.White.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f)
            }
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stats.forEachIndexed { index, (label, value) ->
                val statModifier =
                    Modifier
                        .weight(1f)
                        .let {
                            if (label == "Vers" && showVersionSnapshotsButton && versionCount > 0) {
                                it.clickable(onClick = onOpenVersionSnapshots)
                            } else {
                                it
                            }
                        }
                        .padding(vertical = 2.dp)
                Column(
                    modifier = statModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = statLabel(label).uppercase(),
                        style = MaterialTheme.typography.metaSmallTextStyle().copy(fontSize = 10.sp),
                        color = if (isTodayHighlighted) {
                            Color.White.copy(alpha = 0.78f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isTodayHighlighted) {
                            Color.White.copy(alpha = 0.96f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (index != stats.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(
                                if (isTodayHighlighted) {
                                    Color.White.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun statLabel(label: String): String =
    when (label) {
        "Entries" -> stringResource(R.string.home_stat_entries)
        "Words" -> stringResource(R.string.home_stat_words)
        "Chars" -> stringResource(R.string.home_stat_chars)
        "Read" -> stringResource(R.string.home_stat_read)
        "Vers" -> stringResource(R.string.home_stat_versions)
        else -> label
    }

@Composable
private fun HomeDateNavigator(
    selectedDate: LocalDate,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    swipeToNavigateDatesEnabled: Boolean,
    onEditDayLabel: () -> Unit,
    dayLabel: String,
    starredLabels: Map<LocalDate, String>,
    onOpenVersionSnapshots: () -> Unit,
    showVersionSnapshotsButton: Boolean,
    versionSnapshotsCount: Int,
    entryCount: Int,
    totalWords: Int,
    totalChars: Int,
    dayHeaderMode: DayHeaderMode,
    showDayHeaderStats: Boolean,
    dayFormatter: DateTimeFormatter,
    weekdayFormatter: DateTimeFormatter,
    monthYearFormatter: DateTimeFormatter
) {
    val effectiveHeader = com.mj.yaja.ui.theme.effectiveDayHeaderMode(dayHeaderMode, LocalSmallDisplay.current)
    if (effectiveHeader != DayHeaderMode.FULL) {
        // Hidden removes the decorative card and strip; retain essential date navigation.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousDate) {
                Icon(Icons.Rounded.ChevronLeft, stringResource(R.string.cd_previous))
            }
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(selectedDate.format(DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)),
                    style = MaterialTheme.typography.titleSmall)
                if (effectiveHeader == DayHeaderMode.COMPACT && dayLabel.isNotBlank()) {
                    Text(dayLabel, Modifier.clickable(onClick = onEditDayLabel),
                        style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (selectedDate != LocalDate.now()) {
                IconButton(onClick = { onSelectDate(LocalDate.now()) }) {
                    Icon(Icons.Rounded.Today, stringResource(R.string.dashboard_goto_today))
                }
            }
            IconButton(onClick = onNextDate) {
                Icon(Icons.Rounded.ChevronRight, stringResource(R.string.cd_next))
            }
        }
        return
    }
    val motionPreference = LocalAnimationPreference.current
    val today = remember { LocalDate.now() }
    val dateStripAnchor = remember { today.minusDays(3650) }
    val dateStripCount = 7301
    val coroutineScope = rememberCoroutineScope()
    val selectedDateIndex =
        remember(selectedDate, dateStripAnchor) {
            ChronoUnit.DAYS.between(dateStripAnchor, selectedDate).toInt().coerceIn(0, dateStripCount - 1)
        }
    // Start at the selected day rather than scrolling there from ten years back.
    val dateStripState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedDateIndex - 3).coerceIn(0, dateStripCount - 7)
    )
    suspend fun centerDate(index: Int) {
        val targetIndex = (index - 3).coerceIn(0, dateStripCount - 7)
        if (motionPreference == AnimationPreference.OFF) {
            dateStripState.scrollToItem(targetIndex)
        } else {
            dateStripState.animateScrollToItem(targetIndex)
        }
    }
    LaunchedEffect(selectedDate) { centerDate(selectedDateIndex) }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 6.dp)
    ) {
        val currentDensity = LocalDensity.current
        val cappedDensity = remember(currentDensity) {
            Density(
                density = currentDensity.density,
                fontScale = currentDensity.fontScale.coerceAtMost(1.1f)
            )
        }
        CompositionLocalProvider(LocalDensity provides cappedDensity) {
            val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer()
        val compact = maxWidth < 360.dp
        val dateBlockWidth = if (compact) 68.dp else 80.dp
        val horizontalGap = if (compact) 8.dp else 12.dp
        val headerPaddingHorizontal = if (compact) 12.dp else 16.dp
        val headerPaddingVertical = if (compact) 7.dp else 8.dp
        val heroChipHeight = 40.dp
        val dateCellSpacing = 6.dp
        val dateCellWidth = (maxWidth - (dateCellSpacing * 6)) / 7
        val isTodaySelected = selectedDate == today
        val heroContainerColor =
            if (isTodaySelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    .compositeOver(MaterialTheme.colorScheme.background)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        val useLightTodayForeground = isTodaySelected && heroContainerColor.luminance() < 0.42f
        val heroBorderColor =
            if (isTodaySelected) {
                if (useLightTodayForeground) {
                    Color.White.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                }
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.14f)
            }
        val heroPrimaryText =
            if (useLightTodayForeground) {
                Color.White.copy(alpha = 0.96f)
            } else if (isTodaySelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        val heroSecondaryText =
            if (useLightTodayForeground) {
                Color.White.copy(alpha = 0.72f)
            } else if (isTodaySelected) {
                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
            }
        val dateText = selectedDate.format(dayFormatter)
        val baseDateStyle =
            if (compact) {
                MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold)
            }
        val dateFontSize = remember(dateText, compact, dateBlockWidth, density) {
            fitDateFontSize(
                textMeasurer = textMeasurer,
                text = dateText,
                baseStyle = baseDateStyle,
                maxWidthPx = with(density) { (dateBlockWidth - 6.dp).roundToPx() },
                minFontSizeSp = if (compact) 24f else 28f,
                maxFontSizeSp = if (compact) 58f else 68f
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            var totalDrag by remember { mutableStateOf(0f) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (swipeToNavigateDatesEnabled) {
                            Modifier.pointerInput(selectedDate, swipeToNavigateDatesEnabled) {
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDrag = 0f },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDrag += dragAmount
                                    },
                                    onDragEnd = {
                                        if (totalDrag < -50f) {
                                            onNextDate()
                                        } else if (totalDrag > 50f) {
                                            onPreviousDate()
                                        }
                                        totalDrag = 0f
                                    },
                                    onDragCancel = {
                                        totalDrag = 0f
                                    }
                                )
                            }
                        } else {
                            Modifier
                        }
                    ),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = heroContainerColor,
                    border = BorderStroke(
                        width = 1.dp,
                        color = heroBorderColor
                    ),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = motionPreference.itemSpring(
                                    stiffness = Spring.StiffnessMediumLow,
                                    visibilityThreshold = IntSize.VisibilityThreshold
                                )
                            )
                            .padding(
                                horizontal = headerPaddingHorizontal,
                                vertical = headerPaddingVertical
                            )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(min = dateBlockWidth)
                                    .padding(top = 2.dp, bottom = 2.dp, end = 2.dp)
                                    .heightIn(min = if (compact) 86.dp else 92.dp),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = if (showDayHeaderStats) {
                                    Arrangement.SpaceBetween
                                } else {
                                    Arrangement.Center
                                }
                            ) {
                                Text(
                                    text = dateText,
                                    style = baseDateStyle.copy(fontSize = dateFontSize),
                                    color = heroPrimaryText,
                                    textAlign = TextAlign.Start,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showDayHeaderStats) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = selectedDate.format(weekdayFormatter),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = heroPrimaryText.copy(alpha = 0.96f),
                                            textAlign = TextAlign.Start,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = selectedDate.format(monthYearFormatter).uppercase(),
                                            style = MaterialTheme.typography.metaSmallTextStyle().copy(fontSize = 10.sp),
                                            color = heroSecondaryText,
                                            textAlign = TextAlign.Start,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(horizontalGap))
                            Box(modifier = Modifier.weight(1f)) {
                                AnimatedContent(
                                    targetState = selectedDate,
                                    transitionSpec = {
                                        if (motionPreference == AnimationPreference.OFF) {
                                            androidx.compose.animation.EnterTransition.None togetherWith
                                                androidx.compose.animation.ExitTransition.None
                                        } else {
                                            val goingForward = targetState > initialState
                                            (androidx.compose.animation.slideInHorizontally(
                                                tween(durationMillis = motionPreference.scaledDuration(280))
                                            ) {
                                                if (goingForward) it else -it
                                            } + fadeIn(motionPreference.floatTween(200))) togetherWith
                                                (androidx.compose.animation.slideOutHorizontally(
                                                    tween(durationMillis = motionPreference.scaledDuration(280))
                                                ) {
                                                    if (goingForward) -it else it
                                                } + fadeOut(motionPreference.floatTween(160)))
                                        }
                                    },
                                    contentAlignment = Alignment.CenterStart,
                                    label = "DateHeaderCrossfade"
                                ) { date ->
                                    // Local variables derived from local 'date' to prevent animation flickering/snapping
                                    val localDayLabel = starredLabels[date] ?: ""
                                    val localIsTodaySelected = date == today
                                    val localUseLightTodayForeground = localIsTodaySelected
                                    val localHeroPrimaryText =
                                        if (localUseLightTodayForeground) {
                                            Color.White.copy(alpha = 0.96f)
                                        } else if (localIsTodaySelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    val localHeroSecondaryText =
                                        if (localUseLightTodayForeground) {
                                            Color.White.copy(alpha = 0.72f)
                                        } else if (localIsTodaySelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                                        }
                                    val localReadingTimeMinutes = estimateReadingTimeMinutes(totalWords)

                                    val labelTextStyle =
                                        MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    val labelTextWidth =
                                        with(density) {
                                            textMeasurer
                                                .measure(
                                                    text = localDayLabel.ifBlank { stringResource(R.string.home_add_label_chip) },
                                                    style = labelTextStyle,
                                                    maxLines = 1
                                                )
                                                .size
                                                .width
                                                .toDp()
                                        }
                                    val labelWidth =
                                        (labelTextWidth + if (localDayLabel.isNotEmpty()) 64.dp else 54.dp)
                                            .coerceIn(
                                                if (compact) 92.dp else 100.dp,
                                                if (compact) 260.dp else 360.dp
                                            )

                                    if (showDayHeaderStats) {
                                        Column(
                                            modifier = Modifier.pointerInput(Unit) {
                                                detectTapGestures(onLongPress = { onEditDayLabel() })
                                            },
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (localDayLabel.isNotEmpty()) {
                                                 Surface(
                                                     modifier = Modifier
                                                         .height(heroChipHeight)
                                                         .width(labelWidth),
                                                     shape = RoundedCornerShape(16.dp),
                                                     color = if (localIsTodaySelected) {
                                                         if (localUseLightTodayForeground) Color.White.copy(alpha = 0.08f)
                                                         else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                     } else {
                                                         MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f)
                                                     },
                                                     border = BorderStroke(
                                                         1.dp,
                                                         if (localIsTodaySelected) {
                                                             if (localUseLightTodayForeground) Color.White.copy(alpha = 0.18f)
                                                             else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
                                                         } else {
                                                             MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)
                                                         }
                                                     ),
                                                     tonalElevation = 0.dp,
                                                     shadowElevation = 0.dp
                                                 ) {
                                                     Row(
                                                         modifier = Modifier
                                                             .fillMaxSize()
                                                             .padding(horizontal = 16.dp),
                                                         verticalAlignment = Alignment.CenterVertically,
                                                         horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                     ) {
                                                         Icon(
                                                             imageVector = Icons.Rounded.EditCalendar,
                                                             contentDescription = null,
                                                             modifier = Modifier.size(18.dp),
                                                             tint = if (localIsTodaySelected) {
                                                                 localHeroPrimaryText
                                                             } else {
                                                                 MaterialTheme.colorScheme.primary
                                                             }
                                                         )
                                                         Text(
                                                             text = localDayLabel,
                                                             style = labelTextStyle,
                                                             color = if (localIsTodaySelected) {
                                                                 localHeroPrimaryText
                                                             } else {
                                                                 MaterialTheme.colorScheme.onTertiaryContainer
                                                             },
                                                             fontWeight = FontWeight.SemiBold,
                                                             maxLines = 1,
                                                             softWrap = false,
                                                             overflow = TextOverflow.Ellipsis
                                                         )
                                                     }
                                                 }
                                            } else {
                                                AssistChip(
                                                    onClick = onEditDayLabel,
                                                    label = {
                                                        Text(
                                                            text = stringResource(R.string.home_add_label_chip),
                                                            style = MaterialTheme.typography.metaSmallTextStyle(),
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.EditCalendar,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    },
                                                    colors = AssistChipDefaults.assistChipColors(
                                                        containerColor = if (localIsTodaySelected) {
                                                            if (localUseLightTodayForeground) Color.White.copy(alpha = 0.08f)
                                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                                        },
                                                        labelColor = if (localIsTodaySelected) {
                                                            localHeroPrimaryText
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        },
                                                        leadingIconContentColor = if (localIsTodaySelected) {
                                                            localHeroPrimaryText
                                                        } else {
                                                            MaterialTheme.colorScheme.primary
                                                        }
                                                    ),
                                                    border = AssistChipDefaults.assistChipBorder(
                                                        enabled = true,
                                                        borderColor = if (localIsTodaySelected) {
                                                            if (localUseLightTodayForeground) Color.White.copy(alpha = 0.18f)
                                                            else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
                                                        } else {
                                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                        }
                                                    ),
                                                    modifier = Modifier.height(heroChipHeight)
                                                )
                                            }
                                            HomeDailyInsightsRow(
                                                entryCount = entryCount,
                                                totalWords = totalWords,
                                                totalChars = totalChars,
                                                readingTimeMinutes = localReadingTimeMinutes,
                                                versionCount = versionSnapshotsCount,
                                                onOpenVersionSnapshots = onOpenVersionSnapshots,
                                                showVersionSnapshotsButton = showVersionSnapshotsButton,
                                                isTodayHighlighted = localUseLightTodayForeground
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .pointerInput(Unit) {
                                                    detectTapGestures(onLongPress = { onEditDayLabel() })
                                                }
                                                .heightIn(min = if (compact) 86.dp else 92.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = date.format(weekdayFormatter),
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = localHeroPrimaryText,
                                                textAlign = TextAlign.Start,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = date.format(monthYearFormatter).uppercase(),
                                                style = MaterialTheme.typography.metaSmallTextStyle().copy(fontSize = 11.sp),
                                                color = localHeroSecondaryText,
                                                textAlign = TextAlign.Start,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            if (localDayLabel.isNotEmpty()) {
                                                Surface(
                                                    modifier = Modifier
                                                        .height(heroChipHeight)
                                                        .width(labelWidth),
                                                    shape = RoundedCornerShape(16.dp),
                                                     color = if (localIsTodaySelected) {
                                                         if (localUseLightTodayForeground) Color.White.copy(alpha = 0.08f)
                                                         else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                     } else {
                                                         MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f)
                                                     },
                                                     border = BorderStroke(
                                                         1.dp,
                                                         if (localIsTodaySelected) {
                                                             if (localUseLightTodayForeground) Color.White.copy(alpha = 0.18f)
                                                             else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
                                                         } else {
                                                             MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)
                                                         }
                                                     ),
                                                    tonalElevation = 0.dp,
                                                    shadowElevation = 0.dp
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 16.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.EditCalendar,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp),
                                                            tint = if (localIsTodaySelected) localHeroPrimaryText else MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(
                                                            text = localDayLabel,
                                                            style = labelTextStyle,
                                                            color = if (localIsTodaySelected) localHeroPrimaryText else MaterialTheme.colorScheme.onTertiaryContainer,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                     }
                                                 }
                                            } else {
                                                AssistChip(
                                                    onClick = onEditDayLabel,
                                                    label = {
                                                        Text(
                                                            text = stringResource(R.string.home_add_label_chip),
                                                            style = MaterialTheme.typography.metaSmallTextStyle(),
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.EditCalendar,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    },
                                                    colors = AssistChipDefaults.assistChipColors(
                                                        containerColor = if (localIsTodaySelected) {
                                                            if (localUseLightTodayForeground) Color.White.copy(alpha = 0.08f)
                                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                                        },
                                                        labelColor = if (localIsTodaySelected) localHeroPrimaryText else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        leadingIconContentColor = if (localIsTodaySelected) localHeroPrimaryText else MaterialTheme.colorScheme.primary
                                                    ),
                                                    border = AssistChipDefaults.assistChipBorder(
                                                        enabled = true,
                                                        borderColor = if (localIsTodaySelected) {
                                                            if (localUseLightTodayForeground) Color.White.copy(alpha = 0.18f)
                                                            else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
                                                        } else {
                                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                        }
                                                    ),
                                                    modifier = Modifier.height(heroChipHeight)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LazyRow(
                state = dateStripState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dateCellSpacing),
                contentPadding = PaddingValues(horizontal = 0.dp),
                userScrollEnabled = true
            ) {
                items(
                    count = dateStripCount,
                    key = { index -> index }
                ) { index ->
                    val date = dateStripAnchor.plusDays(index.toLong())
                    val isSelected = date == selectedDate
                    val isToday = date == today
                    val hasLabel = starredLabels[date]?.isNotBlank() == true
                    val targetContainerColor =
                        when {
                            isSelected && isToday -> MaterialTheme.colorScheme.primary
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                            hasLabel -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f)
                        }
                    val targetContentColor =
                        when {
                            isSelected && isToday -> MaterialTheme.colorScheme.onPrimary
                            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                            isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                            hasLabel -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    val targetBorderColor =
                        when {
                            isSelected -> Color.Transparent
                            isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            hasLabel -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.08f)
                        }
                    val containerColor by animateColorAsState(
                        targetValue = targetContainerColor,
                        animationSpec = tween(durationMillis = motionPreference.scaledDuration(220)),
                        label = "date_chip_container"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = targetContentColor,
                        animationSpec = tween(durationMillis = motionPreference.scaledDuration(220)),
                        label = "date_chip_content"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = targetBorderColor,
                        animationSpec = tween(durationMillis = motionPreference.scaledDuration(220)),
                        label = "date_chip_border"
                    )
                    val chipScale by animateFloatAsState(
                        targetValue = when {
                            isSelected -> 1.08f
                            isToday -> 1.03f
                            hasLabel -> 1.01f
                            else -> 0.96f
                        },
                        animationSpec = motionPreference.floatSpring(
                            dampingRatio = 0.82f,
                            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                        ),
                        label = "date_chip_scale"
                    )

                    Surface(
                        onClick = {
                            // Picking another day scrolls through the effect above.
                            if (isSelected) coroutineScope.launch { centerDate(index) }
                            onSelectDate(date)
                        },
                        modifier = Modifier
                            .width(dateCellWidth)
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                                translationY = if (isSelected) -2f else 0f
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = containerColor,
                        border = BorderStroke(
                            1.dp,
                            borderColor
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = date.dayOfWeek.name.take(1),
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.82f)
                            )
                            Text(
                                text = date.format(dayFormatter),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun DateNavButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    val motionPreference = LocalAnimationPreference.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = motionPreference.floatSpring(
            dampingRatio = 0.5f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
        ),
        label = "date_nav_scale"
    )
    val iconSize = size / 2

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
        shape = CircleShape,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        interactionSource = interactionSource,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun SearchResultsContent(
    searchResults: List<com.mj.yaja.data.SearchResult>,
    onResultClicked: (LocalDate) -> Unit,
    hideTextModeEnabled: Boolean
) {
    val motionPreference = LocalAnimationPreference.current
    Column {
        Text(
            text = pluralStringResource(R.plurals.home_matches_found_count, searchResults.size, searchResults.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = WindowInsets.navigationBars.asPaddingValues()
        ) {
            itemsIndexed(
                items = searchResults,
                key = { _, it -> "${it.date}_${it.entryPreview.hashCode()}" }
            ) { index, result ->
                AppStaggeredEntrance(
                    visible = true,
                    index = index,
                    modifier = Modifier.animateItem(
                        fadeInSpec = motionPreference.itemSpring(stiffness = Spring.StiffnessLow),
                        fadeOutSpec = motionPreference.itemSpring(stiffness = Spring.StiffnessLow),
                        placementSpec = motionPreference.itemSpring(
                            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
                            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                        )
                    )
                ) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .clickable { onResultClicked(result.date) },
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            val resultFormatter = remember { DateTimeFormatter.ofPattern("dd-MMM-yyyy") }
                            Text(
                                text = result.date.format(resultFormatter),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            if (hideTextModeEnabled) {
                                Text(
                                    text = stringResource(R.string.home_hidden_result_preview),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                val resultPreview = if (result.isLabelMatch) {
                                    stringResource(R.string.timeline_label_prefix, result.entryPreview)
                                } else {
                                    result.entryPreview
                                }
                                Text(
                                    text = MarkdownUtils.parseMarkdown(resultPreview),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun KeywordFilterResultsContent(
    keywordFilteredEntries: List<Pair<LocalDate, List<KeywordMatch>>>,
    onDateLinkClick: (LocalDate) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = WindowInsets.navigationBars.asPaddingValues()
    ) {
        if (keywordFilteredEntries.isEmpty()) {
            item("empty-filter") {
                Text(
                    text = stringResource(R.string.home_no_keyword_matches),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        } else {
            items(keywordFilteredEntries, key = { it.first.toString() }) { (date, matches) ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable { onDateLinkClick(date) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        matches.take(3).forEach { match ->
                            Text(
                                text = "• ${match.snippet.ifBlank { match.matchedText }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun EmptyEntriesState(
    selectedDate: LocalDate,
    dayLabel: String,
    onIconClick: () -> Unit
) {
    val motionPreference = LocalAnimationPreference.current
    val iconScale: State<Float> = if (motionPreference == AnimationPreference.OFF) {
        remember { mutableStateOf(1f) }
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "EmptyBreathing")
        infiniteTransition.animateFloat(
            initialValue = 0.97f,
            targetValue = if (motionPreference == AnimationPreference.REDUCED) 1.02f else 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 1100 else 1500,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "IconScale"
        )
    }

    AppStaggeredEntrance(
        visible = true,
        index = 0,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 108.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 48.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(100.dp)
                        .clickable(onClick = onIconClick)
                        .graphicsLayer {
                            scaleX = iconScale.value
                            scaleY = iconScale.value
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                selectedDate.isAfter(LocalDate.now()) -> Icons.Rounded.EditCalendar
                                selectedDate.isBefore(LocalDate.now()) -> Icons.Rounded.HistoryEdu
                                else -> Icons.Rounded.AutoStories
                            },
                            contentDescription = stringResource(R.string.home_cd_empty_status_icon),
                            modifier = Modifier.size(52.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = when {
                        selectedDate.isAfter(LocalDate.now()) -> stringResource(R.string.home_empty_future)
                        selectedDate.isBefore(LocalDate.now()) -> stringResource(R.string.home_empty_past)
                        else -> stringResource(R.string.home_empty_today)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun HomeTodayFab(
    selectedDate: LocalDate,
    drawerOpen: Boolean,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionPreference = LocalAnimationPreference.current
    val todayFabInteraction = remember { MutableInteractionSource() }
    val showTodayFab = selectedDate != LocalDate.now()
    val todayFabOffset by animateFloatAsState(
        targetValue = if (showTodayFab) 0f else 88f,
        animationSpec = if (motionPreference == AnimationPreference.OFF) {
            tween(0)
        } else {
            motionPreference.floatSpring(
                dampingRatio = if (motionPreference == AnimationPreference.REDUCED) 0.92f else 0.58f,
                stiffness = if (motionPreference == AnimationPreference.REDUCED) 760f else 420f
            )
        },
        label = "today_fab_offset"
    )
    val todayFabAlpha by animateFloatAsState(
        targetValue = if (showTodayFab) 1f else 0f,
        animationSpec = if (motionPreference == AnimationPreference.OFF) {
            tween(0)
        } else {
            tween(
                durationMillis = if (motionPreference == AnimationPreference.REDUCED) 120 else 180,
                easing = FastOutSlowInEasing
            )
        },
        label = "today_fab_alpha"
    )
    val todayFabScale by animateFloatAsState(
        targetValue = if (showTodayFab) 1f else 0.56f,
        animationSpec = if (motionPreference == AnimationPreference.OFF) {
            tween(0)
        } else {
            motionPreference.floatSpring(
                dampingRatio = if (motionPreference == AnimationPreference.REDUCED) 0.82f else 0.46f,
                stiffness = if (motionPreference == AnimationPreference.REDUCED) 620f else 360f
            )
        },
        label = "today_fab_scale"
    )
    val todayFabRotation by animateFloatAsState(
        targetValue = if (showTodayFab) 0f else 28f,
        animationSpec = if (motionPreference == AnimationPreference.OFF) {
            tween(0)
        } else {
            motionPreference.floatSpring(
                dampingRatio = if (motionPreference == AnimationPreference.REDUCED) 0.9f else 0.62f,
                stiffness = if (motionPreference == AnimationPreference.REDUCED) 680f else 430f
            )
        },
        label = "today_fab_rotation"
    )

    val todayFabFading by remember { derivedStateOf { todayFabAlpha > 0.01f } }
    if (showTodayFab || todayFabFading) {
        FloatingActionButton(
            onClick = {
                if (!drawerOpen) onJumpToToday()
            },
            interactionSource = todayFabInteraction,
            modifier = modifier
                .offset(y = (-88).dp)
                .size(64.dp)
                .expressiveFabMotion(todayFabInteraction)
                .graphicsLayer {
                    translationY = todayFabOffset
                    alpha = todayFabAlpha
                    scaleX = todayFabScale
                    scaleY = todayFabScale
                    rotationZ = todayFabRotation
                },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(Icons.Rounded.Today, contentDescription = stringResource(R.string.addentry_cd_jump_to_today))
        }
    }
}

@Composable
fun HomeFabCluster(
    selectedDate: LocalDate,
    drawerOpen: Boolean,
    allowFutureEntries: Boolean,
    onJumpToToday: () -> Unit,
    onConfirmAddEntry: () -> Unit,
    onFutureDateAttempt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionPreference = LocalAnimationPreference.current
    var fabEntryRotation by remember { mutableStateOf(0f) }
    val animatedEntryRotation by animateFloatAsState(
        targetValue = fabEntryRotation,
        animationSpec = motionPreference.floatTween(500),
        label = "fab_entry_rotation"
    )
    LaunchedEffect(Unit) { fabEntryRotation = 360f }

    var fabPressed by remember { mutableStateOf(false) }
    LaunchedEffect(fabPressed) {
        if (fabPressed) {
            delay(motionPreference.scaledDelay(380).toLong())
            onConfirmAddEntry()
            fabPressed = false
        }
    }

    val fabClusterTransition = updateTransition(targetState = drawerOpen, label = "fab_cluster_transition")
    val fabClusterScale by fabClusterTransition.animateFloat(
        transitionSpec = {
            if (motionPreference == AnimationPreference.OFF) {
                tween(0)
            } else if (targetState) {
                keyframes {
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 220 else 360
                    1f at 0
                    0.5f at ((durationMillis * 0.68f).toInt())
                    0.14f at durationMillis
                }
            } else {
                keyframes {
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 200 else 320
                    0.14f at 0
                    0.58f at ((durationMillis * 0.55f).toInt())
                    1f at durationMillis
                }
            }
        },
        label = "fab_cluster_scale"
    ) { isOpen ->
        if (isOpen) 0.14f else 1f
    }
    val fabClusterAlpha by fabClusterTransition.animateFloat(
        transitionSpec = {
            if (motionPreference == AnimationPreference.OFF) {
                tween(0)
            } else if (targetState) {
                keyframes {
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 220 else 360
                    1f at 0
                    1f at ((durationMillis * 0.72f).toInt())
                    0f at durationMillis
                }
            } else {
                keyframes {
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 200 else 320
                    0f at 0
                    0.8f at ((durationMillis * 0.45f).toInt())
                    1f at durationMillis
                }
            }
        },
        label = "fab_cluster_alpha"
    ) { isOpen ->
        if (isOpen) 0f else 1f
    }
    val fabClusterRotation by fabClusterTransition.animateFloat(
        transitionSpec = {
            if (motionPreference == AnimationPreference.OFF) {
                tween(0)
            } else if (targetState) {
                tween(
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 220 else 360,
                    easing = FastOutSlowInEasing
                )
            } else {
                tween(
                    durationMillis = if (motionPreference == AnimationPreference.REDUCED) 200 else 320,
                    easing = FastOutSlowInEasing
                )
            }
        },
        label = "fab_cluster_rotation"
    ) { isOpen ->
        if (isOpen) -540f else 0f
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = fabClusterScale
                scaleY = fabClusterScale
                alpha = fabClusterAlpha
                rotationZ = fabClusterRotation
                transformOrigin = TransformOrigin.Center
            }
    ) {
        val addFabInteraction = remember { MutableInteractionSource() }
        if (!LocalSmallDisplay.current) {
            HomeTodayFab(selectedDate, drawerOpen, onJumpToToday, Modifier.align(Alignment.BottomEnd))
        }

        AnimatedVisibility(
            visible = !selectedDate.isAfter(LocalDate.now()) || allowFutureEntries,
            enter = motionPreference.enterOrNone(
                scaleIn(
                    motionPreference.floatSpring(
                        dampingRatio = 0.6f,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                    )
                ) + fadeIn(motionPreference.floatTween(180))
            ),
            exit = motionPreference.exitOrNone(
                scaleOut(
                    motionPreference.floatSpring(
                        dampingRatio = 0.85f,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                    )
                ) + fadeOut(motionPreference.floatTween(120))
            )
        ) {
            FloatingActionButton(
                onClick = {
                    if (!drawerOpen && !fabPressed) {
                        if (selectedDate.isAfter(LocalDate.now())) onFutureDateAttempt()
                        else fabPressed = true
                    }
                },
                interactionSource = addFabInteraction,
                modifier = Modifier.align(Alignment.BottomEnd)
                    .size(64.dp)
                    .expressiveFabMotion(addFabInteraction),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                AnimatedContent(
                    targetState = fabPressed,
                    transitionSpec = {
                        if (motionPreference == AnimationPreference.OFF) {
                            androidx.compose.animation.EnterTransition.None togetherWith
                                androidx.compose.animation.ExitTransition.None
                        } else {
                            (scaleIn(
                                motionPreference.floatSpring(
                                    dampingRatio = 0.5f,
                                    stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                                )
                            ) + fadeIn(motionPreference.floatTween(180))) togetherWith
                                (scaleOut(
                                    motionPreference.floatSpring(
                                        dampingRatio = 0.85f,
                                        stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                                    )
                                ) + fadeOut(motionPreference.floatTween(120)))
                        }
                    },
                    contentAlignment = Alignment.Center,
                    label = "FabIconMorph"
                ) { isPressed ->
                    if (isPressed) {
                        Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.home_cd_saving))
                    } else {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.home_cd_add_entry),
                            modifier = Modifier.graphicsLayer {
                                rotationZ = animatedEntryRotation
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteSelectedEntriesPill(
    selectedEntryCount: Int,
    onDeleteSelectedEntries: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionPreference = LocalAnimationPreference.current
    AnimatedVisibility(
        visible = selectedEntryCount > 0,
        enter = motionPreference.enterOrNone(
            slideInVertically(
                animationSpec = tween(
                    durationMillis = motionPreference.scaledDuration(260),
                    easing = FastOutSlowInEasing
                )
            ) { it + 80 } +
                fadeIn(motionPreference.floatTween(170)) +
                scaleIn(
                    animationSpec = motionPreference.floatSpring(
                        dampingRatio = 0.56f,
                        stiffness = 380f
                    ),
                    initialScale = 0.82f
                )
        ),
        exit = motionPreference.exitOrNone(
            slideOutVertically(
                animationSpec = tween(
                    durationMillis = motionPreference.scaledDuration(180),
                    easing = FastOutSlowInEasing
                )
            ) { it + 56 } +
                fadeOut(motionPreference.floatTween(120)) +
                scaleOut(
                    animationSpec = motionPreference.floatSpring(
                        dampingRatio = 0.88f,
                        stiffness = 520f
                    ),
                    targetScale = 0.88f
                )
        ),
        modifier = modifier
    ) {
        Surface(
            onClick = {
                onDeleteSelectedEntries()
            },
            modifier = Modifier.heightIn(min = 64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = stringResource(R.string.home_delete_selected_format, selectedEntryCount),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun FutureDateDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_future_date_title)) },
        text = {
            Text(
                stringResource(
                    R.string.home_future_date_message_format,
                    selectedDate.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"))
                )
            )
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_yes)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_no)) } }
    )
}

@Composable
fun CacheAnomalyDialog(
    onDismiss: () -> Unit,
    onRefresh: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_cache_issue_title)) },
        text = {
            Text(stringResource(R.string.home_cache_issue_message))
        },
        confirmButton = { TextButton(onClick = onRefresh) { Text(stringResource(R.string.home_refresh_button)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.home_ignore_button)) } }
    )
}

private fun fitDateFontSize(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    baseStyle: TextStyle,
    maxWidthPx: Int,
    minFontSizeSp: Float,
    maxFontSizeSp: Float
) =
    generateSequence(maxFontSizeSp) { current ->
        (current - 1f).takeIf { it >= minFontSizeSp }
    }.firstOrNull { candidate ->
        val result =
            textMeasurer.measure(
                text = text,
                style = baseStyle.copy(fontSize = candidate.sp),
                maxLines = 1,
                softWrap = false,
                constraints = Constraints(maxWidth = maxWidthPx)
            )
        result.size.width <= maxWidthPx
    }?.sp ?: minFontSizeSp.sp
