package com.diariojaque.core.database

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Mantém `sync_ref` em dia com triggers do SQLite (spec 004 T017, ADR 0015): toda escrita nas
 * tabelas sincronizáveis atualiza a referência, venha de onde vier (repositórios, decaimento do
 * bichinho, limpeza de excluídos). Diário e medicamentos não têm trigger: nada deles chega aqui.
 * O XP ganho ao escrever no diário ou tomar remédio é progresso (sem conteúdo); na nuvem, a chave
 * dessas fontes vai embaralhada (spec 004 T049).
 *
 * Só usa SQL que o SQLite do Android 8 entende (sem `ON CONFLICT DO UPDATE` nem `unixepoch`).
 */
object SyncTriggers {
    /** Agora em milissegundos, como o conversor de `Instant` do Room. */
    private const val NOW = "CAST((julianday('now') - 2440587.5) * 86400000 AS INTEGER)"
    private const val UUID = "lower(hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-' || hex(randomblob(2)) || '-' || " +
        "hex(randomblob(2)) || '-' || hex(randomblob(6)))"

    private data class Table(
        val name: String,
        val kind: String,
        /** Expressão do id local sobre a linha (`NEW` ou `OLD`). */
        val id: (String) -> String,
        val natural: Boolean,
        /** Coluna de exclusão reversível, se houver. */
        val softDelete: Boolean = false,
    )

    private val tables = listOf(
        Table("water_day", "WATER", { "$it.date" }, natural = true),
        Table("meal", "MEAL", { "CAST($it.id AS TEXT)" }, natural = false, softDelete = true),
        Table("media_item", "MEDIA", { "CAST($it.id AS TEXT)" }, natural = false, softDelete = true),
        Table("album", "ALBUM", { "CAST($it.id AS TEXT)" }, natural = false, softDelete = true),
        Table("listen", "LISTEN", { "CAST($it.id AS TEXT)" }, natural = false),
        Table("xp_grant", "XP", { "$it.source || ':' || $it.source_key" }, natural = true),
        Table("pet_state", "PET", { "CAST($it.pet_id AS TEXT)" }, natural = true),
        Table("unlocked_item", "ROOM_ITEM", { "$it.item_id" }, natural = true),
    )

    /** Tabelas que têm trigger; usado pelo teste de arquitetura. */
    val syncedTables: Set<String> get() = tables.map { it.name }.toSet()

    fun install(db: SupportSQLiteDatabase) {
        tables.forEach { t ->
            val newId = t.id("NEW")
            val syncId = if (t.natural) "'${t.kind}:' || $newId" else UUID
            val deletedNew = if (t.softDelete) "(NEW.deleted_at IS NOT NULL)" else "0"
            fun touch(name: String, event: String) = db.execSQL(
                "CREATE TRIGGER IF NOT EXISTS `sync_${t.name}_$name` AFTER $event ON `${t.name}` BEGIN " +
                    // Sem "OR IGNORE": dentro de trigger ele herda o modo do comando de fora (REPLACE,
                    // ABORT…). O NOT EXISTS evita qualquer conflito.
                    "INSERT INTO sync_ref (kind, local_id, sync_id, updated_at, deleted) " +
                    "SELECT '${t.kind}', $newId, $syncId, $NOW, $deletedNew " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sync_ref WHERE kind = '${t.kind}' AND local_id = $newId); " +
                    "UPDATE sync_ref SET updated_at = $NOW, deleted = $deletedNew " +
                    "WHERE kind = '${t.kind}' AND local_id = $newId; END",
            )
            touch("insert", "INSERT")
            touch("update", "UPDATE")
            db.execSQL(
                "CREATE TRIGGER IF NOT EXISTS `sync_${t.name}_delete` AFTER DELETE ON `${t.name}` BEGIN " +
                    "UPDATE sync_ref SET updated_at = $NOW, deleted = 1 " +
                    "WHERE kind = '${t.kind}' AND local_id = ${t.id("OLD")}; END",
            )
        }
    }

    /** Cria os triggers num banco novo (o Room não cria triggers a partir das entidades). */
    val callback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) = install(db)
        override fun onOpen(db: SupportSQLiteDatabase) = install(db)
    }
}
