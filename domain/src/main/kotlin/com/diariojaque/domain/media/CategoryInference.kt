package com.diariojaque.domain.media

import java.util.Locale

enum class TmdbMediaType { MOVIE, TV }

/** Categoria de uma obra a partir dos campos do TMDB (spec 003 FR-212; research.md §R3). */
object CategoryInference {
    const val ANIMATION_GENRE = 16
    val DORAMA_COUNTRIES = setOf("JP", "KR", "CN", "TW")

    fun infer(
        type: TmdbMediaType,
        genreIds: Set<Int>,
        originalLanguage: String?,
        originCountries: Set<String>,
    ): MediaCategory {
        if (type == TmdbMediaType.MOVIE) return MediaCategory.MOVIE
        val animated = ANIMATION_GENRE in genreIds
        val language = originalLanguage?.lowercase(Locale.ROOT)
        if (animated) return if (language == "ja") MediaCategory.ANIME else MediaCategory.SERIES
        val countries = originCountries.map { it.uppercase(Locale.ROOT) }
        return if (countries.any { it in DORAMA_COUNTRIES }) MediaCategory.DORAMA else MediaCategory.SERIES
    }
}
