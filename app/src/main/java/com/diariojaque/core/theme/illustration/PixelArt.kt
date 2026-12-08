package com.diariojaque.core.theme.illustration

import androidx.annotation.DrawableRes
import com.diariojaque.R

/**
 * Liga cada nome de recurso usado em `:domain` (folhas, packs e quartos em pixel art) ao seu
 * `R.drawable`. As PNGs ficam em `res/drawable-nodpi`, sem escala por densidade (ADR 0009).
 */
object PixelArt {
    private val byName: Map<String, Int> = mapOf(
        "px_room_day" to R.drawable.px_room_day,
        "px_room_night" to R.drawable.px_room_night,
        "px_pet_cat" to R.drawable.px_pet_cat,
        "px_pet_hamster" to R.drawable.px_pet_hamster,
        "px_pet_ourico" to R.drawable.px_pet_ourico,
        "px_pet_tartaruga" to R.drawable.px_pet_tartaruga,
        "px_pet_axolote" to R.drawable.px_pet_axolote,
        "px_pet_patinho" to R.drawable.px_pet_patinho,
        "px_pet_sapo" to R.drawable.px_pet_sapo,
        "px_pet_cobra" to R.drawable.px_pet_cobra,
        "px_pet_peixinho" to R.drawable.px_pet_peixinho,
        "px_pet_toffee_cat" to R.drawable.px_pet_toffee_cat,
        "px_pet_toffee_cat_black" to R.drawable.px_pet_toffee_cat_black,
        "px_pet_toffee_bunny" to R.drawable.px_pet_toffee_bunny,
        "px_pet_toffee_golden" to R.drawable.px_pet_toffee_golden,
        "px_pack_toffee_demo" to R.drawable.px_pack_toffee_demo,
        "px_pack_interior" to R.drawable.px_pack_interior,
        "px_plant_01_monstera" to R.drawable.px_plant_01_monstera,
        "px_plant_06_fern_basket" to R.drawable.px_plant_06_fern_basket,
        "px_plant_10_bonsai" to R.drawable.px_plant_10_bonsai,
        "px_plant_12_peace_lily" to R.drawable.px_plant_12_peace_lily,
        "px_plant_13_african_violet" to R.drawable.px_plant_13_african_violet,
        "px_plant_15_ranunculus" to R.drawable.px_plant_15_ranunculus,
        "px_plant_17_hanging_pothos" to R.drawable.px_plant_17_hanging_pothos,
        "px_plant_18_macrame_hanger" to R.drawable.px_plant_18_macrame_hanger,
        "px_plant_20_teacup_plant" to R.drawable.px_plant_20_teacup_plant,
        "px_plant_21_window_box" to R.drawable.px_plant_21_window_box,
    )

    val names: Set<String> get() = byName.keys

    @DrawableRes
    fun drawable(resource: String): Int = byName[resource] ?: error("Pixel art sem recurso: $resource")

    const val ROOM_DAY = "px_room_day"
    const val ROOM_NIGHT = "px_room_night"
}
