package com.diariojaque.feature.media

import androidx.compose.runtime.Composable
import com.diariojaque.R
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.SketchScreen

/** Área Séries. Lista real chega na US7; até lá, estado vazio real (sem dados fictícios). */
@Composable
fun MediaScreen() {
    SketchScreen(title = "Séries") {
        item { NightEmptyState("Nenhuma história guardada ainda.", R.drawable.empty_media) }
    }
}
