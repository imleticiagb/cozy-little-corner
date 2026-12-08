// Gerado por tools/art/sync_pixel_art.py. Não editar à mão.
package com.diariojaque.domain.pixel

data class SheetSize(val width: Int, val height: Int)

/** Tamanho, em pixels da arte, de cada folha empacotada em `res/drawable-nodpi`. */
object PixelSheetSizes {
    val byResource: Map<String, SheetSize> = mapOf(
        "px_pack_interior" to SheetSize(160, 80),
        "px_pack_toffee_demo" to SheetSize(256, 256),
        "px_pet_axolote" to SheetSize(256, 128),
        "px_pet_cat" to SheetSize(256, 320),
        "px_pet_cobra" to SheetSize(256, 128),
        "px_pet_hamster" to SheetSize(256, 128),
        "px_pet_ourico" to SheetSize(256, 128),
        "px_pet_patinho" to SheetSize(256, 128),
        "px_pet_peixinho" to SheetSize(256, 128),
        "px_pet_sapo" to SheetSize(256, 128),
        "px_pet_tartaruga" to SheetSize(256, 128),
        "px_pet_toffee_bunny" to SheetSize(256, 32),
        "px_pet_toffee_cat" to SheetSize(256, 192),
        "px_pet_toffee_cat_black" to SheetSize(256, 192),
        "px_pet_toffee_golden" to SheetSize(640, 64),
        "px_plant_01_monstera" to SheetSize(32, 32),
        "px_plant_06_fern_basket" to SheetSize(32, 32),
        "px_plant_10_bonsai" to SheetSize(32, 32),
        "px_plant_12_peace_lily" to SheetSize(32, 32),
        "px_plant_13_african_violet" to SheetSize(32, 32),
        "px_plant_15_ranunculus" to SheetSize(32, 32),
        "px_plant_17_hanging_pothos" to SheetSize(32, 32),
        "px_plant_18_macrame_hanger" to SheetSize(32, 32),
        "px_plant_20_teacup_plant" to SheetSize(32, 32),
        "px_plant_21_window_box" to SheetSize(32, 32),
        "px_room_day" to SheetSize(144, 256),
        "px_room_night" to SheetSize(144, 256),
    )
}
