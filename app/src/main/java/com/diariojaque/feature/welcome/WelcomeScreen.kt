package com.diariojaque.feature.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.ReferenceDrawing
import com.diariojaque.core.theme.components.SketchText

/**
 * Boas-vindas no primeiro uso (FR-131): o desenho do rosto élfico, o nome do app e um único
 * botão. Sem saudação genérica e sem ícones decorativos.
 */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    PaperSurface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = SketchTheme.spacing.x6, vertical = SketchTheme.spacing.x4),
            verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x3, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ReferenceDrawing(Reference.Elfo, Modifier.fillMaxWidth().aspectRatio(1f))
            SketchText(
                "cozy little corner",
                style = SketchTheme.typography.display31,
                modifier = Modifier.semantics { heading() },
            )
            IrregularMossButton("Começar", onClick = onStart)
        }
    }
}
