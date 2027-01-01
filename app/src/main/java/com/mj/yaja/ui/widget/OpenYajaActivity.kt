package com.mj.yaja.ui.widget

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mj.yaja.MainActivity
import java.time.LocalDate

/**
 * Where widgets and the "Today" shortcut enter the app. They can't name the running screen
 * themselves: it runs under whichever launcher icon alias is enabled, so naming MainActivity stacks
 * a second copy over an open entry, and clearing the task (as shortcuts always do) destroys it.
 */
class OpenYajaActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val date =
            if (intent.action == MainActivity.ACTION_OPEN_TODAY) LocalDate.now().toString()
            else intent.getStringExtra(TodoListWidgetProvider.EXTRA_DATE)
        openYaja(this, date, intent.getIntExtra(TodoListWidgetProvider.EXTRA_ENTRY_INDEX, -1))
        finish()
    }

    companion object {
        /** Brings the open app forward, or starts it, and passes on what to show. */
        fun openYaja(context: Context, date: String?, entryIndex: Int, link: String? = null) {
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
            // Same intent as the launcher icon's, or tapping the icon later would stack a copy.
            launch.setPackage(null)
            launch.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (date != null) {
                launch.putExtra(TodoListWidgetProvider.EXTRA_DATE, date)
                if (entryIndex >= 0) launch.putExtra(TodoListWidgetProvider.EXTRA_ENTRY_INDEX, entryIndex)
            }
            if (link != null) launch.putExtra(WidgetLink.EXTRA, link)
            context.startActivity(launch)
        }
    }
}
