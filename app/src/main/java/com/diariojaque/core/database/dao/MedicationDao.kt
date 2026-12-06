package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.diariojaque.core.database.entity.MedicationEntity
import com.diariojaque.core.database.entity.MedicationLogEntity
import com.diariojaque.core.database.entity.MedicationScheduleEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Dao
interface MedicationDao {
    @Insert
    suspend fun insertMedication(medication: MedicationEntity): Long

    @Update
    suspend fun updateMedication(medication: MedicationEntity)

    @Query("SELECT * FROM medication WHERE id = :id")
    suspend fun medication(id: Long): MedicationEntity?

    /** Todos, inclusive excluídos: o histórico de dias passados depende deles (FR-015). */
    @Query("SELECT * FROM medication ORDER BY name COLLATE NOCASE")
    fun observeMedications(): Flow<List<MedicationEntity>>

    @Query("UPDATE medication SET deleted_at = :at WHERE id = :id")
    suspend fun markDeleted(id: Long, at: Instant)

    @Insert
    suspend fun insertSchedule(schedule: MedicationScheduleEntity): Long

    @Query("SELECT * FROM medication_schedule ORDER BY valid_from")
    fun observeSchedules(): Flow<List<MedicationScheduleEntity>>

    @Query("SELECT * FROM medication_schedule WHERE medication_id = :medicationId ORDER BY valid_from")
    suspend fun schedulesFor(medicationId: Long): List<MedicationScheduleEntity>

    @Query("UPDATE medication_schedule SET valid_to = :validTo WHERE id = :id")
    suspend fun closeSchedule(id: Long, validTo: LocalDate)

    @Query("DELETE FROM medication_schedule WHERE id = :id")
    suspend fun deleteSchedule(id: Long)

    @Query("SELECT * FROM medication_log WHERE date = :date")
    fun observeLogsOn(date: LocalDate): Flow<List<MedicationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: MedicationLogEntity): Long

    @Query("DELETE FROM medication_log WHERE medication_id = :medicationId AND date = :date AND time = :time")
    suspend fun deleteLog(medicationId: Long, date: LocalDate, time: LocalTime)
}
