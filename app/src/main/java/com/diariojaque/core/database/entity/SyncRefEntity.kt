package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import java.time.Instant

/**
 * Spec 004 data-model.md §1 `SyncRefEntity`: identidade estável de cada registro sincronizável
 * entre aparelhos e marca de apagado (ADR 0015). Diário e medicamentos nunca têm linha aqui.
 */
@Entity(
    tableName = "sync_ref",
    primaryKeys = ["kind", "local_id"],
    indices = [Index(value = ["sync_id"], unique = true)],
)
data class SyncRefEntity(
    val kind: SyncKind,
    @ColumnInfo(name = "local_id") val localId: String,
    @ColumnInfo(name = "sync_id") val syncId: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    val deleted: Boolean = false,
)

/**
 * O que pode ir para a conta (spec 004 FR-330). Lista fechada: não existe valor para diário nem
 * para medicamentos (FR-331), e um teste de arquitetura confere isso.
 */
enum class SyncKind(val naturalKey: Boolean) {
    WATER(true), MEAL(false), MEDIA(false), ALBUM(false), LISTEN(false), XP(true), PET(true), ROOM_ITEM(true), PREFS(true);

    /** `sync_id` de um registro novo: chave natural (`KIND:id`) ou UUID. */
    fun newSyncId(localId: String): String = if (naturalKey) "$name:$localId" else java.util.UUID.randomUUID().toString()
}
