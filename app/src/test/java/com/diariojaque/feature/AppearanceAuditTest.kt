package com.diariojaque.feature

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * FR-133 e FR-134 (T053): sem ✦/♡ em textos, sem saudações genéricas, sem botão flutuante e
 * sem pixel art fora do espaço do bichinho. Varre o código e os textos de `src/main`.
 */
class AppearanceAuditTest {
    private val main = File("src/main")
    private val sources = main.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "xml") }.toList()

    private fun offenders(regex: Regex, files: List<File> = sources): List<String> =
        files.flatMap { f -> f.readLines().mapIndexedNotNull { i, line -> if (regex.containsMatchIn(line)) "${f.path}:${i + 1}: ${line.trim()}" else null } }

    @Test
    fun noDecorativeSymbolsOrGenericGreetings() {
        // Só textos visíveis: strings em aspas no Kotlin e valores de <string>.
        val bad = offenders(Regex("\"[^\"]*(✦|♡|[Oo]lá[,!]|[Qq]ue bom te ver)[^\"]*\"|<string[^>]*>[^<]*(✦|♡|Olá|que bom te ver)"))
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun noFloatingActionButton() {
        val bad = offenders(Regex("FloatingActionButton"))
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun pixelArtOnlyInThePetSpace() {
        val allowed = setOf(
            "HouseScene.kt", "HouseScreen.kt", "DecorateScreen.kt", "PetCollectionScreen.kt", "PetSummaryCard.kt",
            "PixelScene.kt", "PixelArt.kt",
        )
        val kotlin = sources.filter { it.extension == "kt" && it.name !in allowed }
        val bad = offenders(Regex("PixelScene\\(|HouseScene\\(|PixelArt\\.|R\\.drawable\\.px_"), kotlin)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
