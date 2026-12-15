package com.diariojaque.core.theme.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.diariojaque.core.theme.SketchTheme

/**
 * Campo de busca online (spec 003; contracts/ui-and-navigation.md): campo do design system e,
 * embaixo, uma frase curta com o estado da busca, anunciada ao TalkBack. [onFocus] é chamado
 * quando o campo ganha foco, para pedir consentimento antes de qualquer envio.
 */
@Composable
fun OnlineSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    status: String?,
    modifier: Modifier = Modifier,
    onFocus: () -> Unit = {},
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
        SketchTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (it.hasFocus) onFocus() },
        )
        if (status != null) {
            SketchText(
                status,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = SketchTheme.palette.textSecondary,
            )
        }
    }
}

/** Linha de resultado de busca: capa pequena com vinheta, título e uma linha de apoio (ano ou artista). */
@Composable
fun SearchResultRow(
    coverModel: Any?,
    title: String,
    supporting: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sizes = SketchTheme.sizes
    val description = listOfNotNull(title, supporting).joinToString(", ")
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = sizes.touchTarget)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick(label = "Escolher") { onClick(); true }
            }
            .padding(vertical = SketchTheme.spacing.half),
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VignetteImage(coverModel, contentDescription = null, modifier = Modifier.size(sizes.resultCoverWidth, sizes.resultCoverHeight))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
            SketchText(title, maxLines = 2)
            if (supporting != null) SketchText(supporting, color = SketchTheme.palette.textSecondary, maxLines = 1)
        }
    }
}
