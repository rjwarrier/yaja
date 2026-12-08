package com.mj.yaja.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp

/** Draw each direct child as a connected row, including dynamically visible controls.
 * Zero-height children (hidden animations and old separators) do not affect corners.
 */
@Composable
internal fun SettingsConnectedGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val color = MaterialTheme.colorScheme.surfaceContainerLow
    var bounds by remember { mutableStateOf(emptyList<Rect>()) }
    Layout(content = content, modifier = modifier.fillMaxWidth().drawBehind {
        bounds.forEachIndexed { index, rect ->
            val top = CornerRadius(if (index == 0) 20.dp.toPx() else 3.dp.toPx())
            val bottom = CornerRadius(if (index == bounds.lastIndex) 20.dp.toPx() else 3.dp.toPx())
            drawPath(Path().apply { addRoundRect(RoundRect(rect, top, top, bottom, bottom)) }, color)
        }
    }) { measurables, constraints ->
        val children = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val gap = 2.dp.roundToPx()
        var y = 0
        val rows = children.filter { it.height > 0 }
        bounds = rows.map { child ->
            Rect(0f, y.toFloat(), constraints.maxWidth.toFloat(), (y + child.height).toFloat()).also {
                y += child.height + gap
            }
        }
        val height = (y - if (rows.isEmpty()) 0 else gap).coerceAtLeast(0)
        layout(constraints.maxWidth, height) {
            var top = 0
            children.forEach { child ->
                child.placeRelative(0, top)
                if (child.height > 0) top += child.height + gap
            }
        }
    }
}

@Composable
internal fun SettingsGroupHeading(title: String) {
    Text(title, style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.settingsSearchAnchor(title).padding(start = 6.dp, top = 24.dp, bottom = 10.dp))
}
