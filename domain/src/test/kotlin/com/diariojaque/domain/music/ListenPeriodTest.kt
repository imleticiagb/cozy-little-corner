package com.diariojaque.domain.music

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class ListenPeriodTest {
    private val now = Instant.parse("2026-12-09T12:00:00Z")

    @Test
    fun periodsCountBackFromNow() {
        assertEquals(Instant.parse("2026-12-02T12:00:00Z"), ListenPeriod.WEEK.since(now))
        assertEquals(Instant.parse("2026-11-09T12:00:00Z"), ListenPeriod.MONTH.since(now))
        assertEquals(Instant.parse("2025-12-09T12:00:00Z"), ListenPeriod.YEAR.since(now))
        assertEquals(Instant.EPOCH, ListenPeriod.ALL.since(now))
        assertEquals(ListenPeriod.WEEK, ListenPeriod.DEFAULT)
    }

    @Test
    fun scrobbleWording() {
        assertEquals("1 scrobble", ListenPeriod.scrobbles(1))
        assertEquals("6 scrobbles", ListenPeriod.scrobbles(6))
        assertEquals("0 scrobbles", ListenPeriod.scrobbles(0))
        assertEquals("1.234 scrobbles", ListenPeriod.scrobbles(1234))
    }
}
