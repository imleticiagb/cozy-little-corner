package com.diariojaque.domain.water

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WaterRulesTest {
    @Test
    fun addAndRemoveAreClamped() {
        assertEquals(600, WaterRules.add(WaterRules.add(0, 400), 200))
        assertEquals(0, WaterRules.remove(100))
        assertEquals(10_000, WaterRules.add(9_900, 400))
    }

    @Test
    fun goalRangeAndPercent() {
        assertTrue(WaterRules.isValidGoal(2000))
        assertFalse(WaterRules.isValidGoal(249))
        assertFalse(WaterRules.isValidGoal(10_001))
        assertEquals(60, WaterRules.percent(1200, 2000))
        assertEquals(120, WaterRules.percent(2400, 2000))
        assertEquals(33, WaterRules.percent(666, 2000))
        assertEquals(1f, WaterRules.fillFraction(2400, 2000))
    }
}
