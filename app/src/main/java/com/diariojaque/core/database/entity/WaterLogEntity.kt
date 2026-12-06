package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** data-model.md §2 WaterLogEntity: total do dia e a meta vigente naquele dia. */
@Entity(tableName = "water_day")
data class WaterLogEntity(
    @PrimaryKey val date: LocalDate,
    @ColumnInfo(name = "total_ml") val totalMl: Int,
    @ColumnInfo(name = "goal_ml") val goalMl: Int,
)
