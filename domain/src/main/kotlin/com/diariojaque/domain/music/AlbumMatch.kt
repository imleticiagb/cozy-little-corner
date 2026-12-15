package com.diariojaque.domain.music

import com.diariojaque.domain.media.TextNormalizer

/**
 * Escolhe, entre os resultados de uma busca de álbuns, o disco que o player informou
 * (spec 003 FR-233a): o título tem de ser o mesmo, sem diferença de acento ou caixa, e o
 * artista o mesmo ou começando por ele ("Frank Ocean" aceita "Frank Ocean & André 3000").
 * Sem resultado seguro, devolve `null` e o álbum é guardado sem capa.
 */
object AlbumMatch {
    fun <T> pick(
        candidates: List<T>,
        title: String,
        artist: String,
        titleOf: (T) -> String,
        artistOf: (T) -> String,
    ): T? {
        val wantTitle = norm(title)
        val wantArtist = norm(artist)
        if (wantTitle.isEmpty() || wantArtist.isEmpty()) return null
        val sameTitle = candidates.filter { norm(titleOf(it)) == wantTitle }
        return sameTitle.firstOrNull { norm(artistOf(it)) == wantArtist }
            ?: sameTitle.firstOrNull { norm(artistOf(it)).startsWith("$wantArtist ") }
    }

    private fun norm(text: String) = TextNormalizer.normalize(text.trim()).replace(Regex("\\s+"), " ")
}
