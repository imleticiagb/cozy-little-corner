package com.diariojaque.domain.music

import java.time.Duration
import java.time.Instant

/**
 * Período dos rankings do histórico (spec 003 FR-234): conta os scrobbles dos últimos dias,
 * a partir de agora, como os apps de scrobble fazem. [ALL] conta desde o primeiro.
 */
enum class ListenPeriod(val label: String, val days: Long?) {
    WEEK("7 dias", 7),
    MONTH("30 dias", 30),
    YEAR("12 meses", 365),
    ALL("Sempre", null),
    ;

    /** Início do período; scrobbles com horário igual ou depois deste instante contam. */
    fun since(now: Instant): Instant = days?.let { now.minus(Duration.ofDays(it)) } ?: Instant.EPOCH

    /** "nos últimos 7 dias", "em todo o histórico". */
    val phrase: String
        get() = when (this) {
            WEEK -> "nos últimos 7 dias"
            MONTH -> "nos últimos 30 dias"
            YEAR -> "nos últimos 12 meses"
            ALL -> "desde o começo"
        }

    companion object {
        val DEFAULT = WEEK

        /** "1 scrobble", "6 scrobbles", "1.234 scrobbles". */
        fun scrobbles(count: Int): String =
            "%,d".format(java.util.Locale.forLanguageTag("pt-BR"), count) + if (count == 1) " scrobble" else " scrobbles"
    }
}
