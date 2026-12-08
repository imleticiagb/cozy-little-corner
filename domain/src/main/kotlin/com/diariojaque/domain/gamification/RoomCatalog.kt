package com.diariojaque.domain.gamification

import com.diariojaque.domain.pixel.RoomArea
import com.diariojaque.domain.pixel.RoomArea.FLOOR
import com.diariojaque.domain.pixel.RoomArea.WALL

/** Como um item do quarto é liberado. */
sealed interface RoomUnlock {
    data class ByXp(val xp: Int) : RoomUnlock
    data class ByLevel(val level: Int) : RoomUnlock
}

data class RoomItemDef(val id: String, val name: String, val area: RoomArea, val unlock: RoomUnlock)

/**
 * Os 24 itens do quarto (FR-120, FR-121, FR-124; data-model.md §3 "Quarto"): 12 por XP (4
 * iniciais e um a cada 200 XP) e 12 por nível (2 no nível 1 e um por nível do 2 ao 11).
 */
object RoomCatalog {
    const val XP_PER_ITEM = 200

    private fun xp(id: String, name: String, area: RoomArea, xp: Int) =
        RoomItemDef(id, name, area, RoomUnlock.ByXp(xp))
    private fun lv(id: String, name: String, area: RoomArea, level: Int) =
        RoomItemDef(id, name, area, RoomUnlock.ByLevel(level))

    val items: List<RoomItemDef> = listOf(
        xp("room_xp_candles", "Velas", FLOOR, 0),
        xp("room_xp_shelf", "Prateleira baixa", FLOOR, 0),
        xp("room_xp_monstera", "Monstera", FLOOR, 0),
        xp("room_xp_rug", "Tapete trançado", FLOOR, 0),
        xp("room_xp_side_table", "Mesinha", FLOOR, 200),
        xp("room_xp_chair", "Cadeira", FLOOR, 400),
        xp("room_xp_rose_frame", "Quadro de rosa", WALL, 600),
        xp("room_xp_teacup_plant", "Planta na xícara", FLOOR, 800),
        xp("room_xp_pothos", "Jiboia pendurada", WALL, 1000),
        xp("room_xp_window_box", "Floreira", WALL, 1200),
        xp("room_xp_yarn", "Novelos", FLOOR, 1400),
        xp("room_xp_macrame", "Macramê", WALL, 1600),
        lv("room_lv_ranunculus", "Ranúnculos", FLOOR, 1),
        lv("room_lv_heart_frame", "Quadrinho de coração", WALL, 1),
        lv("room_lv_fern", "Samambaia", FLOOR, 2),
        lv("room_lv_mouse_toy", "Ratinho de brinquedo", FLOOR, 3),
        lv("room_lv_violet", "Violeta", FLOOR, 4),
        lv("room_lv_cat_frame", "Quadrinho de gato", WALL, 5),
        lv("room_lv_bonsai", "Bonsai", FLOOR, 6),
        lv("room_lv_bone_toy", "Ossinho", FLOOR, 7),
        lv("room_lv_kennel", "Casinha", FLOOR, 8),
        lv("room_lv_peace_lily", "Lírio-da-paz", FLOOR, 9),
        lv("room_lv_rope_toy", "Corda de brinquedo", FLOOR, 10),
        lv("room_lv_cat_tower", "Arranhador", FLOOR, 11),
    )

    /** Id da versão 1 (decoração ou roupa) → item que o substitui (FR-123, FR-124a). */
    val legacyIds: Map<String, String> = mapOf(
        "decor_moon_lamp" to "room_xp_candles",
        "decor_notebook_stack" to "room_xp_shelf",
        "decor_plant_pot" to "room_xp_monstera",
        "decor_woven_rug" to "room_xp_rug",
        "decor_patch_cushion" to "room_xp_side_table",
        "decor_jar_shelf" to "room_xp_chair",
        "decor_drawing_line" to "room_xp_rose_frame",
        "decor_steaming_cup" to "room_xp_teacup_plant",
        "decor_leaf_mobile" to "room_xp_pothos",
        "decor_rain_window" to "room_xp_window_box",
        "decor_yarn_basket" to "room_xp_yarn",
        "decor_paper_lantern" to "room_xp_macrame",
        "wardrobe_flower_crown" to "room_lv_ranunculus",
        "wardrobe_knit_scarf" to "room_lv_heart_frame",
        "wardrobe_moss_sweater" to "room_lv_fern",
        "wardrobe_wool_hat" to "room_lv_mouse_toy",
        "wardrobe_blush_bow" to "room_lv_violet",
        "wardrobe_mist_cape" to "room_lv_cat_frame",
        "wardrobe_leaf_sprig" to "room_lv_bonsai",
        "wardrobe_dotted_scarf" to "room_lv_bone_toy",
        "wardrobe_patch_vest" to "room_lv_kennel",
        "wardrobe_moon_crown" to "room_lv_peace_lily",
        "wardrobe_silver_bell" to "room_lv_rope_toy",
        "wardrobe_feather_mantle" to "room_lv_cat_tower",
    )

    fun item(id: String): RoomItemDef? = items.firstOrNull { it.id == id }

    fun unlockedAt(totalXp: Int, level: Int): Set<String> = items.filter {
        when (val u = it.unlock) {
            is RoomUnlock.ByXp -> u.xp <= totalXp
            is RoomUnlock.ByLevel -> u.level <= level
        }
    }.map { it.id }.toSet()
}
