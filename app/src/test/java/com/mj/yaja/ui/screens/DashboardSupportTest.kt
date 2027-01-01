package com.mj.yaja.ui.screens

import androidx.compose.ui.graphics.Color
import com.mj.yaja.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardSupportTest {
    @Test
    fun everyGreyFillGetsReadableText() {
        for (level in 0..255) {
            val fill = Color(level, level, level)
            assertTrue("grey $level", contrastRatio(readableOn(fill, listOf(Color.Gray)), fill) >= 4.5f)
        }
    }

    @Test
    fun themeColourIsKeptWhenItReads() {
        assertEquals(Color.Yellow, readableOn(Color.Black, listOf(Color.Yellow, Color.White)))
    }

    @Test
    fun blankPageGreetingsAreOnlyForUnwrittenDays() {
        val pool = intArrayOf(
            R.string.dashboard_greeting_morning,
            R.string.dashboard_greeting_morning_alt7,
            R.string.dashboard_greeting_morning_alt14
        )
        assertEquals(listOf(R.string.dashboard_greeting_morning), greetingsFor(pool, hasTodayEntry = true))
        assertEquals(pool.toList(), greetingsFor(pool, hasTodayEntry = false))
    }
}
