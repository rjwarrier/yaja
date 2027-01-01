package com.mj.yaja.ui.widget

import android.content.Context
import android.content.Intent
import com.mj.yaja.bridge.JournalWidgetBridge
import com.mj.yaja.ui.navigation.Route
import com.mj.yaja.ui.screens.QuickCaptureActivity
import com.mj.yaja.ui.screens.QuickTodoActivity

/**
 * A yaja://widget/... link from Nerd Widgets. Any app can open one, so each only shows a screen or
 * a dialog that still asks.
 */
sealed interface WidgetLink {
    data class Screen(val route: String) : WidgetLink

    /** Shown over whatever is open, by an activity that isn't exported. */
    sealed interface Dialog : WidgetLink
    data object NewEntry : Dialog
    data object NewTodo : Dialog
    data class Todo(val id: String) : Dialog

    companion object {
        /** Carries the link through the launcher intent to the running app. */
        const val EXTRA = "extra_widget_link"
        private const val PREFIX = "yaja://widget/"
        private const val TODO_PREFIX = "todo/"
        const val TODOS = "${PREFIX}todos"
        private val todoId = Regex("[A-Za-z0-9_-]{1,64}")

        fun parse(uri: String?): WidgetLink? {
            if (uri == null || !uri.startsWith(PREFIX)) return null
            val path = uri.removePrefix(PREFIX)
            return when (path) {
                "new-entry" -> NewEntry
                "new-todo" -> NewTodo
                "todos" -> Screen(Route.Todos.path)
                "calendar" -> Screen(Route.Calendar.path)
                "statistics" -> Screen(Route.Statistics.path)
                "sharing" -> Screen(Route.PrivacySecurity.path)
                else -> path.takeIf { it.startsWith(TODO_PREFIX) }
                    ?.removePrefix(TODO_PREFIX)
                    ?.takeIf(todoId::matches)
                    ?.let(::Todo)
            }
        }
    }
}

/** Opens the dialog, or returns false when its todo is ticked or gone. */
internal suspend fun WidgetLink.Dialog.open(context: Context): Boolean {
    val intent = when (this) {
        WidgetLink.NewEntry -> Intent(context, QuickCaptureActivity::class.java)
        WidgetLink.NewTodo -> Intent(context, QuickTodoActivity::class.java)
        is WidgetLink.Todo -> {
            val todo = JournalWidgetBridge.findOpenTodo(context, id) ?: return false
            TodoListWidgetProvider.confirmIntent(context, todo)
        }
    }
    // Its own task, as from Yaja's widgets: closing the dialog must not close an open entry.
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    return true
}
