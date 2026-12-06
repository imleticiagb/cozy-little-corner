package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diariojaque.domain.meals.MealType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** data-model.md §3 MealEntity. */
@Entity(tableName = "meal", indices = [Index("date")])
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val description: String,
    val type: MealType,
    val date: LocalDate,
    val time: LocalTime,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant? = null,
)
