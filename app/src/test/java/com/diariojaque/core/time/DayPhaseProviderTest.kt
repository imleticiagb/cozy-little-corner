package com.diariojaque.core.time

import com.diariojaque.domain.time.DayPhase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** FR-103, SC-100: a fase troca em até 1 minuto, também quando o fuso muda. */
@OptIn(ExperimentalCoroutinesApi::class)
class DayPhaseProviderTest {

    /** Relógio que anda junto com o tempo virtual do teste. */
    private class VirtualClock(private val scope: TestScope, private val start: Instant, private val zoneId: ZoneId) : Clock() {
        override fun getZone(): ZoneId = zoneId
        override fun withZone(zone: ZoneId): Clock = VirtualClock(scope, start, zone)
        override fun instant(): Instant = start.plusMillis(scope.testScheduler.currentTime)
    }

    @Test
    fun turnsNightWithinAMinuteOfSixPm() = runTest {
        val start = Instant.parse("2026-12-08T17:59:50Z")
        val provider = DayPhaseProvider(TodayProvider { VirtualClock(this, start, ZoneOffset.UTC) })
        val seen = mutableListOf<DayPhase>()
        val job = launch { provider.phase.toList(seen) }
        runCurrent()
        assertEquals(listOf(DayPhase.DAY), seen)
        advanceTimeBy(10_000 + 60_000)
        runCurrent()
        assertEquals(listOf(DayPhase.DAY, DayPhase.NIGHT), seen)
        job.cancel()
    }

    @Test
    fun followsATimeZoneChange() = runTest {
        // 12:00 em UTC é dia; o mesmo instante em UTC+8 é 20:00, noite.
        val start = Instant.parse("2026-12-08T12:00:00Z")
        var zone: ZoneId = ZoneOffset.UTC
        val time = TodayProvider { VirtualClock(this, start, zone) }
        val provider = DayPhaseProvider(time)
        val seen = mutableListOf<DayPhase>()
        val job = launch { provider.phase.toList(seen) }
        runCurrent()
        zone = ZoneOffset.ofHours(8)
        time.refresh() // o TodayProvider faz isso ao receber ACTION_TIMEZONE_CHANGED
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(listOf(DayPhase.DAY, DayPhase.NIGHT), seen)
        job.cancel()
    }
}
