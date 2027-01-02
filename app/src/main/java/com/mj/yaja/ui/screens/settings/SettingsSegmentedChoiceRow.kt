package com.mj.yaja.ui.screens

import androidx.compose.ui.unit.IntOffset
import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.mj.yaja.ui.design.LocalAnimationPreference
import com.mj.yaja.ui.design.dpSpring

/** Inline, single-choice pills inspired by YATA. Long translations can scroll rather than clip. */
@Composable
internal fun <T> SettingsSegmentedChoiceRow(
    @StringRes title: Int,
    options: List<Pair<Int, T>>,
    selected: T,
    onSelected: (T) -> Unit,
    enabled: (T) -> Boolean = { true },
    labelStyle: @Composable (T) -> TextStyle = { MaterialTheme.typography.labelLarge }
) {
    require(options.isNotEmpty())
    val titleLabel = stringResource(title)
    val labels = options.map { stringResource(it.first) }
    val styles = options.map { labelStyle(it.second) }
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val measurer = rememberTextMeasurer()
    val sizes = remember(labels, styles, density, direction, measurer) {
        labels.mapIndexed { i, label ->
            measurer.measure(AnnotatedString(label), style = styles[i], maxLines = 1, softWrap = false).size
        }
    }
    val minWidth = with(density) { sizes.maxOf { it.width }.toDp() } + 16.dp
    val height = maxOf(48.dp, with(density) { sizes.maxOf { it.height }.toDp() } + 20.dp)
    val scroll = rememberScrollState()
    val index = options.indexOfFirst { it.second == selected }.coerceAtLeast(0)
    val motion = LocalAnimationPreference.current
    val shape = RoundedCornerShape(percent = 50)

    Column(Modifier.fillMaxWidth().settingsSearchAnchor(titleLabel)
        .testTag("settings-segment-row-$title").padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titleLabel, style = MaterialTheme.typography.bodyLarge)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val slot = maxOf((maxWidth - 6.dp) / options.size, minWidth)
            val trackWidth = slot * options.size + 6.dp
            val offset by animateDpAsState(slot * index,
                animationSpec = motion.dpSpring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow),
                label = "settingsSegmentIndicator")
            LaunchedEffect(index, slot, maxWidth, density) {
                withFrameNanos { }
                val start = with(density) { (slot * index).roundToPx() }
                val end = with(density) { (slot * (index + 1) + 6.dp).roundToPx() }
                val viewport = with(density) { maxWidth.roundToPx() }
                when {
                    start < scroll.value -> scroll.scrollTo(start)
                    end > scroll.value + viewport -> scroll.scrollTo(end - viewport)
                }
            }
            Box(Modifier.fillMaxWidth().clip(shape).horizontalScroll(scroll)) {
                Box(Modifier.width(trackWidth).height(height).clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(3.dp)
                    .selectableGroup().testTag("settings-segments-$title")) {
                    Box(Modifier.offset { IntOffset(offset.roundToPx(), 0) }.width(slot).fillMaxHeight()
                        .shadow(1.dp, shape).background(MaterialTheme.colorScheme.surface, shape))
                    Row(Modifier.fillMaxSize()) {
                        options.forEachIndexed { i, (_, value) ->
                            key(value) {
                                val isEnabled = enabled(value)
                                Box(Modifier.width(slot).fillMaxHeight().clip(shape)
                                    .selectable(selected = value == selected, enabled = isEnabled, role = Role.RadioButton,
                                        onClick = { if (isEnabled && value != selected) onSelected(value) })
                                    .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(labels[i], style = styles[i], maxLines = 1,
                                        color = if (!isEnabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                            else if (value == selected) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
