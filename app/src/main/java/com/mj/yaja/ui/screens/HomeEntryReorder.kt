package com.mj.yaja.ui.screens

/** Keys exclude non-entry rows and distinguish entries with identical text. */
internal fun moveHomeEntry(items: List<HomeEntryListItem>, fromKey: Any, toKey: Any): List<HomeEntryListItem> {
    val from = items.indexOfFirst { it.id == fromKey }
    val to = items.indexOfFirst { it.id == toKey }
    if (from < 0 || to < 0 || from == to) return items
    return items.toMutableList().apply { add(to, removeAt(from)) }
}
