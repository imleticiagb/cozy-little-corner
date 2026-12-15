package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.diariojaque.core.database.entity.SyncKind
import com.diariojaque.core.database.entity.SyncRefEntity
import java.time.Instant

/** Spec 004 (ADR 0015): referências de sincronização. */
@Dao
interface SyncRefDao {
    @Query("SELECT * FROM sync_ref WHERE kind = :kind AND local_id = :localId")
    suspend fun find(kind: SyncKind, localId: String): SyncRefEntity?

    @Query("SELECT * FROM sync_ref WHERE sync_id = :syncId")
    suspend fun bySyncId(syncId: String): SyncRefEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ref: SyncRefEntity)

    @Query("SELECT * FROM sync_ref WHERE updated_at > :since ORDER BY updated_at")
    suspend fun changedSince(since: Instant): List<SyncRefEntity>

    @Query("SELECT * FROM sync_ref")
    suspend fun all(): List<SyncRefEntity>

    @Query("SELECT COUNT(*) FROM sync_ref WHERE kind = :kind")
    suspend fun count(kind: SyncKind): Int

    /** Tombstones confirmados ou antigos (data-model.md §1: até 90 dias). */
    @Query("DELETE FROM sync_ref WHERE deleted = 1 AND updated_at < :before")
    suspend fun purgeDeleted(before: Instant): Int
}
