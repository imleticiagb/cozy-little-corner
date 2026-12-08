package com.diariojaque

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.datastore.AppSettings
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.time.LocalDayPhase
import com.diariojaque.feature.loading.LoadingScreen
import com.diariojaque.navigation.AppNavHost
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** Registro aberto pela notificação: diariojaque://diary/entry/{id}. */
    private val deepLinkEntry = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) deepLinkEntry.value = entryIdFrom(intent)
        // Tela de carregamento só ao abrir do zero; quem veio por notificação vai direto ao registro.
        val showLoading = savedInstanceState == null && deepLinkEntry.value == null
        val container = (application as DiarioJaqueApp).container
        setContent {
            // Nulo até ler as preferências: o destino inicial (boas-vindas ou Início) depende delas.
            val loaded by container.settings.settings.collectAsStateWithLifecycle(null)
            val settings = loaded ?: AppSettings()
            val startWithWelcome = remember(loaded != null) { loaded?.welcomeSeen == false }
            val scope = rememberCoroutineScope()
            val entry by deepLinkEntry
            var loading by rememberSaveable { mutableStateOf(showLoading) }
            val drawing = rememberSaveable { Reference.entries.random() }
            val phase by container.dayPhase.phase.collectAsStateWithLifecycle(container.dayPhase.current())
            SketchbookTheme(themeMode = settings.themeMode) {
                CompositionLocalProvider(LocalDayPhase provides phase) {
                    PaperSurface(Modifier.fillMaxSize()) {
                        if (loaded != null) {
                            AppNavHost(
                                deepLinkEntryId = entry,
                                onDeepLinkHandled = { deepLinkEntry.value = null },
                                startWithWelcome = startWithWelcome,
                                onWelcomeDone = { scope.launch { container.settings.markWelcomeSeen() } },
                            )
                        }
                        AnimatedVisibility(visible = loading, enter = EnterTransition.None, exit = fadeOut(tween(400))) {
                            LoadingScreen(drawing, onFinished = { loading = false })
                        }
                    }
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
