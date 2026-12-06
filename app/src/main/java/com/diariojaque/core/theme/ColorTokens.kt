package com.diariojaque.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Os 15 tokens de cor da constituição (Sistema de Design, "Cores").
 * Nenhum token é #000000 ou #FFFFFF; telas nunca usam estas cores diretamente,
 * só os papéis de [PaperPalette].
 */
object SketchColors {
    // Superfícies claras
    val Paper = Color(0xFFF8F3E3)
    val Paper2 = Color(0xFFF1EDDD)
    val Paper3 = Color(0xFFE9E4D8)
    val Mist = Color(0xFFE3E9EE)
    val Mist2 = Color(0xFFD4D9DD)

    // Traços e textos
    val Graphite = Color(0xFF938E86)
    val Stone = Color(0xFFA6AAAE)
    val Charcoal = Color(0xFF3E463F)
    val Moss = Color(0xFF3C4A38)
    val Moss2 = Color(0xFF616A58)

    // Acentos e luz
    val Coral = Color(0xFFEE8788)
    val CoralDeep = Color(0xFFB4484D)
    val Blush = Color(0xFFD1B1B0)
    val BruiseBlue = Color(0xFF9DB0C8)
    val Moonlight = Color(0xFFF4F4F0)

    /** Sombra quente difusa: charcoal a 10% (rgba(62,70,63,0.10)). */
    val WarmShadow = Charcoal.copy(alpha = 0.10f)

    val all: Map<String, Color> = mapOf(
        "paper" to Paper, "paper-2" to Paper2, "paper-3" to Paper3, "mist" to Mist, "mist-2" to Mist2,
        "graphite" to Graphite, "stone" to Stone, "charcoal" to Charcoal, "moss" to Moss, "moss-2" to Moss2,
        "coral" to Coral, "coral-deep" to CoralDeep, "blush" to Blush, "bruise-blue" to BruiseBlue,
        "moonlight" to Moonlight,
    )
}
