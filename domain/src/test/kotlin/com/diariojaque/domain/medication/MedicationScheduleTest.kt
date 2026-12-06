package com.diariojaque.domain.medication

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class MedicationScheduleTest {

    private val eight = LocalTime.of(8, 0)
    private val monday = LocalDate.of(2026, 12, 7)

    private fun version(
        mask: Int = DaysMask.EVERY_DAY,
        start: LocalDate = monday,
        end: LocalDate? = null,
        from: LocalDate = monday,
        to: LocalDate? = null,
        times: List<LocalTime> = listOf(eight),
    ) = ScheduleVersion(from, to, mask, times, start, end)

    @Test
    fun mondayAndThursdayOnly() {
        val v = listOf(version(mask = DaysMask.of(listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY))))
        assertEquals(listOf(eight), MedicationSchedule.dosesOn(monday, v, null))
        assertEquals(emptyList<LocalTime>(), MedicationSchedule.dosesOn(monday.plusDays(1), v, null))
        assertEquals(listOf(eight), MedicationSchedule.dosesOn(monday.plusDays(3), v, null))
    }

    @Test
    fun endDateIsInclusive() {
        val end = LocalDate.of(2026, 12, 10)
        val v = listOf(version(end = end))
        assertEquals(listOf(eight), MedicationSchedule.dosesOn(end, v, null))
        assertEquals(emptyList<LocalTime>(), MedicationSchedule.dosesOn(end.plusDays(1), v, null))
    }

    @Test
    fun nothingBeforeStart() {
        assertEquals(emptyList<LocalTime>(), MedicationSchedule.dosesOn(monday.minusDays(1), listOf(version()), null))
    }

    @Test
    fun newVersionDoesNotChangeThePast() {
        val today = monday.plusDays(5)
        val versions = listOf(
            version(from = monday, to = today.minusDays(1)),
            version(from = today, times = listOf(LocalTime.of(21, 0), LocalTime.of(9, 0))),
        )
        assertEquals(listOf(eight), MedicationSchedule.dosesOn(today.minusDays(1), versions, null))
        assertEquals(listOf(LocalTime.of(9, 0), LocalTime.of(21, 0)), MedicationSchedule.dosesOn(today, versions, null))
    }

    @Test
    fun deletedTodayHidesTodayAndFutureButKeepsHistory() {
        val deleted = monday.plusDays(2)
        val v = listOf(version())
        assertEquals(listOf(eight), MedicationSchedule.dosesOn(deleted.minusDays(1), v, deleted))
        assertEquals(emptyList<LocalTime>(), MedicationSchedule.dosesOn(deleted, v, deleted))
        assertEquals(emptyList<LocalTime>(), MedicationSchedule.dosesOn(deleted.plusDays(4), v, deleted))
    }

    @Test
    fun futureDosesCannotBeMarked() {
        assertTrue(MedicationSchedule.canMark(monday, monday))
        assertTrue(MedicationSchedule.canMark(monday.minusDays(1), monday))
        assertFalse(MedicationSchedule.canMark(monday.plusDays(1), monday))
    }

    @Test
    fun validation() {
        assertNull(MedicationSchedule.validate("Vitamina D", DaysMask.EVERY_DAY, listOf(eight), monday, null))
        assertNotNull(MedicationSchedule.validate(" ", DaysMask.EVERY_DAY, listOf(eight), monday, null))
        assertNotNull(MedicationSchedule.validate("x".repeat(61), DaysMask.EVERY_DAY, listOf(eight), monday, null))
        assertNotNull(MedicationSchedule.validate("A", 0, listOf(eight), monday, null))
        assertNotNull(MedicationSchedule.validate("A", DaysMask.EVERY_DAY, emptyList(), monday, null))
        assertNotNull(MedicationSchedule.validate("A", DaysMask.EVERY_DAY, listOf(eight), monday, monday.minusDays(1)))
    }
}
