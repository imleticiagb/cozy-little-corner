package com.diariojaque.core.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.launch
import kotlin.math.max

/** Halo de moonlight ao toque (250 ms ease-in-out), no lugar do ripple do Material. */
class MoonlightHaloIndication(private val color: Color, private val motion: SketchMotion) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        HaloNode(interactionSource, color, motion)

    override fun equals(other: Any?): Boolean =
        other is MoonlightHaloIndication && other.color == color && other.motion.reduced == motion.reduced

    override fun hashCode(): Int = color.hashCode() * 31 + motion.reduced.hashCode()
}

private class HaloNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val motion: SketchMotion,
) : Modifier.Node(), DrawModifierNode {

    private val strength = Animatable(0f)
    private var center = Offset.Unspecified

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        center = interaction.pressPosition
                        launch { strength.animateTo(1f, motion.press()) { invalidateDraw() } }
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel ->
                        launch { strength.animateTo(0f, motion.press()) { invalidateDraw() } }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val value = strength.value
        if (value <= 0f) return
        val origin = if (center.isSpecified) center else this.center
        val radius = max(size.width, size.height)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.55f * value), color.copy(alpha = 0f)),
                center = origin,
                radius = radius,
            ),
        )
    }
}
