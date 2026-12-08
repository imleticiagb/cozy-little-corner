package com.diariojaque.core.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.diariojaque.domain.gamification.PetCatalog
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.pixel.RoomBounds

/**
 * Versão 1 → 2 (spec 002, research.md §R7, ADR 0010). Nada de XP é tocado.
 *
 * - `pet_state` perde as colunas de roupa; todos os outros campos são copiados como estão,
 *   e o nome padrão antigo de cada posição passa a ser o nome padrão novo.
 * - Bichinhos 11–13 entram bloqueados.
 * - `unlocked_item`: ids antigos → itens do quarto, `kind = ROOM`, posições convertidas para o
 *   quarto (dentro da área do item); itens vindos de roupas ficam guardados.
 */
val MIGRATION_1_2: Migration = Migration1To2 { System.currentTimeMillis() }

class Migration1To2(private val nowMillis: () -> Long) : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        migratePets(db)
        migrateItems(db)
    }

    private fun migratePets(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `pet_state_new` (`pet_id` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
                "`unlocked_at` INTEGER, `unlock_announced` INTEGER NOT NULL, `mood` INTEGER NOT NULL, " +
                "`hunger` INTEGER NOT NULL, `affection` INTEGER NOT NULL, `rest` INTEGER NOT NULL, " +
                "`decay_anchor_at` INTEGER NOT NULL, PRIMARY KEY(`pet_id`))",
        )
        db.execSQL(
            "INSERT INTO `pet_state_new` (pet_id, name, unlocked_at, unlock_announced, mood, hunger, affection, rest, decay_anchor_at) " +
                "SELECT pet_id, name, unlocked_at, unlock_announced, mood, hunger, affection, rest, decay_anchor_at FROM `pet_state`",
        )
        db.execSQL("DROP TABLE `pet_state`")
        db.execSQL("ALTER TABLE `pet_state_new` RENAME TO `pet_state`")

        PetCatalog.legacyDefaultNames.forEachIndexed { index, oldName ->
            val newName = PetCatalog.pet(index + 1).defaultName
            if (newName != oldName) {
                db.execSQL("UPDATE pet_state SET name = ? WHERE pet_id = ? AND name = ?", arrayOf<Any>(newName, index + 1, oldName))
            }
        }

        val now = nowMillis()
        PetCatalog.pets.filter { it.id > PetCatalog.legacyDefaultNames.size }.forEach { def ->
            val row = ContentValues().apply {
                put("pet_id", def.id)
                put("name", def.defaultName)
                putNull("unlocked_at")
                put("unlock_announced", 1)
                put("mood", PetVitals.START)
                put("hunger", PetVitals.START)
                put("affection", PetVitals.START)
                put("rest", PetVitals.START)
                put("decay_anchor_at", now)
            }
            db.insert("pet_state", SQLiteDatabase.CONFLICT_IGNORE, row)
        }
    }

    private fun migrateItems(db: SupportSQLiteDatabase) {
        data class Old(val id: String, val x: Double?, val y: Double?)
        val rows = buildList {
            db.query("SELECT item_id, placed_x, placed_y FROM unlocked_item").use { c ->
                while (c.moveToNext()) {
                    add(Old(c.getString(0), if (c.isNull(1)) null else c.getDouble(1), if (c.isNull(2)) null else c.getDouble(2)))
                }
            }
        }
        rows.forEach { old ->
            val newId = RoomCatalog.legacyIds[old.id] ?: old.id
            val def = RoomCatalog.item(newId)
            val position = if (old.id.startsWith("decor_") && old.x != null && old.y != null && def != null) {
                val (fx, fy) = RoomBounds.fromLegacySquare(old.x.toFloat(), old.y.toFloat())
                RoomBounds.clamp(def.area, fx, fy)
            } else {
                null
            }
            val values = ContentValues().apply {
                put("item_id", newId)
                put("kind", "ROOM")
                if (position == null) {
                    putNull("placed_x"); putNull("placed_y")
                } else {
                    put("placed_x", position.first); put("placed_y", position.second)
                }
            }
            db.update("unlocked_item", SQLiteDatabase.CONFLICT_REPLACE, values, "item_id = ?", arrayOf(old.id))
        }
    }

}
