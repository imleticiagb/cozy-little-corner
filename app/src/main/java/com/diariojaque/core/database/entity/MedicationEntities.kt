package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** data-model.md §1 MedicationEntity. `deleted_at` oculta hoje/futuro e preserva o histórico. */
@Entity(tableName = "medication")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant? = null,
)

/** data-model.md §1 MedicationScheduleEntity: versões da agenda. */
@Entity(
    tableName = "medication_schedule",
    foreignKeys = [ForeignKey(MedicationEntity::class, ["id"], ["medication_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("medication_id")],
)
data class MedicationScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    @ColumnInfo(name = "valid_from") val validFrom: LocalDate,
    @ColumnInfo(name = "valid_to") val validTo: LocalDate? = null,
    @ColumnInfo(name = "days_mask") val daysMask: Int,
    /** Horários `HH:MM` separados por vírgula, ordenados e sem repetição. */
    val times: String,
    @ColumnInfo(name = "start_date") val startDate: LocalDate,
    @ColumnInfo(name = "end_date") val endDate: LocalDate? = null,
)

/** data-model.md §1 MedicationLogEntity: a linha existir = dose tomada. */
@Entity(
    tableName = "medication_log",
    foreignKeys = [ForeignKey(MedicationEntity::class, ["id"], ["medication_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["medication_id", "date", "time"], unique = true), Index("date")],
)
data class MedicationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    val date: LocalDate,
    val time: LocalTime,
    @ColumnInfo(name = "taken_at") val takenAt: Instant,
)
