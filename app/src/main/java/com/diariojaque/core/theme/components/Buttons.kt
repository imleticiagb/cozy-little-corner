package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.diariojaque.core.theme.SketchTheme

/**
 * Botão primário em moss: raio 10 dp com contorno irregular, alvo ≥ 48 dp e halo de moonlight
 * ao toque. Nunca em formato pílula.
 */
@Composable
fun IrregularMossButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    seed: Int = text.hashCode(),
    enabled: Boolean = true,
    leadingIcon: Int? = null,
) {
    val palette = SketchTheme.palette
    val shape = remember(seed) { SketchTheme.shapes.button10Irregular(seed) }
    val background = if (enabled) palette.primaryButton else palette.disabledButton
    val content = if (enabled) palette.onPrimaryButton else palette.onDisabledButton
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = SketchTheme.sizes.touchTarget, minHeight = SketchTheme.sizes.touchTarget)
            .clip(shape)
            .background(background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = SketchTheme.spacing.x3, vertical = SketchTheme.spacing.x1 + SketchTheme.spacing.half),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            if (leadingIcon != null) SketchIcon(leadingIcon, contentDescription = null, tint = content)
            SketchText(text, style = SketchTheme.typography.label13, color = content)
        }
    }
}

/** Ação secundária discreta: texto em moss-2 (claro) ou moonlight (escuro), alvo ≥ 48 dp. */
@Composable
fun QuietTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: Int? = null,
) {
    val palette = SketchTheme.palette
    val color = if (enabled) palette.textSecondary else palette.pencil
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = SketchTheme.sizes.touchTarget, minHeight = SketchTheme.sizes.touchTarget)
            .clip(SketchTheme.shapes.field12)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = SketchTheme.spacing.x1),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
            if (leadingIcon != null) SketchIcon(leadingIcon, contentDescription = null, tint = color)
            SketchText(text, style = SketchTheme.typography.label13, color = color)
        }
    }
}

/** Botão só de ícone com alvo de 48 dp e descrição obrigatória para o leitor de tela. */
@Composable
fun SketchIconButton(
    icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = SketchTheme.sizes.touchTarget, minHeight = SketchTheme.sizes.touchTarget)
            .clip(SketchTheme.shapes.field12)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SketchIcon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) SketchTheme.palette.iconPrimary else SketchTheme.palette.pencil,
        )
    }
}
