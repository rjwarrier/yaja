package com.mj.yaja.ui.screens

import com.mj.yaja.data.DayHeaderMode
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mj.yaja.R
import com.mj.yaja.data.AnimationPreference
import com.mj.yaja.data.CalendarDensityPreference
import com.mj.yaja.data.DateKeywordEntry
import com.mj.yaja.data.DateOrderPreference
import com.mj.yaja.data.DefaultScreenPreference
import com.mj.yaja.data.EntryStyle
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.enterOrNone
import com.mj.yaja.ui.design.exitOrNone
import com.mj.yaja.ui.design.floatTween
import com.mj.yaja.ui.design.tweenSpec
import java.time.DayOfWeek
import kotlin.math.roundToInt

@Composable
fun JournalExperienceSection(
    renderCheckboxesAsText: Boolean,
    onRenderCheckboxesAsTextChange: (Boolean) -> Unit,
    dayHeaderMode: DayHeaderMode,
    onDayHeaderModeChange: (DayHeaderMode) -> Unit,
    showDayHeaderStats: Boolean,
    onShowDayHeaderStatsChange: (Boolean) -> Unit,
    carryForwardTodosEnabled: Boolean,
    onCarryForwardTodosEnabledChange: (Boolean) -> Unit,
    entryStyle: EntryStyle,
    onEntryStyleSelected: (EntryStyle) -> Unit,
    defaultScreenPreference: DefaultScreenPreference,
    onDefaultScreenPreferenceChange: (DefaultScreenPreference) -> Unit,
    calendarDensityPreference: CalendarDensityPreference,
    onCalendarDensityPreferenceChange: (CalendarDensityPreference) -> Unit,
    showTimestamps: Boolean,
    onShowTimestampsChange: (Boolean) -> Unit,
    allowFutureEntries: Boolean,
    onAllowFutureEntriesChange: (Boolean) -> Unit,
    isPreviewLimitEnabled: Boolean,
    onIsPreviewLimitEnabledChange: (Boolean) -> Unit,
    previewLimitLength: Int,
    onPreviewLimitLengthChange: (Int) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val smallDisplay = com.mj.yaja.ui.theme.LocalSmallDisplay.current
    val effectiveHeaderMode = com.mj.yaja.ui.theme.effectiveDayHeaderMode(dayHeaderMode, smallDisplay)

    SettingsGroupHeading(stringResource(R.string.settings_group_entry_appearance))
    SettingsConnectedGroup {
        PreferenceChoiceRow(
            title = R.string.settings_journal_entry_style_title,
            subtitle = R.string.settings_journal_entry_style_subtitle,
            options = remember {
                listOf(
                    R.string.settings_journal_entry_style_cards to EntryStyle.CARDS,
                    R.string.settings_journal_entry_style_flat to EntryStyle.FLAT
                )
            },
            selected = entryStyle,
            onSelected = onEntryStyleSelected,

        )

    }
    SettingsGroupHeading(stringResource(R.string.settings_group_home_calendar))
    SettingsConnectedGroup {
        PreferenceChoiceRow(
            title = R.string.settings_default_screen_title,
            subtitle = R.string.settings_default_screen_subtitle,
            options = remember {
                listOf(
                    R.string.settings_default_screen_home to DefaultScreenPreference.HOME,
                    R.string.settings_default_screen_today to DefaultScreenPreference.TODAY
                )
            },
            selected = defaultScreenPreference,
            onSelected = onDefaultScreenPreferenceChange,

        )

        PreferenceChoiceRow(
            title = R.string.settings_calendar_density_title,
            subtitle = R.string.settings_calendar_density_subtitle,
            options = remember {
                listOf(
                    R.string.settings_calendar_density_comfortable to CalendarDensityPreference.COMFORTABLE,
                    R.string.settings_calendar_density_compact to CalendarDensityPreference.COMPACT,
                    R.string.settings_calendar_density_dense to CalendarDensityPreference.DENSE
                )
            },
            selected = calendarDensityPreference,
            onSelected = onCalendarDensityPreferenceChange,

        )

    }
    SettingsGroupHeading(stringResource(R.string.settings_group_entries))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_journal_render_checkboxes_title),
            subtitle = stringResource(R.string.settings_journal_render_checkboxes_subtitle),
            checked = renderCheckboxesAsText,
            onCheckedChange = onRenderCheckboxesAsTextChange
        )

        PreferenceChoiceRow(
            title = R.string.settings_day_header_mode,
            subtitle = R.string.settings_day_header_mode_subtitle,
            options = remember {
                listOf(
                    R.string.settings_journal_animations_full to DayHeaderMode.FULL,
                    R.string.settings_calendar_density_compact to DayHeaderMode.COMPACT,
                    R.string.day_header_hidden to DayHeaderMode.HIDDEN
                )
            },
            selected = effectiveHeaderMode,
            onSelected = onDayHeaderModeChange,

            enabled = { it != DayHeaderMode.FULL || !smallDisplay }
        )

        if (effectiveHeaderMode == DayHeaderMode.FULL) {
            PreferencesSwitchRow(
                title = stringResource(R.string.settings_journal_day_header_counts_title),
                subtitle = stringResource(R.string.settings_journal_day_header_counts_subtitle),
                checked = showDayHeaderStats,
                onCheckedChange = onShowDayHeaderStatsChange
            )
        }

        PreferencesSwitchRow(
            title = stringResource(R.string.settings_journal_show_timestamps_title),
            subtitle = stringResource(R.string.settings_journal_show_timestamps_subtitle),
            checked = showTimestamps,
            onCheckedChange = onShowTimestampsChange
        )

    }
    SettingsGroupHeading(stringResource(R.string.settings_group_writing))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_journal_allow_future_title),
            subtitle = stringResource(R.string.settings_journal_allow_future_subtitle),
            checked = allowFutureEntries,
            onCheckedChange = onAllowFutureEntriesChange
        )

        PreferencesSwitchRow(
            title = stringResource(R.string.settings_journal_carry_forward_title),
            subtitle = stringResource(R.string.settings_journal_carry_forward_subtitle),
            checked = carryForwardTodosEnabled,
            onCheckedChange = onCarryForwardTodosEnabledChange
        )

        PreferencesSwitchRow(
            title = stringResource(R.string.settings_journal_truncate_title),
            subtitle = stringResource(R.string.settings_journal_truncate_subtitle),
            checked = isPreviewLimitEnabled,
            onCheckedChange = onIsPreviewLimitEnabledChange
        )

        val preference = LocalAnimationPreference.current
        AnimatedVisibility(
            visible = isPreviewLimitEnabled,
            enter = preference.enterOrNone(
                fadeIn(preference.floatTween(150)) + expandVertically(preference.tweenSpec(200))
            ),
            exit = preference.exitOrNone(
                fadeOut(preference.floatTween(100)) + shrinkVertically(preference.tweenSpec(180))
            )
        ) {
            SettingsSliderRow(
                title = stringResource(R.string.settings_journal_char_limit_title),
                summary = stringResource(R.string.settings_journal_char_limit_subtitle),
                value = previewLimitLength.toFloat(), range = 50f..200f, steps = 14,
                onSave = { onPreviewLimitLengthChange(it.roundToInt()) },
                format = { context.getString(R.string.settings_journal_char_count, it.roundToInt()) }
            )
        }

    }
    Spacer(modifier = Modifier.size(32.dp))
}

