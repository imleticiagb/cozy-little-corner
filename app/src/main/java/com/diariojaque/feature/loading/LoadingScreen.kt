package com.diariojaque.feature.loading

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.ReferenceDrawing
import com.diariojaque.core.theme.components.SketchText
import kotlinx.coroutines.delay

/** Nome do app como aparece na tela (igual a `app_name`). */
private const val APP_NAME = "cozy little corner"

/** Quanto tempo a tela de carregamento fica antes de abrir o app. */
const val LOADING_VISIBLE_MS = 1_800L

/**
 * Tela de carregamento ao abrir o app: um dos quatro desenhos da autora, com borda esfumada,
 * e o nome do app embaixo. Some sozinha depois de [LOADING_VISIBLE_MS]; um toque pula.
 */
@Composable
fun LoadingScreen(drawing: Reference, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) {
        delay(LOADING_VISIBLE_MS)
        onFinished()
    }
    PaperSurface(
        modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFinished)
            .semantics { contentDescription = "Abrindo o $APP_NAME. Toque para pular." },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = SketchTheme.spacing.x6),
            verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x3, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ReferenceDrawing(drawing, Modifier.fillMaxWidth().aspectRatio(1f))
            SketchText(APP_NAME, style = SketchTheme.typography.display31)
        }
    }
}
