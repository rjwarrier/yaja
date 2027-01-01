package com.mj.yaja.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.mj.yaja.R

/** How far ahead "upcoming" reaches. Shared by the dashboard and Todos so their counts agree. */
internal const val UPCOMING_HORIZON_DAYS = 10L

/** WCAG AA for body-size text. */
private const val MIN_TEXT_CONTRAST = 4.5f

/** Greetings that imply nothing has been written yet; skipped once today has an entry. */
private val UNWRITTEN_DAY_GREETINGS = setOf(
        R.string.dashboard_greeting_morning_alt,
        R.string.dashboard_greeting_morning_alt2,
        R.string.dashboard_greeting_morning_alt3,
        R.string.dashboard_greeting_morning_alt5,
        R.string.dashboard_greeting_morning_alt7,
        R.string.dashboard_greeting_morning_alt8,
        R.string.dashboard_greeting_morning_alt13,
        R.string.dashboard_greeting_morning_alt14,
        R.string.dashboard_greeting_morning_alt15
)

internal fun greetingsFor(pool: IntArray, hasTodayEntry: Boolean): List<Int> =
        if (hasTodayEntry) pool.filterNot { it in UNWRITTEN_DAY_GREETINGS } else pool.toList()

internal fun contrastRatio(a: Color, b: Color): Float {
        val first = a.luminance()
        val second = b.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

/**
 * The first of [preferred] that reads clearly on [background]. A mid-tone fill can defeat every
 * theme colour, but black or white always clears 4.5:1, so one of those is the fallback.
 */
internal fun readableOn(background: Color, preferred: List<Color>): Color =
        preferred.firstOrNull { contrastRatio(it, background) >= MIN_TEXT_CONTRAST }
                ?: listOf(Color.Black, Color.White).maxBy { contrastRatio(it, background) }
