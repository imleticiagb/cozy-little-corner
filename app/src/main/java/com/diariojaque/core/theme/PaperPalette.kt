package com.diariojaque.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Papéis de cor por tema (contracts/design-system.md). Cada par texto/fundo usado pelas telas
 * está em [textPairs] e é verificado com contraste ≥ 4,5:1 por teste.
 */
@Immutable
data class PaperPalette(
    val background: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val divider: Color,
    val borderDecorative: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    /** Coral: só ícones, marcas e o acento único da tela; nunca texto. */
    val accent: Color,
    /** Contorno de ícones em coral e texto de destaque (só no tema claro). */
    val accentStroke: Color,
    /** Texto de destaque: coral-deep no claro; moonlight no escuro (FR-009a). */
    val accentText: Color,
    val selected: Color,
    val onSelected: Color,
    /** Bruise-blue: decorativo, sempre acompanhado de ícone ou texto (D1 da análise). */
    val info: Color,
    val glow: Color,
    val primaryButton: Color,
    val onPrimaryButton: Color,
    val disabledButton: Color,
    val onDisabledButton: Color,
    /** Limite de campos e controles: contraste ≥ 3:1 com o fundo. */
    val boundaryIndicator: Color,
    val iconPrimary: Color,
    val meterTrack: Color,
    val meterFill: Color,
    val pencil: Color,
    val scrim: Color,
    /** Cena noturna dos estados vazios: igual nos dois temas. */
    val nightBackground: Color,
    /** Fundo da telinha do aparelho do bichinho (mist no claro; constituição "Tela do bichinho"). */
    val deviceScreen: Color,
    val nightInk: Color,
    val grainAlpha: Float,
    val isDark: Boolean,
) {
    /** Pares texto/fundo permitidos neste tema (verificados em ContrastTest). */
    val textPairs: List<Pair<Color, Color>>
        get() = listOf(
            textPrimary to background, textPrimary to surface, textPrimary to surfaceMuted,
            textSecondary to background, textSecondary to surface,
            accentText to background, onSelected to selected,
            onPrimaryButton to primaryButton, onDisabledButton to disabledButton,
            nightInk to nightBackground,
        )

    /** Pares de elementos gráficos essenciais (ícones, limites): contraste ≥ 3:1. */
    val graphicPairs: List<Pair<Color, Color>>
        get() = listOf(
            iconPrimary to background, iconPrimary to surface, boundaryIndicator to background,
            boundaryIndicator to surfaceMuted, meterFill to background, accentStroke to background,
        )
}

val LightPaperPalette = PaperPalette(
    background = SketchColors.Paper,
    surface = SketchColors.Paper2,
    surfaceMuted = SketchColors.Paper3,
    divider = SketchColors.Paper3,
    borderDecorative = SketchColors.Paper3,
    textPrimary = SketchColors.Charcoal,
    textSecondary = SketchColors.Moss2,
    accent = SketchColors.Coral,
    accentStroke = SketchColors.CoralDeep,
    accentText = SketchColors.CoralDeep,
    selected = SketchColors.Blush,
    onSelected = SketchColors.Charcoal,
    info = SketchColors.BruiseBlue,
    glow = SketchColors.Moonlight,
    primaryButton = SketchColors.Moss,
    onPrimaryButton = SketchColors.Paper,
    disabledButton = SketchColors.Mist2,
    onDisabledButton = SketchColors.Charcoal,
    boundaryIndicator = SketchColors.Moss2,
    iconPrimary = SketchColors.Charcoal,
    meterTrack = SketchColors.Mist2,
    meterFill = SketchColors.Moss2,
    pencil = SketchColors.Graphite,
    scrim = SketchColors.Charcoal.copy(alpha = 0.32f),
    nightBackground = SketchColors.Charcoal,
    deviceScreen = SketchColors.Mist,
    nightInk = SketchColors.Moonlight,
    grainAlpha = 0.04f,
    isDark = false,
)

/** Tema escuro lunar: fundo charcoal, superfícies moss, texto moonlight (FR-009a). */
val DarkPaperPalette = PaperPalette(
    background = SketchColors.Charcoal,
    surface = SketchColors.Moss,
    surfaceMuted = SketchColors.Moss,
    divider = SketchColors.Moss2,
    borderDecorative = SketchColors.Moss2,
    textPrimary = SketchColors.Moonlight,
    textSecondary = SketchColors.Moonlight,
    accent = SketchColors.Coral,
    accentStroke = SketchColors.Coral,
    accentText = SketchColors.Moonlight,
    selected = SketchColors.Blush,
    onSelected = SketchColors.Charcoal,
    info = SketchColors.BruiseBlue,
    glow = SketchColors.Moonlight,
    primaryButton = SketchColors.Moonlight,
    onPrimaryButton = SketchColors.Charcoal,
    disabledButton = SketchColors.Moss2,
    onDisabledButton = SketchColors.Moonlight,
    boundaryIndicator = SketchColors.Stone,
    iconPrimary = SketchColors.Moonlight,
    meterTrack = SketchColors.Moss2,
    meterFill = SketchColors.Moonlight,
    pencil = SketchColors.Stone,
    scrim = SketchColors.Charcoal.copy(alpha = 0.6f),
    nightBackground = SketchColors.Charcoal,
    deviceScreen = SketchColors.Moss,
    nightInk = SketchColors.Moonlight,
    grainAlpha = 0.05f,
    isDark = true,
)

val LocalPaperPalette = staticCompositionLocalOf { LightPaperPalette }
