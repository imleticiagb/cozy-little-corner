package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * Cenário da migração 4 → 5 (spec 004, ADR 0015): os dados da v4 ficam iguais e cada registro
 * sincronizável ganha uma linha em `sync_ref`; diário e medicamentos, nenhuma.
 */
object Migration4To5Checks {
    private const val NOW = 1_700_000_000_000L

    fun run(helper: MigrationTestHelper, name: String) {
        helper.createDatabase(name, 4).use { v4 ->
            v4.execSQL("INSERT INTO water_day (date, total_ml, goal_ml) VALUES ('2026-12-01', 1200, 2000)")
            v4.execSQL("INSERT INTO meal (id, description, type, date, time, created_at, deleted_at) VALUES (1, 'sopa', 'LUNCH', '2026-12-01', '12:00', 10, NULL)")
            v4.execSQL("INSERT INTO meal (id, description, type, date, time, created_at, deleted_at) VALUES (2, 'apagada', 'LUNCH', '2026-12-01', '12:00', 10, 20)")
            v4.execSQL(
                "INSERT INTO media_item (id, title, title_normalized, category, status, favorite, created_at, updated_at, synopsis, tmdb_ref) " +
                    "VALUES (1, 'Mushi-Shi', 'mushi-shi', 'ANIME', 'WATCHING', 0, 1, 2, NULL, NULL)",
            )
            v4.execSQL("INSERT INTO listen (id, track, artist, artist_normalized, album, duration_ms, listened_at) VALUES (1, 'Ivy', 'Frank Ocean', 'frank ocean', 'Blonde', 249000, 5)")
            v4.execSQL("INSERT INTO xp_grant (id, source, source_key, local_date, amount, granted_at) VALUES (1, 'WATER', 'water:2026-12-01:1', '2026-12-01', 10, 5)")
            v4.execSQL("INSERT INTO pet_state (pet_id, name, unlocked_at, unlock_announced, mood, hunger, affection, rest, decay_anchor_at) VALUES (1, 'Musgo', 1, 1, 75, 75, 75, 75, 1)")
            v4.execSQL("INSERT INTO unlocked_item (item_id, kind, unlocked_at, placed_x, placed_y) VALUES ('room_xp_rug', 'ROOM', 1, 0.3, 0.9)")
            v4.execSQL(
                "INSERT INTO diary_entry (id, type, title, body, notebook, date, time, created_date, effective_date, completed, created_at, updated_at) " +
                    "VALUES (1, 'NOTE', 'segredo', 'só no aparelho', NULL, NULL, NULL, '2026-12-01', '2026-12-01', 0, 1, 1)",
            )
        }
        helper.runMigrationsAndValidate(name, 5, true, Migration4To5 { NOW }).use { db ->
            db.query("SELECT total_ml FROM water_day").use { c -> c.moveToFirst(); assertEquals(1200, c.getInt(0)) }
            val refs = mutableMapOf<String, MutableList<Pair<String, String>>>()
            db.query("SELECT kind, local_id, sync_id, updated_at, deleted FROM sync_ref").use { c ->
                while (c.moveToNext()) {
                    refs.getOrPut(c.getString(0)) { mutableListOf() } += c.getString(1) to c.getString(2)
                    assertEquals(NOW, c.getLong(3))
                    assertEquals(0, c.getInt(4))
                }
            }
            assertEquals(listOf("2026-12-01" to "WATER:2026-12-01"), refs["WATER"])
            assertEquals(listOf("1"), refs["MEAL"]!!.map { it.first }) // a apagada fica de fora
            assertEquals(36, refs["MEDIA"]!!.single().second.length) // UUID
            assertEquals(1, refs["LISTEN"]!!.size)
            assertEquals(listOf("WATER:water:2026-12-01:1" to "XP:WATER:water:2026-12-01:1"), refs["XP"])
            assertEquals("PET:1", refs["PET"]!!.single().second)
            assertEquals("ROOM_ITEM:room_xp_rug", refs["ROOM_ITEM"]!!.single().second)
            assertTrue("diário e medicamentos nunca têm referência", refs.keys.none { it.startsWith("DIARY") || it.startsWith("MEDICATION") })
            assertEquals(setOf("WATER", "MEAL", "MEDIA", "LISTEN", "XP", "PET", "ROOM_ITEM"), refs.keys)
        }
    }
}
