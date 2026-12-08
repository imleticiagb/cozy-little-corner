package com.diariojaque.domain.pixel

import com.diariojaque.domain.pixel.ClipKind.GROOM
import com.diariojaque.domain.pixel.ClipKind.HAPPY
import com.diariojaque.domain.pixel.ClipKind.IDLE
import com.diariojaque.domain.pixel.ClipKind.IDLE_ALT
import com.diariojaque.domain.pixel.ClipKind.JUMP
import com.diariojaque.domain.pixel.ClipKind.PAW
import com.diariojaque.domain.pixel.ClipKind.SCARED
import com.diariojaque.domain.pixel.ClipKind.SLEEP
import com.diariojaque.domain.pixel.ClipKind.WALK
import com.diariojaque.domain.pixel.ClipKind.CRY

/** As 13 folhas da coleção (data-model.md §3 "Folhas de sprites"). */
object SpriteSheets {
    /**
     * Tamanho de todos os bichinhos na cena em relação ao quarto; cada folha ainda tem o fator
     * próprio que a deixa proporcional ao gato cinza. Mudar aqui aumenta ou diminui todos juntos
     * (a tigela e o brinquedo acompanham).
     */
    const val PET_SIZE = 1.25f

    /** "2D Pixel Art Cat Sprites", Elthen's Pixel Art Shop. */
    val cat = SpriteSheet(
        resource = "px_pet_cat", frameWidth = 32, frameHeight = 32,
        displayScale = PET_SIZE,
        clips = listOf(
            SpriteClip(IDLE, 0, 4), SpriteClip(IDLE_ALT, 1, 4),
            SpriteClip(GROOM, 2, 4), SpriteClip(GROOM, 3, 4),
            SpriteClip(WALK, 4, 8), SpriteClip(WALK, 5, 8),
            SpriteClip(SLEEP, 6, 4), SpriteClip(PAW, 7, 6), SpriteClip(JUMP, 8, 7),
            SpriteClip(SCARED, 9, 8),
        ),
    )

    /** Formato do pacote `bichinhos_sprites` (gerado por IA a pedido da autora). */
    private fun aiPet(name: String, displayScale: Float) = SpriteSheet(
        resource = "px_pet_$name", frameWidth = 32, frameHeight = 32,
        clips = listOf(
            SpriteClip(IDLE, 0, 4), SpriteClip(WALK, 1, 6),
            SpriteClip(SLEEP, 2, 4), SpriteClip(HAPPY, 3, 4),
        ),
        displayScale = displayScale * PET_SIZE,
    )

    // Tamanho visível na folha → na cena antes de PET_SIZE (gato cinza = 12 px de altura).
    val hamster = aiPet("hamster", 0.4f) // 22 × 18 → 9 × 7
    val ourico = aiPet("ourico", 0.45f) // 23 × 15 → 10 × 7
    val tartaruga = aiPet("tartaruga", 0.5f) // 26 × 13 → 13 × 7
    val axolote = aiPet("axolote", 0.45f) // 28 × 13 → 13 × 6
    val patinho = aiPet("patinho", 0.45f) // 19 × 19 → 9 × 9
    val sapo = aiPet("sapo", 0.45f) // 22 × 14 → 10 × 6
    val cobra = aiPet("cobra", 0.55f) // 30 × 9 → 17 × 5
    val peixinho = aiPet("peixinho", 0.4f) // 25 × 14 → 10 × 6

    /** Gatos da ToffeeCraft: quadros de 64 px; a linha de choro nunca é usada. */
    private fun toffeeCat(resource: String) = SpriteSheet(
        resource = resource, frameWidth = 64, frameHeight = 64,
        clips = listOf(SpriteClip(IDLE, 0, 4), SpriteClip(CRY, 1, 2), SpriteClip(SLEEP, 2, 4)),
        displayScale = 0.28f * PET_SIZE, // 41 × 45 → 11 × 13
    )

    val toffeeCat = toffeeCat("px_pet_toffee_cat")
    val toffeeCatBlack = toffeeCat("px_pet_toffee_cat_black")

    /** Coelho da ToffeeCraft: uma linha de 8 quadros pulando. */
    val toffeeBunny = SpriteSheet(
        resource = "px_pet_toffee_bunny", frameWidth = 32, frameHeight = 32,
        clips = listOf(SpriteClip(WALK, 0, 8)),
        displayScale = 0.5f * PET_SIZE, // 27 × 18 → 14 × 9
    )

    /** Golden retriever da ToffeeCraft: uma linha de 10 quadros andando, quadros de 64 px. */
    val toffeeGolden = SpriteSheet(
        resource = "px_pet_toffee_golden", frameWidth = 64, frameHeight = 64,
        clips = listOf(SpriteClip(WALK, 0, 10)),
        displayScale = 0.55f * PET_SIZE, // 45 × 29 → 25 × 16: maior que o gato
    )

    val all: List<SpriteSheet> = listOf(
        cat, hamster, ourico, tartaruga, axolote, patinho, sapo, cobra, peixinho,
        toffeeCat, toffeeCatBlack, toffeeBunny, toffeeGolden,
    )
}
