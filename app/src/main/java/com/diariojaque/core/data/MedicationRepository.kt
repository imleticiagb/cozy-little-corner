package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.MedicationEntity
import com.diariojaque.core.database.entity.MedicationLogEntity
import com.diariojaque.core.database.entity.MedicationScheduleEntity
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.domain.medication.MedicationSchedule
import com.diariojaque.domain.medication.ScheduleVersion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Agenda informada pela pessoa (FR-010a). */
data class ScheduleInput(
    val daysMask: Int,
    val times: List<LocalTime>,
    val startDate: LocalDate,
    val endDate: LocalDate?,
)

data class DoseItem(
    val medicationId: Long,
    val name: String,
    val time: LocalTime,
    val taken: Boolean,
    val canMark: Boolean,
)

data class MedicationDetails(val id: Long, val name: String, val schedule: ScheduleInput)

/**
 * Medicamentos e doses (FR-010 a FR-017; data-model.md §1). Só organiza o que a pessoa
 * informou: nada é sugerido nem calculado (Princípio X).
 */
class MedicationRepository(
    private val db: AppDatabase,
    private val selfCare: SelfCareRepository,
    private val time: TodayProvider,
) {
    private val dao = db.medicationDao()
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun dosesFor(date: LocalDate): Flow<List<DoseItem>> = combine(
        dao.observeMedications(),
        dao.observeSchedules(),
        dao.observeLogsOn(date),
        time.today,
    ) { meds, schedules, logs, today ->
        val byMed = schedules.groupBy { it.medicationId }
        meds.flatMap { med ->
            val versions = byMed[med.id].orEmpty().map { it.toVersion() }
            val deletedOn = med.deletedAt?.let(time::localDateOf)
            MedicationSchedule.dosesOn(date, versions, deletedOn).map { t ->
                DoseItem(
                    medicationId = med.id,
                    name = med.name,
                    time = t,
                    taken = logs.any { it.medicationId == med.id && it.time == t },
                    canMark = MedicationSchedule.canMark(date, today),
                )
            }
        }.sortedWith(compareBy({ it.time }, { it.name.lowercase() }))
    }

    suspend fun details(id: Long): MedicationDetails? {
        val med = dao.medication(id) ?: return null
        val current = dao.schedulesFor(id).lastOrNull() ?: return null
        return MedicationDetails(id, med.name, current.toInput())
    }

    suspend fun create(name: String, schedule: ScheduleInput): Result<Long> {
        validate(name, schedule)?.let { return Result.failure(IllegalArgumentException(it)) }
        return Result.success(
            db.withTransaction {
                val today = time.todayDate()
                val id = dao.insertMedication(MedicationEntity(name = name.trim(), createdAt = time.now()))
                dao.insertSchedule(schedule.toEntity(id, validFrom = today))
                id
            },
        )
    }

    /** Mudanças de agenda valem de hoje em diante; dias passados mantêm a versão anterior. */
    suspend fun update(id: Long, name: String, schedule: ScheduleInput): Result<Unit> {
        validate(name, schedule)?.let { return Result.failure(IllegalArgumentException(it)) }
        db.withTransaction {
            val med = dao.medication(id) ?: return@withTransaction
            if (med.name != name.trim()) dao.updateMedication(med.copy(name = name.trim()))
            val current = dao.schedulesFor(id).lastOrNull()
            if (current != null && current.toInput() == schedule.normalized()) return@withTransaction
            val today = time.todayDate()
            if (current != null) {
                if (current.validFrom == today) dao.deleteSchedule(current.id) else dao.closeSchedule(current.id, today.minusDays(1))
            }
            dao.insertSchedule(schedule.toEntity(id, validFrom = today))
        }
        return Result.success(Unit)
    }

    /** Some de hoje em diante; o histórico continua (FR-015). */
    suspend fun delete(id: Long) {
        dao.markDeleted(id, time.now())
    }

    /** Marca ou desmarca uma dose de hoje ou do passado; XP só para doses de hoje (FR-065). */
    suspend fun setTaken(medicationId: Long, date: LocalDate, doseTime: LocalTime, taken: Boolean): RewardOutcome? {
        val today = time.todayDate()
        if (!MedicationSchedule.canMark(date, today)) return null
        return db.withTransaction {
            if (taken) {
                dao.insertLog(MedicationLogEntity(medicationId = medicationId, date = date, time = doseTime, takenAt = time.now()))
                selfCare.grant(XpSource.DOSE, "dose:$medicationId:$date:${doseTime.format(timeFormat)}", date)
            } else {
                dao.deleteLog(medicationId, date, doseTime)
                null
            }
        }
    }

    private fun validate(name: String, s: ScheduleInput) =
        MedicationSchedule.validate(name, s.daysMask, s.times, s.startDate, s.endDate)

    private fun ScheduleInput.normalized() = copy(times = times.distinct().sorted())

    private fun ScheduleInput.toEntity(medicationId: Long, validFrom: LocalDate) = MedicationScheduleEntity(
        medicationId = medicationId,
        validFrom = validFrom,
        daysMask = daysMask,
        times = times.distinct().sorted().joinToString(",") { it.format(timeFormat) },
        startDate = startDate,
        endDate = endDate,
    )

    private fun MedicationScheduleEntity.parsedTimes() =
        times.split(",").filter { it.isNotBlank() }.map { LocalTime.parse(it, timeFormat) }

    private fun MedicationScheduleEntity.toVersion() =
        ScheduleVersion(validFrom, validTo, daysMask, parsedTimes(), startDate, endDate)

    private fun MedicationScheduleEntity.toInput() = ScheduleInput(daysMask, parsedTimes(), startDate, endDate)
}
