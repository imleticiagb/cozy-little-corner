package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.WaterLogEntity
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.domain.water.WaterRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

data class WaterDay(val date: LocalDate, val totalMl: Int, val goalMl: Int) {
    val percent: Int get() = WaterRules.percent(totalMl, goalMl)
    val fraction: Float get() = WaterRules.fillFraction(totalMl, goalMl)
}

/** Água por dia (FR-020 a FR-025; data-model.md WaterLogEntity). */
class WaterRepository(
    private val db: AppDatabase,
    private val settings: SettingsRepository,
    private val selfCare: SelfCareRepository,
    private val time: TodayProvider,
) {
    private val dao = db.waterDao()

    /** Dia sem registro mostra 0 ml e a meta atual. */
    fun day(date: LocalDate): Flow<WaterDay> = combine(dao.observeDay(date), settings.settings) { row, prefs ->
        WaterDay(date, row?.totalMl ?: 0, row?.goalMl ?: prefs.waterGoalMl)
    }

    fun history(): Flow<List<WaterDay>> = combine(dao.observeHistory(), settings.settings) { rows, _ ->
        rows.map { WaterDay(it.date, it.totalMl, it.goalMl) }
    }

    /** +200 ou +400 ml; XP só para adições em hoje (até 4 por dia, FR-063). */
    suspend fun add(date: LocalDate, ml: Int): RewardOutcome? = db.withTransaction {
        require(ml == WaterRules.SMALL || ml == WaterRules.LARGE) { "Só +200 ou +400 ml" }
        val row = dao.day(date) ?: WaterLogEntity(date, 0, settings.current().waterGoalMl)
        val total = WaterRules.add(row.totalMl, ml)
        dao.upsert(row.copy(totalMl = total))
        if (total == row.totalMl || date != time.todayDate()) return@withTransaction null
        val n = db.progressDao().grantsOn(date).count { it.source == XpSource.WATER } + 1
        selfCare.grant(XpSource.WATER, "water:$date:$n", date)
    }

    /** −200 ml, nunca abaixo de zero; nunca concede nem retira XP. */
    suspend fun remove(date: LocalDate) {
        db.withTransaction {
            val row = dao.day(date) ?: return@withTransaction
            dao.upsert(row.copy(totalMl = WaterRules.remove(row.totalMl)))
        }
    }

    /** Nova meta vale para hoje e dias futuros; dias passados mantêm a meta deles (FR-021). */
    suspend fun setGoal(ml: Int): Result<Unit> {
        val result = settings.setWaterGoal(ml)
        if (result.isSuccess) {
            val today = time.todayDate()
            dao.day(today)?.let { dao.upsert(it.copy(goalMl = ml)) }
        }
        return result
    }
}
