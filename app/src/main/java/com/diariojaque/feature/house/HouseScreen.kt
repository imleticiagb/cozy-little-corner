package com.diariojaque.feature.house

import androidx.compose.runtime.Composable
import com.diariojaque.R
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.SketchScreen

/** Área Casinha. Cenário e cuidados chegam na US5; até lá, estado vazio real. */
@Composable
fun HouseScreen() {
    SketchScreen(title = "Casinha") {
        item { NightEmptyState("A Casinha está se arrumando.", R.drawable.empty_diary) }
    }
}
