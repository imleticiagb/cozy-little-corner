package com.diariojaque.core.theme

import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {

    @Test
    fun everyTextPairMeetsWcagAa() {
        listOf("claro" to LightPaperPalette, "escuro" to DarkPaperPalette).forEach { (name, palette) ->
            palette.textPairs.forEach { (text, background) ->
                val ratio = contrastRatio(text, background)
                assertTrue("tema $name: texto $text sobre $background = $ratio", ratio >= 4.5)
            }
        }
    }

    @Test
    fun essentialGraphicsMeetThreeToOne() {
        listOf("claro" to LightPaperPalette, "escuro" to DarkPaperPalette).forEach { (name, palette) ->
            palette.graphicPairs.forEach { (graphic, background) ->
                val ratio = contrastRatio(graphic, background)
                assertTrue("tema $name: gráfico $graphic sobre $background = $ratio", ratio >= 3.0)
            }
        }
    }

    /** As telas com as cores dos desenhos (Séries, Música, Diário) seguem as mesmas regras. */
    @Test
    fun moodPalettesKeepContrast() {
        ScreenMood.entries.forEach { mood ->
            listOf("claro" to LightPaperPalette, "escuro" to DarkPaperPalette).forEach { (name, base) ->
                val palette = base.withMood(mood)
                palette.textPairs.forEach { (text, background) ->
                    val ratio = contrastRatio(text, background)
                    assertTrue("$mood $name: texto $text sobre $background = $ratio", ratio >= 4.5)
                }
                palette.graphicPairs.forEach { (graphic, background) ->
                    val ratio = contrastRatio(graphic, background)
                    assertTrue("$mood $name: gráfico $graphic sobre $background = $ratio", ratio >= 3.0)
                }
            }
        }
    }

    @Test
    fun constitutionTableValues() {
        // Tabela "Pares de texto permitidos" da constituição.
        assertTrue(contrastRatio(SketchColors.Charcoal, SketchColors.Paper) in 8.7..8.9)
        assertTrue(contrastRatio(SketchColors.Moss2, SketchColors.Paper) in 5.0..5.2)
        assertTrue(contrastRatio(SketchColors.CoralDeep, SketchColors.Paper2) >= 4.5)
        assertTrue(contrastRatio(SketchColors.Moonlight, SketchColors.Charcoal) in 8.8..8.9)
        // Restrições: estas cores nunca são texto.
        assertTrue(contrastRatio(SketchColors.Graphite, SketchColors.Paper) < 4.5)
        assertTrue(contrastRatio(SketchColors.Coral, SketchColors.Paper) < 4.5)
    }
}
