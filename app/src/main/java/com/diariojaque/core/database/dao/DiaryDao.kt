package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.diariojaque.core.database.entity.DiaryChecklistItemEntity
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.database.entity.DiaryEntryWithCounts
import com.diariojaque.domain.diary.DiaryEntryType
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Dao
interface DiaryDao {
    @Insert
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Update
    suspend fun update(entry: DiaryEntryEntity)

    @Query("SELECT * FROM diary_entry WHERE id = :id")
    suspend fun entry(id: Long): DiaryEntryEntity?

    /** Registros com contagem de itens; `day` nulo = todos os dias (FR-054). */
    @Transaction
    @Query(
        """
        SELECT e.*,
          (SELECT COUNT(*) FROM diary_checklist_item i WHERE i.entry_id = e.id) AS item_count,
          (SELECT COUNT(*) FROM diary_checklist_item i WHERE i.entry_id = e.id AND i.done) AS done_count
        FROM diary_entry e
        WHERE e.deleted_at IS NULL AND (:day IS NULL OR e.effective_date = :day)
        ORDER BY e.effective_date DESC, e.created_at DESC
        """,
    )
    fun observeEntries(day: LocalDate?): Flow<List<DiaryEntryWithCounts>>

    /** Dias com pelo menos um registro no intervalo (ponto do calendário, FR-057). */
    @Query("SELECT DISTINCT effective_date FROM diary_entry WHERE deleted_at IS NULL AND effective_date BETWEEN :from AND :to")
    fun observeDaysWithEntries(from: LocalDate, to: LocalDate): Flow<List<LocalDate>>

    @Query("SELECT DISTINCT notebook FROM diary_entry WHERE notebook IS NOT NULL AND deleted_at IS NULL ORDER BY notebook COLLATE NOCASE")
    fun observeNotebooks(): Flow<List<String>>

    /** Lembretes do dia para o resumo da tela inicial (FR-002). */
    @Query("SELECT * FROM diary_entry WHERE deleted_at IS NULL AND type = :type AND effective_date = :date ORDER BY time")
    fun observeRemindersOn(date: LocalDate, type: DiaryEntryType = DiaryEntryType.REMINDER): Flow<List<DiaryEntryEntity>>

    /** Lembretes com hora, não concluídos, de hoje em diante: para reagendar alarmes. */
    @Query(
        "SELECT * FROM diary_entry WHERE deleted_at IS NULL AND type = :type AND NOT completed " +
            "AND date IS NOT NULL AND time IS NOT NULL AND date >= :from",
    )
    suspend fun pendingReminders(from: LocalDate, type: DiaryEntryType = DiaryEntryType.REMINDER): List<DiaryEntryEntity>

    @Query("UPDATE diary_entry SET deleted_at = :at WHERE id = :id")
    suspend fun markDeleted(id: Long, at: Instant)

    @Query("UPDATE diary_entry SET deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM diary_entry WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeDeleted(before: Instant): Int

    @Query("SELECT * FROM diary_checklist_item WHERE entry_id = :entryId ORDER BY position")
    fun observeItems(entryId: Long): Flow<List<DiaryChecklistItemEntity>>

    /** Itens de todas as listas não excluídas, para mostrar as listas como to-do no Diário. */
    @Query(
        "SELECT i.* FROM diary_checklist_item i JOIN diary_entry e ON e.id = i.entry_id " +
            "WHERE e.deleted_at IS NULL ORDER BY i.entry_id, i.position",
    )
    fun observeVisibleItems(): Flow<List<DiaryChecklistItemEntity>>

    @Query("SELECT * FROM diary_checklist_item WHERE entry_id = :entryId ORDER BY position")
    suspend fun items(entryId: Long): List<DiaryChecklistItemEntity>

    @Query("SELECT * FROM diary_checklist_item WHERE id = :id")
    suspend fun item(id: Long): DiaryChecklistItemEntity?

    @Insert
    suspend fun insertItems(items: List<DiaryChecklistItemEntity>): List<Long>

    @Update
    suspend fun updateItem(item: DiaryChecklistItemEntity)

    @Query("DELETE FROM diary_checklist_item WHERE entry_id = :entryId")
    suspend fun deleteItems(entryId: Long)
}
