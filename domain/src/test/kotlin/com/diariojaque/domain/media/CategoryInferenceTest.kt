package com.diariojaque.domain.media

import com.diariojaque.domain.media.TmdbMediaType.MOVIE
import com.diariojaque.domain.media.TmdbMediaType.TV
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** SC-202: as 10 obras de referência, com os campos do TMDB (os mesmos de `tmdb_multi_sc202.json`). */
class CategoryInferenceTest {
    private data class Case(val name: String, val type: TmdbMediaType, val genres: Set<Int>, val language: String, val countries: Set<String>, val expected: MediaCategory)

    private val sc202 = listOf(
        Case("A Viagem de Chihiro", MOVIE, setOf(16, 10751, 14), "ja", emptySet(), MediaCategory.MOVIE),
        Case("Parasita", MOVIE, setOf(35, 53, 18), "ko", emptySet(), MediaCategory.MOVIE),
        Case("Amélie", MOVIE, setOf(35, 10749), "fr", emptySet(), MediaCategory.MOVIE),
        Case("Central do Brasil", MOVIE, setOf(18), "pt", emptySet(), MediaCategory.MOVIE),
        Case("Your Name.", MOVIE, setOf(16, 10749, 18), "ja", emptySet(), MediaCategory.MOVIE),
        Case("Breaking Bad", TV, setOf(18, 80), "en", setOf("US"), MediaCategory.SERIES),
        Case("Dark", TV, setOf(80, 18, 9648), "de", setOf("DE"), MediaCategory.SERIES),
        Case("Mushi-Shi", TV, setOf(16, 18, 9648), "ja", setOf("JP"), MediaCategory.ANIME),
        Case("Fullmetal Alchemist: Brotherhood", TV, setOf(16, 10759, 10765), "ja", setOf("JP"), MediaCategory.ANIME),
        Case("Pousando no Amor", TV, setOf(35, 18), "ko", setOf("KR"), MediaCategory.DORAMA),
    )

    @Test
    fun allTenReferenceWorks() {
        sc202.forEach { c ->
            assertEquals(c.expected, CategoryInference.infer(c.type, c.genres, c.language, c.countries), c.name)
        }
    }

    @Test
    fun edges() {
        assertEquals(MediaCategory.SERIES, CategoryInference.infer(TV, setOf(16), "en", setOf("US")), "animação não japonesa")
        assertEquals(MediaCategory.SERIES, CategoryInference.infer(TV, setOf(18), null, emptySet()), "série sem país")
        assertEquals(MediaCategory.ANIME, CategoryInference.infer(TV, setOf(16), "JA", setOf("jp")), "maiúsculas")
        assertEquals(MediaCategory.DORAMA, CategoryInference.infer(TV, setOf(18), "zh", setOf("tw")), "Taiwan")
        assertEquals(MediaCategory.DORAMA, CategoryInference.infer(TV, emptySet(), "en", setOf("US", "KR")), "coprodução coreana")
        assertEquals(MediaCategory.SERIES, CategoryInference.infer(TV, setOf(16), "ko", setOf("KR")), "animação coreana")
    }
}
