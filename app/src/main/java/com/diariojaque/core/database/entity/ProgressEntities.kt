package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diariojaque.domain.gamification.XpSource
import java.time.Instant
import java.time.LocalDate

/** data-model.md §6 XpGrantEntity: nunca apagada nem alterada (FR-064). */
@Entity(
    tableName = "xp_grant",
    indices = [Index(value = ["source", "source_key"], unique = true), Index(value = ["local_date", "source"])],
)
data class XpGrantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: XpSource,
    @ColumnInfo(name = "source_key") val sourceKey: String,
    @ColumnInfo(name = "local_date") val localDate: LocalDate,
    val amount: Int,
    @ColumnInfo(name = "granted_at") val grantedAt: Instant,
)

/** data-model.md §6 PetStateEntity (spec 002: sem colunas de roupa; `pet_id` 1–13). */
@Entity(tableName = "pet_state")
data class PetStateEntity(
    @PrimaryKey @ColumnInfo(name = "pet_id") val petId: Int,
    val name: String,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Instant? = null,
    @ColumnInfo(name = "unlock_announced") val unlockAnnounced: Boolean = false,
    val mood: Int,
    val hunger: Int,
    val affection: Int,
    val rest: Int,
    @ColumnInfo(name = "decay_anchor_at") val decayAnchorAt: Instant,
)

/** Todos os itens liberados são itens do quarto (spec 002, data-model.md `UnlockedItemEntity.kind`). */
enum class ItemKind { ROOM }

/**
 * data-model.md §6 UnlockedItemEntity. `placed_x`/`placed_y` são frações 0..1 da largura e da
 * altura do quarto (144 × 256 px), dentro da área do item; `null` = guardado.
 */
@Entity(tableName = "unlocked_item")
data class UnlockedItemEntity(
    @PrimaryKey @ColumnInfo(name = "item_id") val itemId: String,
    val kind: ItemKind,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Instant,
    @ColumnInfo(name = "placed_x") val placedX: Float? = null,
    @ColumnInfo(name = "placed_y") val placedY: Float? = null,
)