@Composable
fun JournalExperienceEntrySection(onNavigateToJournalExperience: () -> Unit) {
    SettingsDestinationEntry(
        icon = Icons.Rounded.Settings,
        title = stringResource(R.string.settings_section_journal_experience),
        subtitle = stringResource(R.string.settings_journal_experience_subtitle),
        onClick = onNavigateToJournalExperience
    )
}

@Composable
fun ReviewAndInsightsSection(
    entryReviewEnabled: Boolean,
    onEntryReviewEnabledChange: (Boolean) -> Unit,
    keywordHighlightingEnabled: Boolean,
    onKeywordHighlightingEnabledChange: (Boolean) -> Unit,
    fuzzyThreshold: Float,
    onFuzzyThresholdChange: (Float) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    SettingsGroupHeading(stringResource(R.string.settings_review_post_save))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_review_post_write_title),
            subtitle = stringResource(R.string.settings_review_post_write_subtitle),
            checked = entryReviewEnabled, onCheckedChange = onEntryReviewEnabledChange
        )
    }
    SettingsGroupHeading(stringResource(R.string.settings_review_people_places))
    SettingsConnectedGroup {
        PreferencesSwitchRow(
            title = stringResource(R.string.settings_review_highlighting_title),
            subtitle = stringResource(R.string.settings_review_highlighting_subtitle),
            checked = keywordHighlightingEnabled, onCheckedChange = onKeywordHighlightingEnabledChange
        )
        if (keywordHighlightingEnabled) SettingsSliderRow(
            title = stringResource(R.string.settings_review_match_sensitivity_title),
            summary = stringResource(R.string.settings_review_match_sensitivity_subtitle),
            value = fuzzyThreshold, range = 0.70f..1f, steps = 5,
            onSave = onFuzzyThresholdChange,
            format = { context.getString(R.string.settings_review_match_sensitivity_percent, (it * 100).roundToInt()) }
        )
    }

    Spacer(modifier = Modifier.size(32.dp))
}

