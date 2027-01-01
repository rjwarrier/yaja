package com.mj.yaja.ui.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetLinkTest {
    @Test
    fun everyDeclaredRouteOpensItsDestination() {
        assertEquals(WidgetLink.NewEntry, WidgetLink.parse("yaja://widget/new-entry"))
        assertEquals(WidgetLink.NewTodo, WidgetLink.parse("yaja://widget/new-todo"))
        assertEquals(WidgetLink.Screen("todos"), WidgetLink.parse("yaja://widget/todos"))
        assertEquals(WidgetLink.Screen("calendar"), WidgetLink.parse("yaja://widget/calendar"))
        assertEquals(WidgetLink.Screen("statistics"), WidgetLink.parse("yaja://widget/statistics"))
        assertEquals(WidgetLink.Screen("privacy_security"), WidgetLink.parse("yaja://widget/sharing"))
        assertEquals(WidgetLink.Todo("a1-F_3"), WidgetLink.parse("yaja://widget/todo/a1-F_3"))
    }

    @Test
    fun anythingElseIsIgnored() {
        listOf(
            null, "", "yaja://widget/", "yaja://widget/voice", "yaja://other/todos",
            "https://widget/todos", "yaja://widget/todos?x=1", "yaja://widget/todo/",
            "yaja://widget/todo/a/b", "yaja://widget/todo/" + "a".repeat(65)
        ).forEach { assertNull(it, WidgetLink.parse(it)) }
    }
}
