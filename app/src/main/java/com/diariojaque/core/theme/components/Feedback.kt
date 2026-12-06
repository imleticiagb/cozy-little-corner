package com.diariojaque.core.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.diariojaque.core.theme.PencilPath
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture

/** Mensagem curta com "Desfazer" (≥ 5 s, controlado por quem chama) — FR-000c. */
@Composable
fun UndoBar(
    message: String,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Desfazer",
) {
    val palette = SketchTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SketchTheme.shapes.card16)
            .background(palette.nightBackground)
            .paperGrainTexture(palette.grainAlpha)
            .nightEdge()
            .padding(start = SketchTheme.spacing.x2)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SketchText(message, color = palette.nightInk, modifier = Modifier.weight(1f))
        IrregularMossButton(
            text = actionLabel,
            onClick = onUndo,
            modifier = Modifier
                .widthIn(min = SketchTheme.sizes.touchTarget)
                .padding(SketchTheme.spacing.x1),
            seed = 404,
        )
    }
}

/** Indicador 0–100 com o número em texto (não só a barra). */
@Composable
fun SoftMeter(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    seed: Int = label.hashCode(),
) {
    val palette = SketchTheme.palette
    val motion = SketchTheme.motion
    val clamped = value.coerceIn(0, 100)
    val progress = remember { Animatable(clamped / 100f) }
    LaunchedEffect(clamped) { progress.animateTo(clamped / 100f, motion.reveal()) }
    val stroke = SketchTheme.sizes.pencilStroke
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = label
            stateDescription = "$clamped de 100"
            progressBarRangeInfo = ProgressBarRangeInfo(clamped.toFloat(), 0f..100f)
        },
        verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half),
    ) {
        Row(Modifier.fillMaxWidth()) {
            SketchText(label, style = SketchTheme.typography.label13, modifier = Modifier.weight(1f))
            SketchText("$clamped", style = SketchTheme.typography.label13, color = palette.textSecondary)
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(SketchTheme.sizes.meterHeight),
        ) {
            val track = PencilPath.roundRect(Size(size.width, size.height), size.height / 2, seed, stroke.toPx() * 0.3f)
            drawPath(track, palette.meterTrack)
            val filled = Size(size.width * progress.value, size.height)
            if (filled.width > 0f) {
                drawPath(PencilPath.roundRect(filled, size.height / 2, seed + 1, stroke.toPx() * 0.3f), palette.meterFill)
            }
        }
    }
}

/**
 * Mancha de aquarela que se preenche de baixo para cima até [fraction] (cheia acima de 1).
 * Camadas translúcidas de bruise-blue sobre névoa — sem gradiente entre tons não vizinhos.
 */
@Composable
fun WatercolorFill(
    fraction: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
    seed: Int = 7,
) {
    val palette = SketchTheme.palette
    val motion = SketchTheme.motion
    val target = fraction.coerceIn(0f, 1f)
    val level = remember { Animatable(target) }
    LaunchedEffect(target) { level.animateTo(target, motion.reveal()) }
    val stroke = SketchTheme.sizes.pencilStroke
    Canvas(modifier.semantics { this.contentDescription = contentDescription }) {
        val radius = size.minDimension / 2f * 0.92f
        val center = Offset(size.width / 2, size.height / 2)
        val outline = PencilPath.closedPath(PencilPath.circlePoints(center, radius, seed, stroke.toPx()))
        drawPath(outline, palette.surfaceMuted)
        val top = center.y + radius - 2 * radius * level.value
        clipPath(outline) {
            for (layer in 0 until 3) {
                val wobble = PencilPath.circlePoints(
                    Offset(center.x, top + radius * 1.4f + layer * stroke.toPx()),
                    radius * 1.45f,
                    seed + layer * 11,
                    radius * 0.05f,
                )
                drawPath(PencilPath.closedPath(wobble), palette.info.copy(alpha = 0.28f))
            }
        }
        drawPath(outline, palette.pencil, style = Stroke(stroke.toPx(), cap = StrokeCap.Round))
    }
}
