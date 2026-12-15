package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * Cenário da migração 3 → 4 (spec 003, ADR 0013): obras e álbuns da versão 3 continuam iguais e
 * a tabela do histórico local de músicas nasce vazia com seus índices.
 */
object Migration3To4Checks {
    fun run(helper: MigrationTestHelper, name: String) {
        helper.createDatabase(name, 3).use { v3 ->
            v3.execSQL(
                "INSERT INTO album (id, title, title_normalized, artist, artist_normalized, status, cover_local_path, cover_url, " +
                    "notes, rating, favorite, lastfm_ref, created_at, updated_at, deleted_at) VALUES " +
                    "(1, 'Vespertine', 'vespertine', 'Björk', 'bjork', 'LISTENED', NULL, NULL, 'inverno', 5, 1, NULL, 10, 20, NULL)",
            )
            v3.execSQL(
                "INSERT INTO media_item (id, title, title_normalized, category, status, favorite, created_at, updated_at, synopsis, tmdb_ref) " +
                    "VALUES (1, 'Mushi-Shi', 'mushi-shi', 'ANIME', 'WATCHING', 0, 1, 2, 'Ginko viaja.', 'tv:31910')",
            )
        }
        helper.runMigrationsAndValidate(name, 4, true, MIGRATION_3_4).use { db ->
            db.query("SELECT title, artist, status, notes, rating, favorite FROM album").use { c ->
                c.moveToFirst()
                assertEquals(listOf("Vespertine", "Björk", "LISTENED", "inverno"), (0..3).map { c.getString(it) })
                assertEquals(5, c.getInt(4))
                assertEquals(1, c.getInt(5))
            }
            db.query("SELECT synopsis, tmdb_ref FROM media_item").use { c ->
                c.moveToFirst(); assertEquals("Ginko viaja.", c.getString(0)); assertEquals("tv:31910", c.getString(1))
            }
            db.query("SELECT COUNT(*) FROM listen").use { c -> c.moveToFirst(); assertEquals(0, c.getInt(0)) }
            val indexes = mutableListOf<String>()
            db.query("SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'listen'").use { c ->
                while (c.moveToNext()) indexes += c.getString(0)
            }
            assertTrue(indexes.containsAll(listOf("index_listen_listened_at", "index_listen_artist_normalized")))
        }
    }
}
