package com.diariojaque.domain.gamification

import java.time.Instant
import java.time.LocalDate

/** Origem de uma concessão de XP (data-model.md XpGrantEntity.source). */
enum class XpSource {
    DOSE, MEAL, DIARY, WATER, CARE_FEED, CARE_PET, CARE_SLEEP, CARE_PLAY;

    val isCare: Boolean get() = name.startsWith("CARE_")
}

/** Uma concessão já gravada (data-model.md XpGrantEntity). */
data class XpGrantRecord(
    val source: XpSource,
    val sourceKey: String,
    val localDate: LocalDate,
    val amount: Int,
    val grantedAt: Instant,
)

sealed interface RewardDecision {
    data class Grant(val amount: Int) : RewardDecision
    data class Denied(val reason: DenyReason, val nextAvailableAt: Instant? = null) : RewardDecision
}

enum class DenyReason { ALREADY_GRANTED, NOT_TODAY, DAILY_LIMIT, COOLDOWN }
