package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diariojaque.domain.diary.DiaryEntryType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** data-model.md §5 DiaryEntryEntity. */
@Entity(tableName = "diary_entry", indices = [Index("effective_date")])
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: DiaryEntryType,
    val title: String,
    val body: String? = null,
    val notebook: String? = null,
    val date: LocalDate? = null,
    /** Só lembretes; exige [date]. */
    val time: LocalTime? = null,
    @ColumnInfo(name = "created_date") val createdDate: LocalDate,
    @ColumnInfo(name = "effective_date") val effectiveDate: LocalDate,
    val completed: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant? = null,
)

/** data-model.md §5 DiaryChecklistItemEntity. */
@Entity(
    tableName = "diary_checklist_item",
    foreignKeys = [ForeignKey(DiaryEntryEntity::class, ["id"], ["entry_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("entry_id")],
)
data class DiaryChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "entry_id") val entryId: Long,
    val text: String,
    val position: Int,
    val done: Boolean = false,
)

/** Registro com a contagem de itens, para "Concluídos" e para o resumo da lista. */
data class DiaryEntryWithCounts(
    @Embedded val entry: DiaryEntryEntity,
    @ColumnInfo(name = "item_count") val itemCount: Int,
    @ColumnInfo(name = "done_count") val doneCount: Int,
)
