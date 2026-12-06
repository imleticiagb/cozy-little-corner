package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.diariojaque.core.database.entity.MealEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Dao
interface MealDao {
    @Insert
    suspend fun insert(meal: MealEntity): Long

    @Update
    suspend fun update(meal: MealEntity)

    @Query("SELECT * FROM meal WHERE id = :id")
    suspend fun meal(id: Long): MealEntity?

    /** Histórico: dia mais recente primeiro, dentro do dia por horário. */
    @Query("SELECT * FROM meal WHERE deleted_at IS NULL ORDER BY date DESC, time ASC")
    fun observeAll(): Flow<List<MealEntity>>

    @Query("SELECT * FROM meal WHERE deleted_at IS NULL AND date = :date ORDER BY time ASC")
    fun observeOn(date: LocalDate): Flow<List<MealEntity>>

    @Query("UPDATE meal SET deleted_at = :at WHERE id = :id")
    suspend fun markDeleted(id: Long, at: Instant)

    @Query("UPDATE meal SET deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM meal WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeDeleted(before: Instant): Int
}
