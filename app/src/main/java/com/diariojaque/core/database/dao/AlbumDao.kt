package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.diariojaque.core.database.entity.AlbumEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** Álbuns (spec 003 data-model.md §2). Busca e filtros finos ficam em `AlbumFilter` (domínio). */
@Dao
interface AlbumDao {
    @Insert
    suspend fun insert(album: AlbumEntity): Long

    @Update
    suspend fun update(album: AlbumEntity)

    @Query("SELECT * FROM album WHERE id = :id")
    suspend fun album(id: Long): AlbumEntity?

    @Query("SELECT * FROM album WHERE deleted_at IS NULL ORDER BY updated_at DESC")
    fun observeVisible(): Flow<List<AlbumEntity>>

    @Query(
        """
        SELECT * FROM album WHERE deleted_at IS NULL
          AND ((title_normalized = :titleNormalized AND artist_normalized = :artistNormalized)
               OR (:musicBrainzRef IS NOT NULL AND lastfm_ref = :musicBrainzRef))
        LIMIT 1
        """,
    )
    suspend fun findDuplicate(titleNormalized: String, artistNormalized: String, musicBrainzRef: String?): AlbumEntity?

    @Query("UPDATE album SET deleted_at = :at WHERE id = :id")
    suspend fun markDeleted(id: Long, at: Instant)

    @Query("UPDATE album SET deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("SELECT * FROM album WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun deletedBefore(before: Instant): List<AlbumEntity>

    @Query("DELETE FROM album WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeDeleted(before: Instant): Int
}
