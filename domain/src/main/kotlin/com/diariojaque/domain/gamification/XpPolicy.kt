package com.diariojaque.domain.gamification

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * Tabela de XP e limites (FR-063 a FR-065, contracts/domain-rules.md). Função pura: o chamador
 * informa as concessões do dia e as chaves já recompensadas.
 */
object XpPolicy {
    const val HABIT_XP = 15
    const val WATER_XP = 10
    const val CARE_XP = 10

    const val MEAL_DAILY_LIMIT = 5
    const val DIARY_DAILY_LIMIT = 5
    const val WATER_DAILY_LIMIT = 4
    const val CARE_DAILY_LIMIT = 6

    val CARE_COOLDOWN: Duration = Duration.ofMinutes(30)

    fun amountFor(source: XpSource): Int = when (source) {
        XpSource.DOSE, XpSource.MEAL, XpSource.DIARY -> HABIT_XP
        XpSource.WATER -> WATER_XP
        else -> CARE_XP
    }

    /** Limite diário de recompensas; `null` para doses (limitadas pelas doses cadastradas). */
    fun dailyLimitFor(source: XpSource): Int? = when (source) {
        XpSource.DOSE -> null
        XpSource.MEAL -> MEAL_DAILY_LIMIT
        XpSource.DIARY -> DIARY_DAILY_LIMIT
        XpSource.WATER -> WATER_DAILY_LIMIT
        else -> CARE_DAILY_LIMIT
    }

    /** Fontes que só recompensam eventos com data de hoje. */
    private fun requiresToday(source: XpSource) =
        source == XpSource.DOSE || source == XpSource.MEAL || source == XpSource.WATER

    fun decide(
        source: XpSource,
        sourceKey: String,
        eventDate: LocalDate,
        today: LocalDate,
        now: Instant,
        grantsToday: List<XpGrantRecord>,
        alreadyGrantedKeys: Set<String>,
    ): RewardDecision {
        if (sourceKey in alreadyGrantedKeys) return RewardDecision.Denied(DenyReason.ALREADY_GRANTED)
        if (requiresToday(source) && eventDate != today) return RewardDecision.Denied(DenyReason.NOT_TODAY)

        val sameDay = grantsToday.filter { it.localDate == today }
        val limit = dailyLimitFor(source)
        if (limit != null) {
            val used = sameDay.count { if (source.isCare) it.source.isCare else it.source == source }
            if (used >= limit) return RewardDecision.Denied(DenyReason.DAILY_LIMIT)
        }
        if (source.isCare) {
            val last = sameDay.filter { it.source == source }.maxOfOrNull { it.grantedAt }
            if (last != null) {
                val next = last.plus(CARE_COOLDOWN)
                if (now.isBefore(next)) return RewardDecision.Denied(DenyReason.COOLDOWN, next)
            }
        }
        return RewardDecision.Grant(amountFor(source))
    }
}
