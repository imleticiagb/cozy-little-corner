package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.MealEntity
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.domain.meals.MealRules
import com.diariojaque.domain.meals.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

data class MealInput(
    val id: Long? = null,
    val description: String,
    val type: MealType,
    val date: LocalDate,
    val time: LocalTime,
)

data class MealDayGroup(val date: LocalDate, val meals: List<MealEntity>)

/** Identifica uma exclusão que ainda pode ser desfeita (FR-000c). */
@JvmInline
value class UndoToken(val id: Long)

/** Refeições (FR-030 a FR-032; data-model.md MealEntity). */
class MealRepository(
    private val db: AppDatabase,
    private val selfCare: SelfCareRepository,
    private val time: TodayProvider,
) {
    private val dao = db.mealDao()

    fun history(day: LocalDate? = null): Flow<List<MealDayGroup>> =
        (if (day == null) dao.observeAll() else dao.observeOn(day)).map { meals ->
            meals.groupBy { it.date }.map { (date, list) -> MealDayGroup(date, list.sortedBy { it.time }) }.sortedByDescending { it.date }
        }

    fun countOn(day: LocalDate): Flow<Int> = dao.observeOn(day).map { it.size }

    suspend fun meal(id: Long): MealEntity? = dao.meal(id)

    /** Cria ou edita; XP só na criação com data de hoje (até 5 por dia). */
    suspend fun save(input: MealInput): Result<RewardOutcome?> {
        val description = input.description.trim()
        if (description.isEmpty()) return Result.failure(IllegalArgumentException("Descreva a refeição."))
        if (description.length > MealRules.MAX_DESCRIPTION_LENGTH) {
            return Result.failure(IllegalArgumentException("Use até ${MealRules.MAX_DESCRIPTION_LENGTH} caracteres."))
        }
        return Result.success(
            db.withTransaction {
                if (input.id == null) {
                    val id = dao.insert(
                        MealEntity(description = description, type = input.type, date = input.date, time = input.time, createdAt = time.now()),
                    )
                    selfCare.grant(XpSource.MEAL, "meal:$id", input.date)
                } else {
                    val existing = dao.meal(input.id) ?: return@withTransaction null
                    dao.update(existing.copy(description = description, type = input.type, date = input.date, time = input.time))
                    null
                }
            },
        )
    }

    suspend fun delete(id: Long): UndoToken {
        dao.markDeleted(id, time.now())
        return UndoToken(id)
    }

    suspend fun undo(token: UndoToken) = dao.restore(token.id)
}