@Composable
internal fun LanguageRegionSection(
    firstDayOfWeek: DayOfWeek,
    onFirstDayOfWeekChange: (DayOfWeek) -> Unit,
    dateOrderPreference: DateOrderPreference,
    onDateOrderChange: (DateOrderPreference) -> Unit,
    customDateKeywords: List<DateKeywordEntry>,
    onSetCustomDateKeywords: (List<DateKeywordEntry>) -> Unit
) {
    var showAddKeywordDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var showKeywordsListDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    SettingsGroupHeading(stringResource(R.string.settings_group_dates_calendar))
    SettingsConnectedGroup {
        PreferenceChoiceRow(
            title = R.string.settings_journal_first_day_title,
            subtitle = R.string.settings_journal_first_day_subtitle,
            options = remember {
                listOf(
                    R.string.settings_journal_day_sun to DayOfWeek.SUNDAY,
                    R.string.settings_journal_day_mon to DayOfWeek.MONDAY
                )
            },
            selected = firstDayOfWeek,
            onSelected = onFirstDayOfWeekChange,

        )

        PreferenceChoiceRow(
            title = R.string.settings_journal_date_order_title,
            subtitle = R.string.settings_journal_date_order_subtitle,
            options = remember {
                listOf(
                    R.string.settings_journal_date_order_auto to DateOrderPreference.AUTO,
                    R.string.settings_journal_date_order_dmy to DateOrderPreference.DMY,
                    R.string.settings_journal_date_order_mdy to DateOrderPreference.MDY
                )
            },
            selected = dateOrderPreference,
            onSelected = onDateOrderChange,

        )

        SettingsActionRow(
            title = stringResource(R.string.settings_journal_date_keywords_title),
            summary = stringResource(R.string.settings_journal_date_keywords_subtitle),
            onClick = { if (customDateKeywords.isEmpty()) showAddKeywordDialog = true else showKeywordsListDialog = true }
        )
        if (customDateKeywords.isNotEmpty()) SettingsActionRow(
            title = stringResource(R.string.settings_journal_add_keyword_cd),
            onClick = { showAddKeywordDialog = true }
        )

    }

    if (showKeywordsListDialog) {
        ViewKeywordsDialog(
            keywords = customDateKeywords,
            onDismiss = { showKeywordsListDialog = false },
            onRemove = { index ->
                onSetCustomDateKeywords(customDateKeywords.toMutableList().also {
                    it.removeAt(index)
                })
            }
        )
    }

    if (showAddKeywordDialog) {
        AddDateKeywordDialog(
            onDismiss = { showAddKeywordDialog = false },
            onAdd = { keyword, meaning ->
                onSetCustomDateKeywords(customDateKeywords + DateKeywordEntry(keyword, meaning))
                showAddKeywordDialog = false
            }
        )
    }

    Spacer(Modifier.height(32.dp))
}

@Composable
internal fun MotionSettingsSection(
    animationPreference: AnimationPreference,
    onAnimationPreferenceChange: (AnimationPreference) -> Unit
) {
    SettingsGroupHeading(stringResource(R.string.settings_journal_motion))
    SettingsConnectedGroup {
        PreferenceChoiceRow(
            title = R.string.settings_journal_animations_title,
            subtitle = R.string.settings_journal_animations_subtitle,
            options = remember {
                listOf(
                    R.string.settings_journal_animations_full to AnimationPreference.FULL,
                    R.string.settings_journal_animations_reduced to AnimationPreference.REDUCED,
                    R.string.settings_journal_animations_off to AnimationPreference.OFF
                )
            },
            selected = animationPreference,
            onSelected = onAnimationPreferenceChange,

        )
    }
}
