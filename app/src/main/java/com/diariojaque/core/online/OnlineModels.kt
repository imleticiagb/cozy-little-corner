package com.diariojaque.core.online

import com.diariojaque.domain.media.MediaCategory

/** Os serviços online da spec 003, cada um com consentimento próprio (FR-200). */
enum class OnlineService { TMDB, MUSICBRAINZ }

/** Resultado de busca de obra (data-model.md §4); só em memória. */
data class WorkSearchResult(
    /** `"movie:<id>"` ou `"tv:<id>"`, para avisar repetidos. */
    val ref: String,
    val title: String,
    val year: Int?,
    val posterUrl: String?,
    val thumbUrl: String?,
    val overview: String?,
    val category: MediaCategory,
)

data class AlbumSearchResult(
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val mbid: String?,
)
