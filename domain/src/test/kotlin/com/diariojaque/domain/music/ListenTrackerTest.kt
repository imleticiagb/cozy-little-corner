package com.diariojaque.domain.music

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ListenTrackerTest {
    private val ivy = PlayingTrack("Ivy", "Frank Ocean", "Blonde", 249_000)
    private val hidden = PlayingTrack("Hidden Place", "Björk", "Vespertine", 328_000)

    @Test
    fun rule() {
        assertEquals(30_000, ListenRule.requiredMs(249_000))
        assertEquals(30_000, ListenRule.requiredMs(90_000), "música curta de playlist conta com 30 s")
        assertEquals(30_000, ListenRule.requiredMs(600_000))
        assertEquals(30_000, ListenRule.requiredMs(null))
        assertNull(ListenRule.requiredMs(30_000), "30 s ou menos não conta")
        assertEquals(30_000, ListenRule.requiredMs(31_000))
    }

    @Test
    fun countsOnceAfterThirtySeconds() {
        val t = ListenTracker()
        assertNull(t.onTrack(ivy, playing = true, nowMs = 0))
        assertEquals(30_000, t.msUntilCount(0))
        assertNull(t.tick(29_999))
        assertEquals(ivy, t.tick(30_000))
        assertNull(t.tick(200_000), "conta uma vez só")
        assertNull(t.msUntilCount(200_000))
    }

    @Test
    fun pausesKeepTheTimeAlreadyPlayed() {
        val t = ListenTracker()
        t.onTrack(ivy, playing = true, nowMs = 0)
        t.onPlaying(false, 20_000)
        assertNull(t.tick(500_000), "pausado não conta tempo")
        t.onPlaying(true, 500_000)
        assertEquals(10_000, t.msUntilCount(500_000))
        assertEquals(ivy, t.tick(510_000))
    }

    @Test
    fun skippingEarlyDoesNotCount() {
        val t = ListenTracker()
        t.onTrack(ivy, playing = true, nowMs = 0)
        assertNull(t.onTrack(hidden, playing = true, nowMs = 20_000))
        assertEquals(hidden, t.tick(20_000 + 30_000))
    }

    @Test
    fun changingTrackAfterThresholdReportsThePreviousOne() {
        val t = ListenTracker()
        t.onTrack(ivy, playing = true, nowMs = 0)
        // Nenhuma conferência no meio: a troca de faixa entrega a anterior que já tinha alcançado a regra.
        assertEquals(ivy, t.onTrack(hidden, playing = true, nowMs = 31_000))
    }

    @Test
    fun repeatedMetadataKeepsCounting() {
        val t = ListenTracker()
        t.onTrack(ivy, playing = true, nowMs = 0)
        t.onTrack(ivy.copy(title = "IVY"), playing = true, nowMs = 20_000)
        assertEquals(ivy.copy(title = "IVY"), t.tick(30_000))
    }

    @Test
    fun shortTracksAndStoppedPlayerNeverCount() {
        val t = ListenTracker()
        t.onTrack(PlayingTrack("Vinheta", "Alguém", null, 20_000), playing = true, nowMs = 0)
        assertNull(t.tick(1_000_000))
        assertNull(t.onTrack(null, playing = false, nowMs = 1_000_000))
        assertNull(t.msUntilCount(1_000_000))
    }

    @Test
    fun unknownDurationCountsAfterThirtySeconds() {
        val t = ListenTracker()
        t.onTrack(PlayingTrack("Rádio", "Alguém", null, null), playing = true, nowMs = 0)
        assertNull(t.tick(29_999))
        assertEquals("Rádio", t.tick(30_000)?.title)
    }
}
