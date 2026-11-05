package com.mj.yaja.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.mj.yaja.data.DayHeaderMode

val LocalSmallDisplay = staticCompositionLocalOf { false }

internal fun effectiveDayHeaderMode(mode: DayHeaderMode, smallDisplay: Boolean): DayHeaderMode =
    if (smallDisplay && mode == DayHeaderMode.FULL) DayHeaderMode.COMPACT else mode

internal fun stackSettingsChoices(smallDisplay: Boolean, widthDp: Float, fontScale: Float): Boolean =
    smallDisplay && (widthDp < 400f || fontScale > 1.15f)
