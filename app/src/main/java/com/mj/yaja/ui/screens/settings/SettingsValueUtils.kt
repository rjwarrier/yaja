package com.mj.yaja.ui.screens

import kotlin.math.roundToInt

/** Use a double-precision grid so integer steps do not save as 11.999999 instead of 12. */
internal fun snapSettingsSliderValue(value: Float, range: ClosedFloatingPointRange<Float>, steps: Int): Float {
    val clamped = value.coerceIn(range)
    if (steps <= 0 || range.start == range.endInclusive) return clamped
    val start = range.start.toDouble()
    val span = range.endInclusive.toDouble() - start
    val intervals = steps + 1
    val index = ((clamped.toDouble() - start) / span * intervals).roundToInt()
    return (start + span / intervals * index).toFloat().coerceIn(range)
}
