package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.diariojaque.core.database.entity.MediaItemEntity
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface MediaDao {
    @Insert
    suspend fun insert(item: MediaItemEntity): Long

    @Update
    suspend fun update(item: MediaItemEntity)

    @Query("SELECT * FROM media_item WHERE id = :id")
    suspend fun item(id: Long): MediaItemEntity?

    /**
     * Busca e filtros combinados (FR-039, FR-040; research.md §R19). Listas vazias desativam o
     * filtro correspondente via `anyCategory`/`anyStatus`.
     */
    @Query(
        """
        SELECT * FROM media_item
        WHERE deleted_at IS NULL
          AND (:text = '' OR title_normalized LIKE '%' || :text || '%')
          AND (:anyCategory OR category IN (:categories))
          AND (:anyStatus OR status IN (:statuses))
          AND (NOT :onlyFavorites OR favorite)
        ORDER BY updated_at DESC
        """,
    )
    fun observe(
        text: String,
        anyCategory: Boolean,
        categories: List<MediaCategory>,
        anyStatus: Boolean,
        statuses: List<WatchStatus>,
        onlyFavorites: Boolean,
    ): Flow<List<MediaItemEntity>>

    @Query("UPDATE media_item SET deleted_at = :at WHERE id = :id")
    suspend fun markDeleted(id: Long, at: Instant)

    @Query("UPDATE media_item SET deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("SELECT * FROM media_item WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun deletedBefore(before: Instant): List<MediaItemEntity>

    @Query("DELETE FROM media_item WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeDeleted(before: Instant): Int

    @Query("SELECT cover_local_path FROM media_item WHERE cover_local_path IS NOT NULL")
    suspend fun allLocalCovers(): List<String>

    /** Obra não excluída com a mesma referência do TMDB (aviso de repetido, spec 003). */
    @Query("SELECT * FROM media_item WHERE deleted_at IS NULL AND tmdb_ref = :ref LIMIT 1")
    suspend fun findByTmdbRef(ref: String): MediaItemEntity?
}
