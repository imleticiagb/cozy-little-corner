package com.diariojaque.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LevelAndUnlockTest {

    @Test
    fun progressInLevel() {
        assertEquals(55 to 100, LevelCalculator.progressInLevel(155))
    }

    @Test
    fun newUnlocksOnlyReportsCrossedThresholds() {
        val unlocks = UnlockCatalog.newUnlocks(140, 210)
        assertEquals(listOf(2), unlocks.pets)
        // 140 XP já é nível 2 (samambaia liberada); 210 XP é nível 3 e passa de 200 XP.
        assertEquals(listOf("room_xp_side_table", "room_lv_mouse_toy"), unlocks.items)
        assertTrue(UnlockCatalog.newUnlocks(10, 20).isEmpty)
    }

    @Test
    fun nothingUnlockedTwice() {
        val all = (0..1900 step 10).zipWithNext().flatMap { (a, b) -> UnlockCatalog.newUnlocks(a, b).items }
        assertEquals(all.size, all.toSet().size)
        assertEquals(24 - 6, all.size) // 6 itens já liberados com 0 XP
    }
}
