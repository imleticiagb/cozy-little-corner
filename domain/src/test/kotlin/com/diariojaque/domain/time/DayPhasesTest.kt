package com.diariojaque.domain.time

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime

/** FR-102, SC-100: viradas exatas às 06:00 e às 18:00. */
class DayPhasesTest {
    private val day = LocalDate.of(2026, 12, 8)

    private fun check(time: LocalTime, phase: DayPhase, next: java.time.LocalDateTime) {
        assertEquals(phase, DayPhases.of(time), "$time")
        assertEquals(next, DayPhases.nextChange(day.atTime(time)), "$time")
    }

    @Test
    fun boundaries() {
        check(LocalTime.of(5, 59, 59), DayPhase.NIGHT, day.atTime(6, 0))
        check(LocalTime.of(6, 0), DayPhase.DAY, day.atTime(18, 0))
        check(LocalTime.of(17, 59, 59), DayPhase.DAY, day.atTime(18, 0))
        check(LocalTime.of(18, 0), DayPhase.NIGHT, day.plusDays(1).atTime(6, 0))
        check(LocalTime.MIDNIGHT, DayPhase.NIGHT, day.atTime(6, 0))
    }
}
