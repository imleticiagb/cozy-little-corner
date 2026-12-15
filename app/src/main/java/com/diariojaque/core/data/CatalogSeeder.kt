package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.core.database.entity.ItemKind
import com.diariojaque.domain.gamification.PetCatalog
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.pixel.RoomBounds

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
        moveMisplacedItems(dao)
    }

    /**
     * Itens que mudaram de área (a prateleira e as velas passaram do chão para a parede) e
     * ficaram fora dela voltam para a posição inicial ou para o ponto válido mais próximo.
     */
    private suspend fun moveMisplacedItems(dao: com.diariojaque.core.database.dao.ProgressDao) {
        dao.itemsOfKind(ItemKind.ROOM).forEach { item ->
            val x = item.placedX ?: return@forEach
            val y = item.placedY ?: return@forEach
            val def = RoomCatalog.item(item.itemId) ?: return@forEach
            val (cx, cy) = RoomBounds.clamp(def.area, x, y)
            if (kotlin.math.abs(cx - x) < TOLERANCE && kotlin.math.abs(cy - y) < TOLERANCE) return@forEach
            val (nx, ny) = INITIAL_LAYOUT[item.itemId] ?: (x to y)
            selfCare.placeItem(item.itemId, nx, ny)
        }
    }

    companion object {
        /** Folga para a conta em ponto flutuante: menos de meio pixel do quarto. */
        private const val TOLERANCE = 0.002f

        /** Posições iniciais em frações do quarto (centro da base de cada item). */
        val INITIAL_LAYOUT = mapOf(
            // Prateleira no pé da parede, embaixo da janela, com as velas em cima.
            "room_xp_shelf" to (0.72f to 0.47f),
            "room_xp_candles" to (0.71f to 0.448f),
            "room_xp_monstera" to (0.88f to 0.6f),
            "room_xp_rug" to (0.3f to 0.97f),
        )
    }
}
