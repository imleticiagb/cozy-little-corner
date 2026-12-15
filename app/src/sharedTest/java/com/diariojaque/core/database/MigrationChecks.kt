package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import com.diariojaque.domain.pixel.RoomLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

/**
 * Cenário da migração 1 → 2 (SC-103, FR-119a, FR-123, FR-124a), usado pelo teste instrumentado
 * e pelo Robolectric: banco v1 com roupas vestidas, decoração colocada, nome padrão e nome
 * personalizado → v2 sem perder XP, desbloqueios, datas, âncoras nem nomes.
 */
object MigrationChecks {
    private const val NOW = 1_765_000_000_000L

    fun run(helper: MigrationTestHelper, name: String) {
        helper.createDatabase(name, 1).use { v1 ->
            v1.execSQL("INSERT INTO xp_grant (source, source_key, local_date, amount, granted_at) VALUES ('DOSE', 'a', '2026-12-01', 15, 1), ('DIARY', 'b', '2026-12-01', 10, 2)")
            // Musgo (padrão), Lume renomeado, Nanquim bloqueado.
            v1.execSQL(
                "INSERT INTO pet_state VALUES " +
                    "(1, 'Musgo', 100, 1, 60, 55, 70, 80, 1000, 'wardrobe_flower_crown', 'wardrobe_knit_scarf', NULL), " +
                    "(2, 'Pipoca', 200, 0, 75, 75, 75, 75, 2000, NULL, NULL, 'wardrobe_moss_sweater'), " +
                    "(3, 'Nanquim', NULL, 1, 75, 75, 75, 75, 3000, NULL, NULL, NULL)",
            )
            v1.execSQL(
                "INSERT INTO unlocked_item VALUES " +
                    "('decor_moon_lamp', 'DECOR', 11, 0.14, 0.62), " +
                    "('decor_drawing_line', 'DECOR', 12, 0.5, 0.3), " +
                    "('decor_patch_cushion', 'DECOR', 13, NULL, NULL), " +
                    "('wardrobe_flower_crown', 'WARDROBE', 14, NULL, NULL), " +
                    "('wardrobe_knit_scarf', 'WARDROBE', 15, NULL, NULL)",
            )
        }

        val v2 = helper.runMigrationsAndValidate(name, 2, true, Migration1To2 { NOW })
        v2.use { db -> check(db) }
    }

    private fun check(db: SupportSQLiteDatabase) {
        db.query("SELECT COUNT(*), SUM(amount) FROM xp_grant").use { c ->
            c.moveToFirst(); assertEquals(2, c.getInt(0)); assertEquals(25, c.getInt(1))
        }
        val pets = rows(db, "SELECT pet_id, name, unlocked_at, unlock_announced, mood, hunger, affection, rest, decay_anchor_at FROM pet_state ORDER BY pet_id")
        assertEquals(listOf(1, 2, 3, 11, 12, 13), pets.map { (it[0] as Long).toInt() })
        assertEquals(listOf<Any?>(1L, "Musgo", 100L, 1L, 60L, 55L, 70L, 80L, 1000L), pets[0])
        assertEquals(listOf<Any?>(2L, "Pipoca", 200L, 0L, 75L, 75L, 75L, 75L, 2000L), pets[1])
        assertEquals(listOf<Any?>(3L, "Nanquim", null, 1L, 75L, 75L, 75L, 75L, 3000L), pets[2])
        assertEquals(listOf<Any?>(11L, "Seixo", null, 1L, 75L, 75L, 75L, 75L, NOW), pets[3])
        assertEquals("Ramo", pets[5][1])

        val items = rows(db, "SELECT item_id, kind, unlocked_at, placed_x, placed_y FROM unlocked_item ORDER BY unlocked_at")
            .associateBy { it[0] as String }
        assertEquals(5, items.size)
        assertTrue(items.values.all { it[1] == "ROOM" })
        assertEquals(listOf(11L, 12L, 13L, 14L, 15L), items.values.map { it[2] })
        val candles = items.getValue("room_xp_candles")
        assertEquals(0.14, candles[3] as Double, 1e-5)
        // As velas ficam na parede (na prateleira), então vão para o pé da parede.
        assertEquals(RoomLayout.wall.bottom / 256.0, candles[4] as Double, 1e-5)
        val rose = items.getValue("room_xp_rose_frame") // de parede: vai para a parede
        assertEquals(RoomLayout.wall.bottom / 256.0, rose[4] as Double, 1e-5)
        assertNull(items.getValue("room_xp_side_table")[3])
        assertNull(items.getValue("room_lv_ranunculus")[3])
        assertNull(items.getValue("room_lv_heart_frame")[4])
    }

    private fun rows(db: SupportSQLiteDatabase, sql: String): List<List<Any?>> = buildList {
        db.query(sql).use { c ->
            while (c.moveToNext()) {
                add(List(c.columnCount) { i ->
                    when (c.getType(i)) {
                        android.database.Cursor.FIELD_TYPE_NULL -> null
                        android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                        android.database.Cursor.FIELD_TYPE_FLOAT -> c.getDouble(i)
                        else -> c.getString(i)
                    }
                })
            }
        }
    }
}
