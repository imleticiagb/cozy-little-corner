package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture

/**
 * Menu suspenso sem Material: um botão de papel com o texto atual e uma seta; ao tocar abre,
 * logo abaixo, a lista de [options]. Toque fora ou "voltar" fecha. Com [selected] a opção
 * escolhida ganha marca de visto (escolha de valor); sem ele funciona como menu de ações.
 */
@Composable
fun <T> SketchDropdown(
    text: String,
    options: List<T>,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    selected: ((T) -> Boolean)? = null,
    /** Lido pelo TalkBack antes do texto, ex.: "Filtros". */
    label: String? = null,
    /** Mantém o menu aberto depois de escolher (filtros que se combinam). */
    keepOpen: Boolean = false,
) {
    val palette = SketchTheme.palette
    var open by remember { mutableStateOf(false) }
    var anchorHeight by remember { mutableIntStateOf(0) }
    Box(modifier.onSizeChanged { anchorHeight = it.height }) {
        Row(
            Modifier
                .defaultMinSize(minWidth = SketchTheme.sizes.dropdownMinWidth, minHeight = SketchTheme.sizes.touchTarget)
                .clip(SketchTheme.shapes.field12)
                .background(palette.surface)
                .clickable(role = Role.DropdownList, onClickLabel = "abrir opções") { open = true }
                .semantics {
                    if (label != null) contentDescription = "$label: $text"
                    stateDescription = if (open) "aberto" else "fechado"
                }
                .padding(start = SketchTheme.spacing.x2, end = SketchTheme.spacing.x1),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SketchText(text, style = SketchTheme.typography.label13, modifier = Modifier.weight(1f, fill = false).padding(end = SketchTheme.spacing.x1))
            SketchIcon(R.drawable.ic_chevron_down, contentDescription = null, tint = palette.iconPrimary)
        }
        if (open) {
            Popup(
                offset = IntOffset(0, anchorHeight),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    Modifier
                        .width(IntrinsicSize.Max)
                        .clip(SketchTheme.shapes.field12)
                        .background(palette.surface)
                        .paperGrainTexture(palette.grainAlpha)
                        .border(SketchTheme.sizes.border, palette.borderDecorative, SketchTheme.shapes.field12)
                        .padding(vertical = SketchTheme.spacing.half),
                ) {
                    options.forEach { option ->
                        val isSelected = selected?.invoke(option) == true
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = SketchTheme.sizes.touchTarget)
                                .clickable(role = if (selected != null) Role.RadioButton else Role.Button) {
                                    if (!keepOpen) open = false
                                    onSelect(option)
                                }
                                .semantics { if (selected != null) stateDescription = if (isSelected) "selecionado" else "não selecionado" }
                                .padding(horizontal = SketchTheme.spacing.x2),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
                        ) {
                            if (selected != null) {
                                Box(Modifier.width(SketchTheme.sizes.icon)) {
                                    if (isSelected) SketchIcon(R.drawable.ic_check, contentDescription = null, tint = palette.iconPrimary)
                                }
                            }
                            SketchText(labelOf(option), style = SketchTheme.typography.body16)
                        }
                    }
                }
            }
        }
    }
}
