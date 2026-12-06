package com.diariojaque.core.theme.illustration

import androidx.compose.ui.geometry.Offset
import com.diariojaque.R

/** Pontos normalizados (0..1) onde as roupas se encaixam em cada bichinho (art/README.md). */
data class PetArt(val drawable: Int, val head: Offset, val neck: Offset, val body: Offset)

object PetAnchors {
    private fun art(drawable: Int, head: Pair<Float, Float>, neck: Pair<Float, Float>, body: Pair<Float, Float>) =
        PetArt(drawable, Offset(head.first, head.second), Offset(neck.first, neck.second), Offset(body.first, body.second))

    private val art = mapOf(
        1 to art(R.drawable.pet_1_musgo, 0.49f to 0.24f, 0.49f to 0.58f, 0.53f to 0.72f),
        2 to art(R.drawable.pet_2_lume, 0.49f to 0.26f, 0.49f to 0.6f, 0.5f to 0.72f),
        3 to art(R.drawable.pet_3_nanquim, 0.49f to 0.28f, 0.49f to 0.6f, 0.5f to 0.72f),
        4 to art(R.drawable.pet_4_orvalho, 0.49f to 0.32f, 0.49f to 0.66f, 0.49f to 0.8f),
        5 to art(R.drawable.pet_5_bruma, 0.38f to 0.3f, 0.42f to 0.58f, 0.52f to 0.73f),
        6 to art(R.drawable.pet_6_cardo, 0.3f to 0.62f, 0.34f to 0.72f, 0.6f to 0.72f),
        7 to art(R.drawable.pet_7_lirio, 0.38f to 0.36f, 0.42f to 0.6f, 0.53f to 0.74f),
        8 to art(R.drawable.pet_8_sereno, 0.49f to 0.26f, 0.49f to 0.58f, 0.5f to 0.72f),
        9 to art(R.drawable.pet_9_ninho, 0.5f to 0.42f, 0.5f to 0.6f, 0.5f to 0.74f),
        10 to art(R.drawable.pet_10_aurora, 0.33f to 0.45f, 0.4f to 0.72f, 0.66f to 0.7f),
    )

    /** `null` só se a arte final do bichinho não existir (sem arte provisória). */
    fun forPet(petId: Int): PetArt? = art[petId]
}

/** Desenho de cada peça do guarda-roupa e de cada item de decoração (ids do catálogo). */
object ItemArt {
    private val drawables = mapOf(
        "wardrobe_flower_crown" to R.drawable.wardrobe_flower_crown,
        "wardrobe_knit_scarf" to R.drawable.wardrobe_knit_scarf,
        "wardrobe_moss_sweater" to R.drawable.wardrobe_moss_sweater,
        "wardrobe_wool_hat" to R.drawable.wardrobe_wool_hat,
        "wardrobe_blush_bow" to R.drawable.wardrobe_blush_bow,
        "wardrobe_mist_cape" to R.drawable.wardrobe_mist_cape,
        "wardrobe_leaf_sprig" to R.drawable.wardrobe_leaf_sprig,
        "wardrobe_dotted_scarf" to R.drawable.wardrobe_dotted_scarf,
        "wardrobe_patch_vest" to R.drawable.wardrobe_patch_vest,
        "wardrobe_moon_crown" to R.drawable.wardrobe_moon_crown,
        "wardrobe_silver_bell" to R.drawable.wardrobe_silver_bell,
        "wardrobe_feather_mantle" to R.drawable.wardrobe_feather_mantle,
        "decor_moon_lamp" to R.drawable.decor_moon_lamp,
        "decor_notebook_stack" to R.drawable.decor_notebook_stack,
        "decor_plant_pot" to R.drawable.decor_plant_pot,
        "decor_woven_rug" to R.drawable.decor_woven_rug,
        "decor_patch_cushion" to R.drawable.decor_patch_cushion,
        "decor_jar_shelf" to R.drawable.decor_jar_shelf,
        "decor_drawing_line" to R.drawable.decor_drawing_line,
        "decor_steaming_cup" to R.drawable.decor_steaming_cup,
        "decor_leaf_mobile" to R.drawable.decor_leaf_mobile,
        "decor_rain_window" to R.drawable.decor_rain_window,
        "decor_yarn_basket" to R.drawable.decor_yarn_basket,
        "decor_paper_lantern" to R.drawable.decor_paper_lantern,
    )

    fun forItem(id: String): Int? = drawables[id]
}
