package com.mj.yaja.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsValueUtilsTest {
    @Test fun integerStepsDoNotLoseOneWhenConvertedToInt() {
        assertEquals(12, snapSettingsSliderValue(11.999999f, 1f..30f, 28).toInt())
        assertEquals(150f, snapSettingsSliderValue(150.00002f, 50f..200f, 14), 0f)
    }
    @Test fun decimalChoicesStayOnTheSupportedGrid() {
        assertEquals(0.8f, snapSettingsSliderValue(0.79999995f, 0.7f..1f, 5), 0.000001f)
    }
    @Test fun valuesOutsideTheRangeAreClamped() {
        assertEquals(60f, snapSettingsSliderValue(100f, 0f..60f, 59), 0f)
        assertEquals(0f, snapSettingsSliderValue(-1f, 0f..60f, 59), 0f)
    }
    @Test fun continuousSlidersKeepTheirPrecision() {
        assertEquals(123.456f, snapSettingsSliderValue(123.456f, 0f..360f, 0), 0f)
    }
}
