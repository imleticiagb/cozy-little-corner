package com.diariojaque.core.theme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.diariojaque.core.theme.SketchTheme

/**
 * Pedido de consentimento antes do primeiro envio a um serviço online (spec 003 FR-200, US4):
 * diz o que sai, para onde e por quê. Sem coral; nada é enviado antes de "Permitir".
 * [extra] recebe campos adicionais (ex.: um campo de texto).
 */
@Composable
fun ConsentCard(
    title: String,
    explanation: String,
    onAllow: () -> Unit,
    onManualOnly: () -> Unit,
    modifier: Modifier = Modifier,
    allowLabel: String = "Permitir",
    manualLabel: String = "Só cadastro manual",
    allowEnabled: Boolean = true,
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    PencilStrokeCard(modifier.fillMaxWidth(), seed = title.hashCode()) {
        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            SketchText(title, style = SketchTheme.typography.title25)
            SketchText(explanation)
            extra()
            IrregularMossButton(allowLabel, onClick = onAllow, modifier = Modifier.fillMaxWidth(), enabled = allowEnabled)
            QuietTextButton(manualLabel, onClick = onManualOnly, modifier = Modifier.fillMaxWidth())
        }
    }
}
