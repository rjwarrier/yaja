package com.mj.yaja.data

/** The full header preserves the existing counts preference. */
enum class DayHeaderMode {
    FULL,
    COMPACT,
    HIDDEN;

    companion object {
        fun fromStored(value: String?): DayHeaderMode = entries.firstOrNull { it.name == value } ?: FULL
    }
}
