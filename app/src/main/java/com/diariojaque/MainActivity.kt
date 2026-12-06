package com.diariojaque

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.datastore.AppSettings
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.navigation.AppNavHost

class MainActivity : ComponentActivity() {

    /** Registro aberto pela notificação: diariojaque://diary/entry/{id}. */
    private val deepLinkEntry = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) deepLinkEntry.value = entryIdFrom(intent)
        val container = (application as DiarioJaqueApp).container
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(AppSettings())
            val entry by deepLinkEntry
            SketchbookTheme(themeMode = settings.themeMode) {
                PaperSurface(Modifier.fillMaxSize()) {
                    AppNavHost(deepLinkEntryId = entry, onDeepLinkHandled = { deepLinkEntry.value = null })
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        entryIdFrom(intent)?.let { deepLinkEntry.value = it }
    }

    private fun entryIdFrom(intent: Intent?): Long? {
        val data = intent?.data ?: return null
        if (data.scheme != "diariojaque" || data.host != "diary") return null
        return data.lastPathSegment?.toLongOrNull()
    }
}
