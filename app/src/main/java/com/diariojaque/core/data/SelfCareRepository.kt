package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.ItemKind
import com.diariojaque.core.database.entity.PetStateEntity
import com.diariojaque.core.database.entity.UnlockedItemEntity
import com.diariojaque.core.database.entity.XpGrantEntity
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.gamification.CareRules
import com.diariojaque.domain.gamification.LevelCalculator
import com.diariojaque.domain.gamification.PetCatalog
import com.diariojaque.domain.gamification.PetDecay
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.gamification.RewardDecision
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.gamification.UnlockCatalog
import com.diariojaque.domain.gamification.XpGrantRecord
import com.diariojaque.domain.gamification.XpPolicy
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.domain.pixel.RoomBounds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate

/**
 * Coordenador de progresso (ADR 0004): único que escreve em `xp_grant`, desbloqueios de
 * `pet_state` e `unlocked_item`. Os outros repositórios o chamam dentro da própria transação,
 * para que hábito e XP sejam gravados juntos ou nenhum dos dois (Princípio IV).
 */
class SelfCareRepository(
    private val db: AppDatabase,
    private val settings: SettingsRepository,
    private val time: TodayProvider,
) {
    private val dao = db.progressDao()

    val progress: Flow<Progress> = combine(
        dao.observeTotalXp(),
        dao.observePets(),
        dao.observeItems(),
        settings.settings,
    ) { totalXp, pets, items, prefs ->
        val (inLevel, forNext) = LevelCalculator.progressInLevel(totalXp)
        val states = pets.map { it.toState() }
        Progress(
            totalXp = totalXp,
            level = LevelCalculator.level(totalXp),
            xpInLevel = inLevel,
            xpForNextLevel = forNext,
            activePet = states.firstOrNull { it.def.id == prefs.activePetId && it.unlocked } ?: states.firstOrNull { it.unlocked },
            pets = states,
            items = items.map { PlacedRoomItem(it.itemId, it.placedX, it.placedY) },
        )
    }

    /**
     * Tenta conceder XP por um evento. Idempotente pela chave; nunca remove XP (FR-064).
     * Pode ser chamado dentro de outra transação (o Room reaproveita a transação externa).
     */
    suspend fun grant(source: XpSource, key: String, eventDate: LocalDate): RewardOutcome = db.withTransaction {
        val today = time.todayDate()
        val now = time.now()
        val before = dao.totalXp()
        val already = if (dao.isGranted(source, key)) setOf(key) else emptySet()
        val grantsToday = dao.grantsOn(today).map { XpGrantRecord(it.source, it.sourceKey, it.localDate, it.amount, it.grantedAt) }
        when (val decision = XpPolicy.decide(source, key, eventDate, today, now, grantsToday, already)) {
            is RewardDecision.Denied -> RewardOutcome(decision, before)
            is RewardDecision.Grant -> {
                dao.insertGrant(XpGrantEntity(source = source, sourceKey = key, localDate = today, amount = decision.amount, grantedAt = now))
                val after = before + decision.amount
                val unlocks = UnlockCatalog.newUnlocks(before, after)
                applyUnlocks(unlocks.pets, unlocks.items, now)
                RewardOutcome(decision, after, unlocks.pets, unlocks.items)
            }
        }
    }

    /** Aplica o efeito da ação sempre; o XP segue a política (espera e limite diário). */
    suspend fun care(action: CareAction): RewardOutcome = db.withTransaction {
        val now = time.now()
        val activeId = activePetId()
        val pet = dao.pet(activeId) ?: error("Bichinho $activeId inexistente")
        val vitals = CareRules.apply(pet.vitals(), action)
        dao.upsertPet(pet.withVitals(vitals))
        grant(action.xpSource, "care:${action.name.lowercase()}:${now.epochSecond / 60}", time.todayDate())
    }

    /** Decaimento ao abrir o app (FR-061a), em todos os bichinhos desbloqueados. */
    suspend fun applyDecay(now: Instant = time.now()) = db.withTransaction {
        val updated = dao.pets().filter { it.unlockedAt != null }.map { pet ->
            val result = PetDecay.apply(pet.vitals(), pet.decayAnchorAt, now)
            pet.withVitals(result.vitals).copy(decayAnchorAt = result.newAnchor)
        }
        if (updated.isNotEmpty()) dao.updatePets(updated)
    }

    /** Garante que todo limiar já atingido está desbloqueado (seed e recuperação). */
    suspend fun reconcileUnlocks() = db.withTransaction {
        val total = dao.totalXp()
        applyUnlocks(
            pets = PetCatalog.unlockedAt(total).sorted(),
            items = UnlockCatalog.itemsUnlockedAt(total).toList(),
            now = time.now(),
            announce = false,
        )
    }

    suspend fun setActivePet(id: Int): Result<Unit> {
        val pet = dao.pet(id)
        if (pet?.unlockedAt == null) return Result.failure(IllegalStateException("Este bichinho ainda não foi desbloqueado."))
        settings.writeActivePet(id)
        return Result.success(Unit)
    }

    suspend fun renamePet(id: Int, name: String): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_PET_NAME) {
            return Result.failure(IllegalArgumentException("Use de 1 a $MAX_PET_NAME caracteres."))
        }
        val pet = dao.pet(id) ?: return Result.failure(IllegalStateException("Bichinho inexistente."))
        dao.upsertPet(pet.copy(name = trimmed))
        return Result.success(Unit)
    }

    /**
     * Coloca (frações 0..1 do quarto) ou guarda (`null`) um item liberado (FR-122). A posição é
     * levada para dentro da área do item (chão ou parede) antes de gravar.
     */
    suspend fun placeItem(itemId: String, x: Float?, y: Float?): Result<Unit> {
        val def = RoomCatalog.item(itemId)
        if (def == null || dao.item(itemId) == null) return Result.failure(IllegalArgumentException("Item não liberado."))
        if ((x == null) != (y == null)) return Result.failure(IllegalArgumentException("Posição incompleta."))
        val position = if (x != null && y != null) RoomBounds.clamp(def.area, x, y) else null
        dao.placeItem(itemId, position?.first, position?.second)
        return Result.success(Unit)
    }

    suspend fun removeItem(itemId: String): Result<Unit> = placeItem(itemId, null, null)

    suspend fun markUnlockAnnounced(id: Int) {
        dao.pet(id)?.let { dao.upsertPet(it.copy(unlockAnnounced = true)) }
    }

    private suspend fun activePetId(): Int {
        val wanted = settings.current().activePetId
        return if (dao.pet(wanted)?.unlockedAt != null) wanted else 1
    }

    private suspend fun applyUnlocks(
        pets: List<Int>,
        items: List<String>,
        now: Instant,
        announce: Boolean = true,
    ) {
        pets.forEach { id ->
            val existing = dao.pet(id)
            if (existing == null) {
                dao.upsertPet(newPet(id, now, unlocked = true, announced = !announce))
            } else if (existing.unlockedAt == null) {
                dao.upsertPet(existing.copy(unlockedAt = now, decayAnchorAt = now, unlockAnnounced = !announce))
            }
        }
        dao.insertItems(items.map { UnlockedItemEntity(it, ItemKind.ROOM, now) })
    }

    companion object {
        const val MAX_PET_NAME = 24

        fun newPet(id: Int, now: Instant, unlocked: Boolean, announced: Boolean = true) = PetStateEntity(
            petId = id,
            name = PetCatalog.pet(id).defaultName,
            unlockedAt = if (unlocked) now else null,
            unlockAnnounced = announced,
            mood = PetVitals.START,
            hunger = PetVitals.START,
            affection = PetVitals.START,
            rest = PetVitals.START,
            decayAnchorAt = now,
        )
    }
}

private fun PetStateEntity.vitals() = PetVitals(mood, hunger, affection, rest)

private fun PetStateEntity.withVitals(v: PetVitals) = copy(mood = v.mood, hunger = v.hunger, affection = v.affection, rest = v.rest)

private fun PetStateEntity.toState() = PetState(
    def = PetCatalog.pet(petId),
    name = name,
    unlocked = unlockedAt != null,
    unlockAnnounced = unlockAnnounced,
    vitals = vitals(),
)
