package com.diariojaque.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Tons tirados de cada desenho de referência: a tela que mostra o desenho fica com as cores
 * dele (Séries com o cabelo coral, Música com o azul-hematoma do elfo, Diário com o grafite das
 * galhadas). Muda fundos, seleção, botão principal, medidores, cartão noturno e a barra de baixo;
 * texto e ícones seguem os do
 * tema. Todos os pares estão em [PaperPalette.textPairs] e passam no ContrastTest.
 */
enum class ScreenMood(val light: MoodTones, val dark: MoodTones) {
    CORAL(
        light = MoodTones(0xFFF8EDE8, 0xFFF3E4DF, 0xFFECDAD5, 0xFFD9B5B2, 0xFFB4484D, 0xFF7E4C4E, 0xFF9A4549, 0xFF6B3E44),
        dark = MoodTones(0xFF3D3335, 0xFF54424A, 0xFF54424A, 0xFFD1B1B0, 0xFFF4F4F0, 0xFFF4F4F0, 0xFFC9A3A6, 0xFF5A3A40),
    ),
    BLUE(
        light = MoodTones(0xFFEEF1F3, 0xFFE4E9EE, 0xFFD9E0E7, 0xFFC2CEDC, 0xFF3F526E, 0xFF4D5B6C, 0xFF56677E, 0xFF33435A),
        dark = MoodTones(0xFF323A45, 0xFF43505F, 0xFF43505F, 0xFFC2CEDC, 0xFFF4F4F0, 0xFFF4F4F0, 0xFFA6B3C2, 0xFF2A3341),
    ),
    GRAPHITE(
        light = MoodTones(0xFFF3F1EC, 0xFFEBE8E2, 0xFFE2DFD8, 0xFFD2CEC6, 0xFF4A4D4A, 0xFF5E615B, 0xFF6A6D66, 0xFF444543),
        dark = MoodTones(0xFF393B3A, 0xFF4B4E4B, 0xFF4B4E4B, 0xFFD2CEC6, 0xFFF4F4F0, 0xFFF4F4F0, 0xFFA6AAAE, 0xFF2E302F),
    ),
}

/** Fundo, cartão, campo, seleção, botão principal, texto de apoio, limite de controles e cartão noturno. */
data class MoodTones(
    val background: Long,
    val surface: Long,
    val surfaceMuted: Long,
    val selected: Long,
    val primaryButton: Long,
    val textSecondary: Long,
    val boundary: Long,
    /** Cartão noturno dos estados vazios: o tom mais escuro da tela (rosa, azul ou grafite). */
    val night: Long,
)

/** A paleta do tema com os tons de [mood]. */
fun PaperPalette.withMood(mood: ScreenMood?): PaperPalette {
    if (mood == null) return this
    val t = if (isDark) mood.dark else mood.light
    val background = Color(t.background)
    return copy(
        background = background,
        surface = Color(t.surface),
        surfaceMuted = Color(t.surfaceMuted),
        divider = Color(t.surfaceMuted),
        borderDecorative = Color(t.surfaceMuted),
        selected = Color(t.selected),
        primaryButton = Color(t.primaryButton),
        onPrimaryButton = if (isDark) background else SketchColors.Paper,
        textSecondary = Color(t.textSecondary),
        boundaryIndicator = Color(t.boundary),
        meterFill = Color(t.primaryButton),
        nightBackground = Color(t.night),
    )
}
