package com.diariojaque.core.theme.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import com.diariojaque.R
import com.diariojaque.core.theme.PencilPath
import com.diariojaque.core.theme.SketchTheme

/**
 * Caixa de seleção desenhada a lápis. O estado aparece pela forma (marca de visto) e é
 * anunciado em texto, nunca só por cor.
 */
@Composable
fun SketchCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    seed: Int = label.hashCode(),
    enabled: Boolean = true,
    /** Risca o texto quando marcado, como um to-do feito. */
    strikeWhenChecked: Boolean = false,
    /** Estado anunciado ao TalkBack (marcado, desmarcado); ex.: "ligado"/"desligado" para serviços. */
    stateLabels: Pair<String, String> = "concluído" to "pendente",
) {
    val palette = SketchTheme.palette
    val stroke = SketchTheme.sizes.pencilStroke
    val struck = strikeWhenChecked && checked
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = SketchTheme.sizes.touchTarget)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { stateDescription = if (checked) stateLabels.first else stateLabels.second },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2),
    ) {
        Canvas(Modifier.size(SketchTheme.sizes.icon)) {
            val box = PencilPath.roundRect(Size(size.width, size.height), size.width * 0.2f, seed, stroke.toPx() * 0.4f)
            drawPath(box, palette.boundaryIndicator, style = Stroke(stroke.toPx()))
            if (checked) {
                val mark = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.55f)
                    quadraticTo(size.width * 0.35f, size.height * 0.68f, size.width * 0.42f, size.height * 0.8f)
                    quadraticTo(size.width * 0.6f, size.height * 0.45f, size.width * 0.86f, size.height * 0.18f)
                }
                drawPath(mark, palette.iconPrimary, style = Stroke(stroke.toPx() * 1.4f, cap = StrokeCap.Round))
            }
        }
        SketchText(
            label,
            style = if (struck) SketchTheme.typography.body16.copy(textDecoration = TextDecoration.LineThrough) else SketchTheme.typography.body16,
            color = if (struck) palette.textSecondary else palette.textPrimary,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/**
 * Etiqueta de filtro: selecionada ganha fundo blush e marca de visto. Raio 12 dp, nunca pílula.
 */
@Composable
fun FilterTag(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SketchTheme.palette
    val background = if (selected) palette.selected else palette.surface
    val content = if (selected) palette.onSelected else palette.textPrimary
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = SketchTheme.sizes.touchTarget, minHeight = SketchTheme.sizes.touchTarget)
            .clip(SketchTheme.shapes.field12)
            .background(background)
            .selectable(selected = selected, role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = SketchTheme.spacing.x2),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
            if (selected) SketchIcon(R.drawable.ic_check, contentDescription = null, tint = content)
            SketchText(text, style = SketchTheme.typography.label13, color = content)
        }
    }
}

/**
 * Abas só de texto, todas numa linha e do mesmo tamanho. A selecionada ganha uma bordinha de
 * 1 dp e texto em negrito: o estado aparece pela forma, não só por cor.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> SketchTabRow(
    tabs: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SketchTheme.palette
    // Uma linha, espalhada na largura; com fonte grande, quebra para a linha de baixo.
    FlowRow(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            Box(
                Modifier
                    .defaultMinSize(minWidth = SketchTheme.sizes.touchTarget, minHeight = SketchTheme.sizes.touchTarget)
                    .clip(SketchTheme.shapes.field12)
                    .then(if (isSelected) Modifier.border(SketchTheme.sizes.border, palette.boundaryIndicator, SketchTheme.shapes.field12) else Modifier)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(horizontal = SketchTheme.spacing.x1),
                contentAlignment = Alignment.Center,
            ) {
                SketchText(
                    labelOf(tab),
                    style = SketchTheme.typography.label13.copy(fontWeight = if (isSelected) FontWeight.Bold else null),
                    color = if (isSelected) palette.textPrimary else palette.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Linha de lápis sob um elemento selecionado (barra inferior, abas). */
internal fun pencilUnderline(width: Float, y: Float, seed: Int, amplitude: Float): Path = Path().apply {
    val steps = 24
    moveTo(0f, y + PencilPath.noise(0f, seed) * amplitude)
    for (i in 1..steps) {
        val x = width * i / steps
        lineTo(x, y + PencilPath.noise(i * 0.5f, seed) * amplitude)
    }
}
