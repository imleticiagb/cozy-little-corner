package com.diariojaque.domain.gamification

/** Bichinhos e itens do quarto que passaram a estar liberados numa concessão de XP. */
data class Unlocks(val pets: List<Int>, val items: List<String>) {
    val isEmpty: Boolean get() = pets.isEmpty() && items.isEmpty()
}

/** Combina [PetCatalog] e [RoomCatalog] para saber o que cada concessão libera. */
object UnlockCatalog {
    fun itemsUnlockedAt(totalXp: Int): Set<String> =
        RoomCatalog.unlockedAt(totalXp, LevelCalculator.level(totalXp))

    /** O que cruzou um limiar entre [beforeXp] e [afterXp]. */
    fun newUnlocks(beforeXp: Int, afterXp: Int): Unlocks = Unlocks(
        pets = (PetCatalog.unlockedAt(afterXp) - PetCatalog.unlockedAt(beforeXp)).sorted(),
        items = RoomCatalog.items.map { it.id }
            .filter { it in itemsUnlockedAt(afterXp) && it !in itemsUnlockedAt(beforeXp) },
    )
}
