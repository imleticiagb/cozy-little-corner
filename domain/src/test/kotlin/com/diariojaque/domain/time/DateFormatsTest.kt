package com.diariojaque.domain.time

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class DateFormatsTest {
    @Test
    fun longPortuguese() {
        assertEquals("sábado, 5 de dezembro de 2026", DateFormats.longPtBr(LocalDate.of(2026, 12, 5)))
        assertEquals("dezembro de 2026", DateFormats.monthYear(LocalDate.of(2026, 12, 5)))
    }
}
