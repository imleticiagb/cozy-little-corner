package com.diariojaque.core.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import coil3.compose.AsyncImage
import com.diariojaque.R
import com.diariojaque.core.theme.PencilPath
import com.diariojaque.core.theme.SketchColors
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture
import kotlin.math.max

/** Máscara radial que esfuma as bordas (vinheta). Só o alfa importa (DstIn). */
fun Modifier.radialVignette(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val radius = max(size.width, size.height) * 0.72f
        drawRect(
            brush = Brush.radialGradient(
                0.55f to SketchColors.Charcoal,
                1f to SketchColors.Charcoal.copy(alpha = 0f),
                center = Offset(size.width / 2, size.height / 2),
                radius = radius,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/** Vinheta mais leve para cenas grandes (Casinha): só as bordas se dissolvem. */
fun Modifier.radialVignetteSoft(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.radialGradient(
                0.78f to SketchColors.Charcoal,
                1f to SketchColors.Charcoal.copy(alpha = 0.15f),
                center = Offset(size.width / 2, size.height / 2),
                radius = max(size.width, size.height) * 0.75f,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/**
 * Imagem com vinheta radial. [model] pode ser arquivo local, URL http/https ou `null`;
 * sem imagem disponível, mostra [fallback] (ilustração em grafite) com a mesma vinheta.
 */
@Composable
fun VignetteImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallback: Painter = painterResource(R.drawable.cover_fallback),
) {
    Box(modifier.radialVignette()) {
        if (model == null) {
            Image(fallback, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = fallback,
                error = fallback,
                fallback = fallback,
            )
        }
    }
}

/**
 * Traço de lápis que circula e preenche em coral (600 ms, uma vez) ao ativar. O coral aparece
 * só durante o traço: em repouso a tela não guarda coral, respeitando "uma cor de emoção por
 * tela" mesmo com vários favoritos. O estado fica na forma do [content] (ex.: coração cheio).
 */
@Composable
fun PencilCircleReveal(
    active: Boolean,
    modifier: Modifier = Modifier,
    seed: Int = 3,
    content: @Composable () -> Unit,
) {
    val palette = SketchTheme.palette
    val motion = SketchTheme.motion
    val progress = remember { Animatable(0f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(active) {
        if (first) {
            first = false
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        if (active && !motion.reduced) {
            progress.animateTo(1f, motion.reveal())
            progress.snapTo(0f)
        }
    }
    val stroke = SketchTheme.sizes.pencilStroke
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(SketchTheme.sizes.touchTarget)) {
            val p = progress.value
            if (p <= 0f) return@Canvas
            val points = PencilPath.circlePoints(center, size.minDimension / 2 - stroke.toPx(), seed, stroke.toPx() * 0.6f)
            drawPath(PencilPath.closedPath(points), palette.accent.copy(alpha = 0.35f * p))
            drawPath(PencilPath.partialPath(points, p), palette.accentStroke, style = Stroke(stroke.toPx(), cap = StrokeCap.Round))
        }
        content()
    }
}

/** Avaliação de 1 a 5 luas crescentes (FR-037). Tocar no valor atual remove a avaliação. */
@Composable
fun MoonRating(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SketchTheme.palette
    Row(
        modifier = modifier
            .selectableGroup()
            .semantics { stateDescription = if (value == null) "sem avaliação" else "avaliação $value de 5" },
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half),
    ) {
        for (moon in 1..5) {
            val filled = value != null && moon <= value
            Box(
                modifier = Modifier
                    .size(SketchTheme.sizes.touchTarget)
                    .clip(SketchTheme.shapes.field12)
                    .selectable(selected = value == moon, role = Role.RadioButton) {
                        onValueChange(if (value == moon) null else moon)
                    }
                    .semantics { contentDescription = "avaliação $moon de 5" },
                contentAlignment = Alignment.Center,
            ) {
                SketchIcon(
                    if (filled) R.drawable.ic_moon_filled else R.drawable.ic_moon,
                    contentDescription = null,
                    tint = if (filled) palette.meterFill else palette.iconPrimary,
                )
            }
        }
    }
}

/** Estado vazio em cena noturna: fundo charcoal, ilustração em moonlight, frase em Caveat. */
@Composable
fun NightEmptyState(
    phrase: String,
    illustration: Int,
    modifier: Modifier = Modifier,
) {
    val palette = SketchTheme.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(SketchTheme.shapes.card16)
            .background(palette.nightBackground)
            .paperGrainTexture(palette.grainAlpha)
            .nightEdge()
            .padding(SketchTheme.spacing.x4)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2),
    ) {
        SketchIllustration(
            illustration,
            contentDescription = null,
            modifier = Modifier.size(SketchTheme.sizes.illustrationSmall),
            tint = palette.nightInk,
        )
        SketchText(phrase, style = SketchTheme.typography.note20, color = palette.nightInk)
    }
}

/** No tema escuro a cena noturna tem a cor do fundo: uma borda de 1 dp a separa da tela. */
@Composable
internal fun Modifier.nightEdge(): Modifier {
    val palette = SketchTheme.palette
    return if (palette.isDark) border(SketchTheme.sizes.border, palette.borderDecorative, SketchTheme.shapes.card16) else this
}
