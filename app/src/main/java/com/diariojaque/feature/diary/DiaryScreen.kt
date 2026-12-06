package com.diariojaque.feature.diary

import androidx.compose.runtime.Composable
import com.diariojaque.R
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.SketchScreen

/** Área Diário. Lista real chega na US4; até lá, estado vazio real (sem dados fictícios). */
@Composable
fun DiaryScreen() {
    SketchScreen(title = "Diário") {
        item { NightEmptyState("As páginas ainda estão em branco.", R.drawable.empty_diary) }
    }
}
