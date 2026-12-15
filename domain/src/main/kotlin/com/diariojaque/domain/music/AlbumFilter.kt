package com.diariojaque.domain.music

import com.diariojaque.domain.media.TextNormalizer

enum class ListenStatus(val label: String) {
    WANT_TO_LISTEN("Quero ouvir"), LISTENING("Ouvindo"), LISTENED("Ouvi"),
}

/** Conjunto vazio = sem filtro; dentro do grupo "ou"; entre critérios "e" (spec 003 FR-224). */
data class AlbumQuery(
    val text: String = "",
    val statuses: Set<ListenStatus> = emptySet(),
    val onlyFavorites: Boolean = false,
) {
    val normalizedText: String get() = TextNormalizer.normalize(text.trim())
    val isEmpty: Boolean get() = text.isBlank() && statuses.isEmpty() && !onlyFavorites
}

object AlbumFilter {
    fun matches(query: AlbumQuery, title: String, artist: String, status: ListenStatus, favorite: Boolean): Boolean {
        val text = query.normalizedText
        if (text.isNotEmpty() &&
            !TextNormalizer.normalize(title).contains(text) &&
            !TextNormalizer.normalize(artist).contains(text)
        ) return false
        if (query.statuses.isNotEmpty() && status !in query.statuses) return false
        if (query.onlyFavorites && !favorite) return false
        return true
    }
}
