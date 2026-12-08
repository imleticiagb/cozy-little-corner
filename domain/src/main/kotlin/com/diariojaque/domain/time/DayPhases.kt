package com.diariojaque.domain.time

import java.time.LocalDateTime
import java.time.LocalTime

/** Dia ou noite pelo relógio do celular (FR-102). */
enum class DayPhase { DAY, NIGHT }

/** Dia das 06:00 às 17:59:59; noite das 18:00 às 05:59:59 (contracts/domain-rules.md). */
object DayPhases {
    val DAY_START: LocalTime = LocalTime.of(6, 0)
    val NIGHT_START: LocalTime = LocalTime.of(18, 0)

    fun of(time: LocalTime): DayPhase =
        if (!time.isBefore(DAY_START) && time.isBefore(NIGHT_START)) DayPhase.DAY else DayPhase.NIGHT

    /** Próxima virada (06:00 ou 18:00) estritamente depois de [now]. */
    fun nextChange(now: LocalDateTime): LocalDateTime {
        val t = now.toLocalTime()
        return when {
            t.isBefore(DAY_START) -> now.toLocalDate().atTime(DAY_START)
            t.isBefore(NIGHT_START) -> now.toLocalDate().atTime(NIGHT_START)
            else -> now.toLocalDate().plusDays(1).atTime(DAY_START)
        }
    }
}
