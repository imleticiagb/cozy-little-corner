package com.diariojaque.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant

class PetRulesTest {

    private val anchor = Instant.parse("2026-12-06T00:00:00Z")
    private fun all(v: Int) = PetVitals(v, v, v, v)

    @Test
    fun underThreeHoursNothingChanges() {
        val r = PetDecay.apply(all(75), anchor, anchor.plus(Duration.ofMinutes(179)))
        assertEquals(all(75), r.vitals)
        assertEquals(anchor, r.newAnchor)
    }

    @Test
    fun sixAndHalfHoursIsTwoSteps() {
        val r = PetDecay.apply(all(75), anchor, anchor.plus(Duration.ofMinutes(390)))
        assertEquals(all(65), r.vitals)
        assertEquals(anchor.plus(Duration.ofHours(6)), r.newAnchor)
    }

    @Test
    fun floorIsFifty() {
        assertEquals(all(50), PetDecay.apply(all(52), anchor, anchor.plus(Duration.ofHours(9))).vitals)
        assertEquals(all(50), PetDecay.apply(all(100), anchor, anchor.plus(Duration.ofDays(30))).vitals)
    }

    @Test
    fun valuesAlreadyBelowFloorAreNeverReduced() {
        assertEquals(all(40), PetDecay.apply(all(40), anchor, anchor.plus(Duration.ofDays(30))).vitals)
    }

    @Test
    fun clockGoingBackwardsChangesNothing() {
        val earlier = anchor.minus(Duration.ofHours(10))
        val r = PetDecay.apply(all(75), anchor, earlier)
        assertEquals(all(75), r.vitals)
        assertEquals(earlier, r.newAnchor)
    }

    @Test
    fun careEffectsAndCap() {
        val v = PetVitals(mood = 60, hunger = 60, affection = 60, rest = 60)
        assertEquals(85, CareRules.apply(v, CareAction.FEED).hunger)
        assertEquals(PetVitals(65, 60, 80, 60), CareRules.apply(v, CareAction.PET))
        assertEquals(90, CareRules.apply(v, CareAction.SLEEP).rest)
        assertEquals(80, CareRules.apply(v, CareAction.PLAY).mood)
        assertEquals(100, CareRules.apply(all(95), CareAction.SLEEP).rest)
    }
}
