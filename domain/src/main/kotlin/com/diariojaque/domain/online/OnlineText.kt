package com.diariojaque.domain.online

import com.diariojaque.domain.media.MediaFilter

/** Limites de texto dos dados vindos dos serviços online (spec 003 FR-211, FR-213; data-model.md §5). */
object OnlineText {
    const val MIN_QUERY = 2
    const val MAX_SYNOPSIS = 2000
    private const val ELLIPSIS = "…"
    private val yearPattern = Regex("^(\\d{4})")

    /** Texto da busca aparado, ou `null` quando tem menos de 2 caracteres (não busca). */
    fun query(raw: String): String? = raw.trim().takeIf { it.length >= MIN_QUERY }

    /** Título aparado e cortado em 120 caracteres, como no cadastro manual (FR-034 da 001). */
    fun title(raw: String): String = raw.trim().take(MediaFilter.MAX_TITLE_LENGTH)

    /** Sinopse aparada; vazia vira `null`; acima de 2000 fica com 1999 caracteres + "…". */
    fun synopsis(raw: String?): String? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return null
        return if (text.length <= MAX_SYNOPSIS) text else text.take(MAX_SYNOPSIS - ELLIPSIS.length).trimEnd() + ELLIPSIS
    }

    /** "2003-10-23" → 2003; vazio ou inválido → `null`. */
    fun year(date: String?): Int? = date?.trim()?.let { yearPattern.find(it) }?.groupValues?.get(1)?.toIntOrNull()
}
