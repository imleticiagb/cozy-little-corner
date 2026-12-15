package com.diariojaque.domain.gamification

import com.diariojaque.domain.pixel.RoomArea
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class RoomCatalogTest {

    /** Ids da versão 1 (UnlockCatalog de spec 001). */
    private val v1Ids = listOf(
        "decor_moon_lamp", "decor_notebook_stack", "decor_plant_pot", "decor_woven_rug",
        "decor_patch_cushion", "decor_jar_shelf", "decor_drawing_line", "decor_steaming_cup",
        "decor_leaf_mobile", "decor_rain_window", "decor_yarn_basket", "decor_paper_lantern",
        "wardrobe_flower_crown", "wardrobe_knit_scarf", "wardrobe_moss_sweater", "wardrobe_wool_hat",
        "wardrobe_blush_bow", "wardrobe_mist_cape", "wardrobe_leaf_sprig", "wardrobe_dotted_scarf",
        "wardrobe_patch_vest", "wardrobe_moon_crown", "wardrobe_silver_bell", "wardrobe_feather_mantle",
    )

    @Test
    fun twentyFourUniqueItems() {
        assertEquals(24, RoomCatalog.items.size)
        assertEquals(24, RoomCatalog.items.map { it.id }.toSet().size)
        assertEquals(12, RoomCatalog.items.count { it.unlock is RoomUnlock.ByXp })
        assertEquals(12, RoomCatalog.items.count { it.unlock is RoomUnlock.ByLevel })
        // Quadros, plantas penduradas, floreira, prateleira e velas.
        assertEquals(8, RoomCatalog.items.count { it.area == RoomArea.WALL })
    }

    @Test
    fun xpAndLevelSchedules() {
        val xp = RoomCatalog.items.mapNotNull { (it.unlock as? RoomUnlock.ByXp)?.xp }
        assertEquals(listOf(0, 0, 0, 0) + (1..8).map { it * 200 }, xp)
        val levels = RoomCatalog.items.mapNotNull { (it.unlock as? RoomUnlock.ByLevel)?.level }
        assertEquals(listOf(1) + (1..11).toList(), levels)
    }

    @Test
    fun everyLegacyIdHasOneDistinctReplacement() {
        assertEquals(v1Ids.toSet(), RoomCatalog.legacyIds.keys)
        assertEquals(24, RoomCatalog.legacyIds.values.toSet().size)
        RoomCatalog.legacyIds.values.forEach { assertEquals(it, RoomCatalog.item(it)?.id) }
    }

    @Test
    fun legacyDecorMapsToXpItemsAndWardrobeToLevelItems() {
        RoomCatalog.legacyIds.forEach { (old, new) ->
            val unlock = RoomCatalog.item(new)!!.unlock
            if (old.startsWith("decor_")) assertEquals(true, unlock is RoomUnlock.ByXp, old)
            else assertEquals(true, unlock is RoomUnlock.ByLevel, old)
        }
    }

    @ParameterizedTest
    @CsvSource("0,4,2", "150,4,3", "1000,9,12", "1600,12,12", "1800,12,12")
    fun contractTable(xp: Int, byXp: Int, byLevel: Int) {
        val ids = RoomCatalog.unlockedAt(xp, LevelCalculator.level(xp))
        assertEquals(byXp, ids.count { it.startsWith("room_xp_") })
        assertEquals(byLevel, ids.count { it.startsWith("room_lv_") })
    }
}
