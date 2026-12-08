package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.PetCatalog

/**
 * Semeia o catálogo real (não são dados fictícios): os 13 bichinhos, com o primeiro
 * desbloqueado e indicadores em 75, e os itens iniciais do quarto.
 * Idempotente: só cria o que falta e depois reconcilia desbloqueios com o XP atual.
 */
class CatalogSeeder(
    private val db: AppDatabase,
    private val settings: SettingsRepository,
    private val selfCare: SelfCareRepository,
    private val time: TodayProvider,
) {
    suspend fun seedIfNeeded() {
        val dao = db.progressDao()
        db.withTransaction {
            val now = time.now()
            PetCatalog.pets.forEach { def ->
                if (dao.pet(def.id) == null) {
                    dao.upsertPet(SelfCareRepository.newPet(def.id, now, unlocked = def.xpRequired == 0, announced = true))
                }
            }
        }
        selfCare.reconcileUnlocks()
        if (!settings.current().catalogSeeded) {
            // Na primeira abertura, os itens iniciais já vêm arrumados; depois a pessoa muda à vontade.
            INITIAL_LAYOUT.forEach { (id, position) -> selfCare.placeItem(id, position.first, position.second) }
            settings.markCatalogSeeded()
        }
    }

    companion object {
        /** Posições iniciais em frações do quarto (centro da base de cada item). */
        val INITIAL_LAYOUT = mapOf(
            "room_xp_shelf" to (0.62f to 0.57f),
            "room_xp_candles" to (0.6f to 0.547f),
            "room_xp_monstera" to (0.88f to 0.6f),
            "room_xp_rug" to (0.3f to 0.97f),
        )
    }
}
