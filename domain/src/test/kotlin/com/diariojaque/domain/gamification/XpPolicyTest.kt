package com.diariojaque.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate

class XpPolicyTest {

    private val today = LocalDate.of(2026, 12, 6)
    private val now = Instant.parse("2026-12-06T15:00:00Z")

    private fun grant(source: XpSource, key: String, at: Instant = now.minusSeconds(3600), day: LocalDate = today) =
        XpGrantRecord(source, key, day, XpPolicy.amountFor(source), at)

    private fun decide(
        source: XpSource,
        key: String = "k",
        eventDate: LocalDate = today,
        grants: List<XpGrantRecord> = emptyList(),
        keys: Set<String> = grants.map { it.sourceKey }.toSet(),
        at: Instant = now,
    ) = XpPolicy.decide(source, key, eventDate, today, at, grants, keys)

    @Test
    fun amounts() {
        assertEquals(RewardDecision.Grant(15), decide(XpSource.DOSE))
        assertEquals(RewardDecision.Grant(15), decide(XpSource.MEAL))
        assertEquals(RewardDecision.Grant(15), decide(XpSource.DIARY))
        assertEquals(RewardDecision.Grant(10), decide(XpSource.WATER))
        assertEquals(RewardDecision.Grant(10), decide(XpSource.CARE_FEED))
    }

    @Test
    fun doseOfYesterdayIsNotToday() {
        assertEquals(RewardDecision.Denied(DenyReason.NOT_TODAY), decide(XpSource.DOSE, eventDate = today.minusDays(1)))
        assertEquals(RewardDecision.Denied(DenyReason.NOT_TODAY), decide(XpSource.WATER, eventDate = today.minusDays(1)))
        assertEquals(RewardDecision.Denied(DenyReason.NOT_TODAY), decide(XpSource.MEAL, eventDate = today.minusDays(1)))
    }

    @Test
    fun diaryEntryForAnotherDayStillCounts() {
        assertEquals(RewardDecision.Grant(15), decide(XpSource.DIARY, eventDate = today.minusDays(3)))
    }

    @Test
    fun sameKeyIsNeverGrantedTwice() {
        val grants = listOf(grant(XpSource.DOSE, "dose:1:2026-12-06:08:00"))
        assertEquals(RewardDecision.Denied(DenyReason.ALREADY_GRANTED), decide(XpSource.DOSE, "dose:1:2026-12-06:08:00", grants = grants))
    }

    @Test
    fun sixthMealHitsDailyLimit() {
        val grants = (1..5).map { grant(XpSource.MEAL, "meal:$it") }
        assertEquals(RewardDecision.Denied(DenyReason.DAILY_LIMIT), decide(XpSource.MEAL, "meal:6", grants = grants))
    }

    @Test
    fun yesterdaysGrantsDoNotCountForToday() {
        val grants = (1..5).map { grant(XpSource.MEAL, "meal:$it", day = today.minusDays(1)) }
        assertEquals(RewardDecision.Grant(15), decide(XpSource.MEAL, "meal:6", grants = grants))
    }

    @Test
    fun fifthWaterHitsDailyLimit() {
        val grants = (1..4).map { grant(XpSource.WATER, "water:2026-12-06:$it") }
        assertEquals(RewardDecision.Denied(DenyReason.DAILY_LIMIT), decide(XpSource.WATER, "water:2026-12-06:5", grants = grants))
    }

    @Test
    fun careCooldownIsPerTypeAndReportsNextTime() {
        val last = now.minusSeconds(20 * 60)
        val grants = listOf(grant(XpSource.CARE_FEED, "care:feed:1", at = last))
        assertEquals(
            RewardDecision.Denied(DenyReason.COOLDOWN, last.plusSeconds(30 * 60)),
            decide(XpSource.CARE_FEED, "care:feed:2", grants = grants),
        )
        assertEquals(RewardDecision.Grant(10), decide(XpSource.CARE_PLAY, "care:play:1", grants = grants))
        assertEquals(RewardDecision.Grant(10), decide(XpSource.CARE_FEED, "care:feed:3", grants = grants, at = last.plusSeconds(30 * 60)))
    }

    @Test
    fun careHasSixRewardsPerDayAcrossTypes() {
        val types = listOf(XpSource.CARE_FEED, XpSource.CARE_PET, XpSource.CARE_SLEEP, XpSource.CARE_PLAY)
        val grants = (0 until 6).map { grant(types[it % 4], "care:$it", at = now.minusSeconds(7200L + it)) }
        assertEquals(RewardDecision.Denied(DenyReason.DAILY_LIMIT), decide(XpSource.CARE_SLEEP, "care:new", grants = grants))
    }

    @Test
    fun denialPrecedence() {
        // ALREADY_GRANTED vence NOT_TODAY; NOT_TODAY vence DAILY_LIMIT; DAILY_LIMIT vence COOLDOWN.
        val doseGrants = listOf(grant(XpSource.DOSE, "same"))
        assertEquals(DenyReason.ALREADY_GRANTED, (decide(XpSource.DOSE, "same", today.minusDays(1), doseGrants) as RewardDecision.Denied).reason)
        val meals = (1..5).map { grant(XpSource.MEAL, "m$it") }
        assertEquals(DenyReason.NOT_TODAY, (decide(XpSource.MEAL, "new", today.minusDays(1), meals) as RewardDecision.Denied).reason)
        val care = (0 until 6).map { grant(XpSource.CARE_FEED, "c$it", at = now.minusSeconds(60)) }
        assertEquals(DenyReason.DAILY_LIMIT, (decide(XpSource.CARE_FEED, "new", grants = care) as RewardDecision.Denied).reason)
    }
}
