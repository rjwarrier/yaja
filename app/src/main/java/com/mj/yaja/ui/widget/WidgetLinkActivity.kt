package com.mj.yaja.ui.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.mj.yaja.data.SettingsRepository
import kotlinx.coroutines.launch

/** Where yaja://widget/... links enter. With a PIN set, everything goes through the app's lock. */
class WidgetLinkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.dataString
        val link = WidgetLink.parse(uri)
        val hasPin = SettingsRepository.getInstance(applicationContext).isPinEnabled.value
        if (link is WidgetLink.Dialog && !hasPin) {
            lifecycleScope.launch {
                if (!link.open(this@WidgetLinkActivity)) openYaja(WidgetLink.TODOS)
                finish()
            }
        } else {
            openYaja(uri.takeIf { link != null })
            finish()
        }
    }

    private fun openYaja(link: String?) =
        OpenYajaActivity.openYaja(this, date = null, entryIndex = -1, link = link)
}
