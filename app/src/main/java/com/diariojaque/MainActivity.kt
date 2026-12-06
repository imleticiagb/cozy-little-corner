package com.diariojaque

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.datastore.AppSettings
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as DiarioJaqueApp).container
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(AppSettings())
            SketchbookTheme(themeMode = settings.themeMode) {
                PaperSurface(Modifier.fillMaxSize()) { AppNavHost() }
            }
        }
    }
}
