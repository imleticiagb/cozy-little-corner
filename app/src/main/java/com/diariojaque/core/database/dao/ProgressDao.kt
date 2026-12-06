package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.diariojaque.core.database.entity.ItemKind
import com.diariojaque.core.database.entity.PetStateEntity
import com.diariojaque.core.database.entity.UnlockedItemEntity
import com.diariojaque.core.database.entity.XpGrantEntity
import com.diariojaque.domain.gamification.XpSource
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ProgressDao {
    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_grant")
    fun observeTotalXp(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_grant")
    suspend fun totalXp(): Int

    @Query("SELECT * FROM xp_grant WHERE local_date = :date")
    suspend fun grantsOn(date: LocalDate): List<XpGrantEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM xp_grant WHERE source = :source AND source_key = :key)")
    suspend fun isGranted(source: XpSource, key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGrant(grant: XpGrantEntity): Long

    @Query("SELECT * FROM pet_state ORDER BY pet_id")
    fun observePets(): Flow<List<PetStateEntity>>

    @Query("SELECT * FROM pet_state ORDER BY pet_id")
    suspend fun pets(): List<PetStateEntity>

    @Query("SELECT * FROM pet_state WHERE pet_id = :id")
    suspend fun pet(id: Int): PetStateEntity?

    @Upsert
    suspend fun upsertPet(pet: PetStateEntity)

    @Update
    suspend fun updatePets(pets: List<PetStateEntity>)

    @Query("SELECT * FROM unlocked_item")
    fun observeItems(): Flow<List<UnlockedItemEntity>>

    @Query("SELECT * FROM unlocked_item WHERE item_id = :id")
    suspend fun item(id: String): UnlockedItemEntity?

    @Query("SELECT * FROM unlocked_item WHERE kind = :kind")
    suspend fun itemsOfKind(kind: ItemKind): List<UnlockedItemEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItems(items: List<UnlockedItemEntity>)

    @Query("UPDATE unlocked_item SET placed_x = :x, placed_y = :y WHERE item_id = :id")
    suspend fun placeItem(id: String, x: Float?, y: Float?)
}
