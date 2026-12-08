package com.diariojaque.core.data

import com.diariojaque.domain.gamification.PetDef
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.gamification.RewardDecision

/** Resultado de uma escrita que pode conceder XP (contracts/repositories.md). */
data class RewardOutcome(
    val decision: RewardDecision,
    val totalXp: Int,
    val newPets: List<Int> = emptyList(),
    val newItems: List<String> = emptyList(),
) {
    val granted: Int get() = (decision as? RewardDecision.Grant)?.amount ?: 0
}

data class PetState(
    val def: PetDef,
    val name: String,
    val unlocked: Boolean,
    val unlockAnnounced: Boolean,
    val vitals: PetVitals,
)

/** Item do quarto liberado; [x]/[y] em frações do quarto, `null` = guardado. */
data class PlacedRoomItem(val itemId: String, val x: Float?, val y: Float?) {
    val placed: Boolean get() = x != null && y != null
}

data class Progress(
    val totalXp: Int,
    val level: Int,
    val xpInLevel: Int,
    val xpForNextLevel: Int,
    val activePet: PetState?,
    val pets: List<PetState>,
    val items: List<PlacedRoomItem>,
) {
    /** Bichinhos desbloqueados cuja mensagem de boas-vindas ainda não foi mostrada (FR-067). */
    val pendingAnnouncements: List<PetState> get() = pets.filter { it.unlocked && !it.unlockAnnounced && it.def.xpRequired > 0 }
}
