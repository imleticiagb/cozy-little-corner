package com.diariojaque.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.api.Test

class LevelAndUnlockTest {

    @ParameterizedTest
    @CsvSource("0,1,1,2,4", "149,2,1,3,4", "150,2,2,3,4", "400,5,3,6,6", "1350,14,10,12,10", "1600,17,10,12,12")
    fun contractTable(xp: Int, level: Int, pets: Int, wardrobe: Int, decor: Int) {
        assertEquals(level, LevelCalculator.level(xp))
        assertEquals(pets, UnlockCatalog.petsUnlockedAt(xp).size)
        assertEquals(wardrobe, UnlockCatalog.wardrobeUnlockedAt(LevelCalculator.level(xp)).size)
        assertEquals(decor, UnlockCatalog.decorUnlockedAt(xp).size)
    }

    @Test
    fun catalogSizes() {
        assertEquals(10, UnlockCatalog.pets.size)
        assertEquals(12, UnlockCatalog.wardrobe.size)
        assertEquals(12, UnlockCatalog.decor.size)
        assertEquals((0..9).map { it * 150 }, UnlockCatalog.pets.map { it.xpRequired })
    }

    @Test
    fun progressInLevel() {
        assertEquals(55 to 100, LevelCalculator.progressInLevel(155))
    }

    @Test
    fun newUnlocksOnlyReportsCrossedThresholds() {
        val unlocks = UnlockCatalog.newUnlocks(140, 210)
        assertEquals(listOf(2), unlocks.pets)
        // 140 XP já é nível 2 (suéter de musgo liberado); 210 XP é nível 3: só o gorro é novo.
        assertEquals(listOf("wardrobe_wool_hat"), unlocks.wardrobe)
        assertEquals(listOf("decor_patch_cushion"), unlocks.decor)
        assertTrue(UnlockCatalog.newUnlocks(10, 20).isEmpty)
    }

    @Test
    fun afterCollectionCompleteNoMorePets() {
        assertTrue(UnlockCatalog.newUnlocks(1400, 1600).pets.isEmpty())
    }
}
