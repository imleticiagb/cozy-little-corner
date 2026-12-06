package com.diariojaque.domain.diary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class DiaryFilterTest {
    private val day = LocalDate.of(2026, 12, 1)

    @Test
    fun completion() {
        assertTrue(DiaryFilter.isCompleted(DiaryEntryType.LIST, false, 3, 3))
        assertFalse(DiaryFilter.isCompleted(DiaryEntryType.LIST, false, 0, 0))
        assertFalse(DiaryFilter.isCompleted(DiaryEntryType.LIST, false, 3, 2))
        assertTrue(DiaryFilter.isCompleted(DiaryEntryType.REMINDER, true, 0, 0))
        assertFalse(DiaryFilter.isCompleted(DiaryEntryType.NOTE, true, 0, 0))
    }

    @Test
    fun effectiveDateFallsBackToCreation() {
        assertEquals(day, DiaryFilter.effectiveDate(null, day))
        assertEquals(day.minusDays(2), DiaryFilter.effectiveDate(day.minusDays(2), day))
    }

    @Test
    fun quickFiltersCombineWithDay() {
        val q = DiaryQuery(QuickFilter.REMINDERS, day)
        assertTrue(DiaryFilter.matches(q, DiaryEntryType.REMINDER, day, false))
        assertFalse(DiaryFilter.matches(q, DiaryEntryType.NOTE, day, false))
        assertFalse(DiaryFilter.matches(q, DiaryEntryType.REMINDER, day.plusDays(1), false))
        assertTrue(DiaryFilter.matches(DiaryQuery(QuickFilter.COMPLETED), DiaryEntryType.LIST, day, true))
    }
}
