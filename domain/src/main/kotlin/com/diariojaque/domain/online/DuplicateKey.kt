package com.diariojaque.domain.online

import com.diariojaque.domain.media.TextNormalizer

/** Chave para avisar itens repetidos na coleção (spec 003 FR-225). */
object DuplicateKey {
    fun album(title: String, artist: String): String =
        TextNormalizer.normalize(title.trim()) + "|" + TextNormalizer.normalize(artist.trim())
}
