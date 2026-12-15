package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * Cenário da migração 2 → 3 (spec 003 T023): obras da versão 2 continuam iguais, com sinopse e
 * referência do TMDB nulas, e a tabela `album` nasce vazia com seus índices.
 */
object Migration2To3Checks {
    fun run(helper: MigrationTestHelper, name: String) {
        helper.createDatabase(name, 2).use { v2 ->
            v2.execSQL(
                "INSERT INTO media_item (id, title, title_normalized, category, status, cover_local_path, cover_url, " +
                    "season, episode, notes, rating, favorite, created_at, updated_at, deleted_at) VALUES " +
                    "(1, 'Mushishi', 'mushishi', 'ANIME', 'WATCHING', NULL, 'https://exemplo.org/c.jpg', 1, 7, 'lindo', 5, 1, 10, 20, NULL), " +
                    "(2, 'Dark', 'dark', 'SERIES', 'FINISHED', 'covers/a.jpg', NULL, NULL, NULL, NULL, NULL, 0, 30, 40, 50)",
            )
        }
        helper.runMigrationsAndValidate(name, 3, true, MIGRATION_2_3).use { check(it) }
    }

    private fun check(db: SupportSQLiteDatabase) {
        val rows = mutableListOf<List<Any?>>()
        db.query(
            "SELECT id, title, category, status, cover_local_path, cover_url, season, episode, notes, rating, favorite, " +
                "created_at, updated_at, deleted_at, synopsis, tmdb_ref FROM media_item ORDER BY id",
        ).use { c ->
            while (c.moveToNext()) {
                rows += (0 until c.columnCount).map { i ->
                    when (c.getType(i)) {
                        android.database.Cursor.FIELD_TYPE_NULL -> null
                        android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                        else -> c.getString(i)
                    }
                }
            }
        }
        assertEquals(
            listOf<Any?>(1L, "Mushishi", "ANIME", "WATCHING", null, "https://exemplo.org/c.jpg", 1L, 7L, "lindo", 5L, 1L, 10L, 20L, null, null, null),
            rows[0],
        )
        assertEquals(
            listOf<Any?>(2L, "Dark", "SERIES", "FINISHED", "covers/a.jpg", null, null, null, null, null, 0L, 30L, 40L, 50L, null, null),
            rows[1],
        )
        db.query("SELECT COUNT(*) FROM album").use { c -> c.moveToFirst(); assertEquals(0, c.getInt(0)) }
        val indexes = mutableListOf<String>()
        db.query("SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'album'").use { c ->
            while (c.moveToNext()) indexes += c.getString(0)
        }
        assertTrue(indexes.containsAll(listOf("index_album_title_normalized", "index_album_artist_normalized")))
    }
}
