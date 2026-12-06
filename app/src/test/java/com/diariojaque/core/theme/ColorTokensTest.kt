package com.diariojaque.core.theme


import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ColorTokensTest {

    /** Hex exatos da constituição v1.1.0 (Sistema de Design, "Cores"). */
    private val constitution = mapOf(
        "paper" to 0xF8F3E3, "paper-2" to 0xF1EDDD, "paper-3" to 0xE9E4D8, "mist" to 0xE3E9EE,
        "mist-2" to 0xD4D9DD, "graphite" to 0x938E86, "stone" to 0xA6AAAE, "charcoal" to 0x3E463F,
        "moss" to 0x3C4A38, "moss-2" to 0x616A58, "coral" to 0xEE8788, "coral-deep" to 0xB4484D,
        "blush" to 0xD1B1B0, "bruise-blue" to 0x9DB0C8, "moonlight" to 0xF4F4F0,
    )

    @Test
    fun tokensMatchConstitutionExactly() {
        assertEquals(constitution.keys, SketchColors.all.keys)
        constitution.forEach { (name, hex) ->
            assertEquals("token $name", hex, SketchColors.all.getValue(name).toArgb() and 0xFFFFFF)
            assertEquals("token $name opaco", 1f, SketchColors.all.getValue(name).alpha)
        }
    }

    @Test
    fun noPureBlackOrWhiteAnywhere() {
        val palettes = listOf(LightPaperPalette, DarkPaperPalette)
        val colors = SketchColors.all.values + palettes.flatMap { it.textPairs.flatMap { p -> p.toList() } + it.graphicPairs.flatMap { p -> p.toList() } }
        colors.forEach { color ->
            val rgb = color.toArgb() and 0xFFFFFF
            assertNotEquals(0x000000, rgb)
            assertNotEquals(0xFFFFFF, rgb)
        }
    }

    @Test
    fun darkThemeUsesMoonScene() {
        assertEquals(SketchColors.Charcoal, DarkPaperPalette.background)
        assertEquals(SketchColors.Moss, DarkPaperPalette.surface)
        assertEquals(SketchColors.Moonlight, DarkPaperPalette.textPrimary)
        assertEquals(SketchColors.Paper, LightPaperPalette.background)
        // FR-009a: no escuro, coral e coral-deep nunca são cor de texto.
        listOf(DarkPaperPalette.textPrimary, DarkPaperPalette.textSecondary, DarkPaperPalette.accentText).forEach {
            assertNotEquals(SketchColors.Coral, it)
            assertNotEquals(SketchColors.CoralDeep, it)
        }
    }

}
