package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.UnlockCatalog

/**
 * Semeia o catálogo real (não são dados fictícios): os 10 bichinhos, com o primeiro
 * desbloqueado e indicadores em 75, e os itens iniciais de guarda-roupa e decoração.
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
            UnlockCatalog.pets.forEach { def ->
                if (dao.pet(def.id) == null) {
                    dao.upsertPet(SelfCareRepository.newPet(def.id, now, unlocked = def.xpRequired == 0, announced = true))
                }
            }
        }
        selfCare.reconcileUnlocks()
        if (!settings.current().catalogSeeded) settings.markCatalogSeeded()
    }
}
