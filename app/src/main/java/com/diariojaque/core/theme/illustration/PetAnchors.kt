package com.diariojaque.core.theme.illustration

import androidx.compose.ui.geometry.Offset
import com.diariojaque.R

/** Pontos normalizados (0..1) onde as roupas se encaixam em cada bichinho (art/README.md). */
data class PetArt(val drawable: Int, val head: Offset, val neck: Offset, val body: Offset)

object PetAnchors {
    private val art = mapOf(
        1 to PetArt(
            drawable = R.drawable.pet_1_musgo,
            head = Offset(0.49f, 0.24f),
            neck = Offset(0.49f, 0.58f),
            body = Offset(0.53f, 0.72f),
        ),
    )

    /** `null` enquanto a arte final do bichinho não foi entregue (sem arte provisória). */
    fun forPet(petId: Int): PetArt? = art[petId]
}
