package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.diariojaque.core.theme.PencilPath
import com.diariojaque.core.theme.SketchColors
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture

/** Fundo de tela: tom de papel do tema + grão (nunca #FFF/#000). */
@Composable
fun PaperSurface(
    modifier: Modifier = Modifier,
    color: Color = SketchTheme.palette.background,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(color)
            .paperGrainTexture(SketchTheme.palette.grainAlpha),
        content = content,
    )
}

/**
 * Cartão de papel: raio 16 dp, sombra quente difusa (0/8/24 dp, charcoal 10%), borda de 1 dp.
 * Com [highlighted], ganha um traço irregular de lápis determinístico pelo [seed].
 */
@Composable
fun PencilStrokeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    seed: Int = 0,
    color: Color = SketchTheme.palette.surface,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = SketchTheme.palette
    val shape = SketchTheme.shapes.card16
    val sizes = SketchTheme.sizes
    Box(
        modifier = modifier
            .dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = sizes.shadowBlur,
                    color = SketchColors.WarmShadow,
                    offset = DpOffset(x = 0.dp, y = sizes.shadowOffsetY),
                ),
            )
            .clip(shape)
            .background(color)
            .paperGrainTexture(palette.grainAlpha)
            .border(sizes.border, palette.borderDecorative, shape)
            .then(if (highlighted) Modifier.pencilOutline(seed) else Modifier)
            .padding(SketchTheme.spacing.x2),
        content = content,
    )
}

/** Linha irregular de lápis em volta do elemento (destaques). */
@Composable
fun Modifier.pencilOutline(seed: Int, color: Color = SketchTheme.palette.pencil): Modifier {
    val stroke = SketchTheme.sizes.pencilStroke
    val radius = SketchTheme.spacing.x2
    val amplitude = SketchTheme.sizes.border
    return this.then(
        remember(seed, color) {
            Modifier.drawBehind {
                val path = PencilPath.roundRect(size, radius.toPx(), seed, amplitude.toPx())
                drawPath(path, color, style = Stroke(width = stroke.toPx()))
            }
        },
    )
}
