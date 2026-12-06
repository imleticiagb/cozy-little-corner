package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.diariojaque.core.database.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_day WHERE date = :date")
    fun observeDay(date: LocalDate): Flow<WaterLogEntity?>

    @Query("SELECT * FROM water_day WHERE date = :date")
    suspend fun day(date: LocalDate): WaterLogEntity?

    @Upsert
    suspend fun upsert(day: WaterLogEntity)

    @Query("SELECT * FROM water_day ORDER BY date DESC")
    fun observeHistory(): Flow<List<WaterLogEntity>>
}
