package com.diariojaque.domain.pixel

/**
 * Recorte de uma imagem empacotada: recurso em `res/drawable-nodpi` + retângulo. [displayScale]
 * reduz recortes de folhas desenhadas numa escala maior que a do quarto.
 */
data class AtlasRef(val resource: String, val rect: ArtRect, val displayScale: Float = 1f) {
    /** Largura e altura na cena, em pixels da arte do quarto. */
    val displayWidth: Int get() = kotlin.math.round(rect.width * displayScale).toInt().coerceAtLeast(1)
    val displayHeight: Int get() = kotlin.math.round(rect.height * displayScale).toInt().coerceAtLeast(1)
}

/** Objetos que aparecem e somem durante as ações (FR-114). */
enum class Prop { BOWL, TOY }

/** Onde cada item do quarto e cada objeto das ações está nas folhas dos packs. */
object PixelAtlas {
    private const val TOFFEE = "px_pack_toffee_demo"
    private const val INTERIOR = "px_pack_interior"

    /**
     * O pacote da ToffeeCraft é desenhado para gatos de 41 × 45 px; o gato cinza da cena tem
     * 12 px. Os objetos dele entram reduzidos para a mesma proporção.
     */
    const val TOFFEE_SCALE = 0.3f
    const val FRAME_SCALE = 0.5f

    private fun toffee(x: Int, y: Int, w: Int, h: Int) = AtlasRef(TOFFEE, ArtRect(x, y, w, h), TOFFEE_SCALE)

    /** Quadrinhos de parede: com a redução dos brinquedos ficariam com 10 px, pequenos demais para a parede. */
    private fun toffeeFrame(x: Int, y: Int, w: Int, h: Int) = AtlasRef(TOFFEE, ArtRect(x, y, w, h), FRAME_SCALE)
    private fun interior(x: Int, y: Int, w: Int, h: Int) = AtlasRef(INTERIOR, ArtRect(x, y, w, h))
    private fun plant(file: String, x: Int, y: Int, w: Int, h: Int) =
        AtlasRef("px_plant_$file", ArtRect(x, y, w, h))

    val items: Map<String, AtlasRef> = mapOf(
        "room_xp_candles" to interior(82, 36, 11, 11),
        "room_xp_shelf" to interior(84, 54, 24, 6),
        "room_xp_monstera" to plant("01_monstera", 3, 1, 26, 30),
        "room_xp_rug" to interior(112, 32, 48, 32),
        "room_xp_side_table" to interior(32, 17, 16, 15),
        "room_xp_chair" to interior(49, 13, 13, 19),
        "room_xp_rose_frame" to interior(0, 49, 16, 15),
        "room_xp_teacup_plant" to plant("20_teacup_plant", 8, 13, 17, 18),
        "room_xp_pothos" to plant("17_hanging_pothos", 3, 1, 26, 30),
        "room_xp_window_box" to plant("21_window_box", 2, 11, 28, 20),
        "room_xp_yarn" to toffee(98, 162, 45, 13),
        "room_xp_macrame" to plant("18_macrame_hanger", 6, 1, 20, 30),
        "room_lv_ranunculus" to plant("15_ranunculus", 6, 3, 20, 27),
        "room_lv_heart_frame" to toffeeFrame(7, 224, 17, 32),
        "room_lv_fern" to plant("06_fern_basket", 3, 4, 27, 27),
        "room_lv_mouse_toy" to toffee(35, 104, 27, 16),
        "room_lv_violet" to plant("13_african_violet", 7, 9, 18, 22),
        "room_lv_cat_frame" to toffeeFrame(71, 224, 17, 32),
        "room_lv_bonsai" to plant("10_bonsai", 3, 2, 26, 29),
        "room_lv_bone_toy" to toffee(101, 145, 23, 15),
        "room_lv_kennel" to toffee(145, 83, 62, 54),
        "room_lv_peace_lily" to plant("12_peace_lily", 7, 3, 20, 28),
        "room_lv_rope_toy" to toffee(210, 115, 43, 14),
        "room_lv_cat_tower" to toffee(204, 3, 52, 108),
    )

    /** Tigela e brinquedo crescem junto com os bichinhos ([SpriteSheets.PET_SIZE]). */
    val props: Map<Prop, AtlasRef> = mapOf(
        // Tigela pequena (a grande, ao lado, é do tamanho de um gato).
        Prop.BOWL to toffee(162, 55, 29, 29).let { it.copy(displayScale = it.displayScale * SpriteSheets.PET_SIZE) },
        Prop.TOY to toffee(114, 178, 13, 13).let { it.copy(displayScale = it.displayScale * SpriteSheets.PET_SIZE) },
    )

    fun item(id: String): AtlasRef = items.getValue(id)
}
