package com.diariojaque.domain.gamification

import com.diariojaque.domain.pixel.SpriteSheet
import com.diariojaque.domain.pixel.SpriteSheets

/** Um bichinho da coleção. [id] é a posição 1–13 (data-model.md `PetStateEntity.pet_id`). */
data class PetDef(
    val id: Int,
    val defaultName: String,
    val species: String,
    val sheet: SpriteSheet,
    val xpRequired: Int,
)

/** A coleção de 13 bichinhos em pixel art (FR-119, data-model.md §3 "Bichinhos"). */
object PetCatalog {
    const val XP_PER_PET = 150

    val pets: List<PetDef> = listOf(
        "Musgo" to ("gato" to SpriteSheets.cat),
        "Lume" to ("hamster" to SpriteSheets.hamster),
        "Nanquim" to ("patinho" to SpriteSheets.patinho),
        "Orvalho" to ("gato malhado" to SpriteSheets.toffeeCat),
        "Bruma" to ("ouriço" to SpriteSheets.ourico),
        "Cardo" to ("tartaruga" to SpriteSheets.tartaruga),
        "Lírio" to ("coelho" to SpriteSheets.toffeeBunny),
        "Sereno" to ("sapo" to SpriteSheets.sapo),
        "Ninho" to ("axolote" to SpriteSheets.axolote),
        "Aurora" to ("golden retriever" to SpriteSheets.toffeeGolden),
        "Seixo" to ("peixinho" to SpriteSheets.peixinho),
        "Breu" to ("gato preto" to SpriteSheets.toffeeCatBlack),
        "Ramo" to ("cobra" to SpriteSheets.cobra),
    ).mapIndexed { index, (name, speciesAndSheet) ->
        PetDef(index + 1, name, speciesAndSheet.first, speciesAndSheet.second, XP_PER_PET * index)
    }

    /** Nomes padrão da versão 1, por posição (migração 1→2). */
    val legacyDefaultNames: List<String> = listOf(
        "Musgo", "Lume", "Nanquim", "Orvalho", "Bruma", "Cardo", "Lírio", "Sereno", "Ninho", "Aurora",
    )

    fun pet(id: Int): PetDef = pets.first { it.id == id }

    fun unlockedAt(totalXp: Int): Set<Int> = pets.filter { it.xpRequired <= totalXp }.map { it.id }.toSet()
}
