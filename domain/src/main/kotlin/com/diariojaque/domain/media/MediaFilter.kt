package com.diariojaque.domain.media

import java.text.Normalizer
import java.util.Locale

enum class MediaCategory(val label: String) { MOVIE("Filme"), SERIES("Série"), DORAMA("Dorama"), ANIME("Anime") }

enum class WatchStatus(val label: String) { WANT_TO_WATCH("Quero assistir"), WATCHING("Assistindo"), FINISHED("Terminei") }

/** Busca sem diferenciar maiúsculas nem acentos (FR-039). */
object TextNormalizer {
    private val marks = Regex("\\p{Mn}+")

    fun normalize(text: String): String =
        marks.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)
}

/** Conjuntos vazios = sem filtro; dentro do grupo "ou"; entre critérios "e" (FR-040). */
data class MediaQuery(
    val text: String = "",
    val categories: Set<MediaCategory> = emptySet(),
    val statuses: Set<WatchStatus> = emptySet(),
    val onlyFavorites: Boolean = false,
) {
    val normalizedText: String get() = TextNormalizer.normalize(text.trim())
    val isEmpty: Boolean get() = text.isBlank() && categories.isEmpty() && statuses.isEmpty() && !onlyFavorites
}

object MediaFilter {
    const val MAX_TITLE_LENGTH = 120
    const val MAX_NOTES_LENGTH = 2000

    fun matches(query: MediaQuery, title: String, category: MediaCategory, status: WatchStatus, favorite: Boolean): Boolean {
        if (query.normalizedText.isNotEmpty() && !TextNormalizer.normalize(title).contains(query.normalizedText)) return false
        if (query.categories.isNotEmpty() && category !in query.categories) return false
        if (query.statuses.isNotEmpty() && status !in query.statuses) return false
        if (query.onlyFavorites && !favorite) return false
        return true
    }

    /** Só http/https são aceitos como link de capa (FR-035a). */
    fun isValidCoverUrl(url: String): Boolean {
        val trimmed = url.trim().lowercase(Locale.ROOT)
        return (trimmed.startsWith("http://") || trimmed.startsWith("https://")) && trimmed.length > 8 && ' ' !in url.trim()
    }
}
