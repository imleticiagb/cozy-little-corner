package com.diariojaque.domain.social

/** Apelido que as amizades veem (spec 004 FR-304; data-model.md §3 `profiles.nickname`). */
object Nickname {
    const val MAX = 30
    const val FALLBACK = "Amiga"

    /** O apelido limpo, ou nulo se for vazio, longo demais ou tiver quebra de linha. */
    fun validate(text: String): String? {
        if (text.contains('\n') || text.contains('\r')) return null
        val clean = text.trim().replace(Regex("\\s+"), " ")
        return clean.takeIf { it.isNotEmpty() && it.length <= MAX }
    }

    /** Primeira palavra do nome da conta Google, cortada em 30; sem nome, "Amiga". */
    fun suggestFrom(displayName: String?): String {
        val first = displayName?.trim()?.split(Regex("\\s+"))?.firstOrNull().orEmpty()
        return first.take(MAX).ifEmpty { FALLBACK }
    }
}
