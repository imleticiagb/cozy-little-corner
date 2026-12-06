package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Base para migrações futuras: o esquema v1 exportado abre e contém as 11 tabelas. */
@RunWith(AndroidJUnit4::class)
class SchemaTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun schemaVersionOneOpens() {
        val db = helper.createDatabase("schema-test", 1)
        val tables = mutableListOf<String>()
        db.query("SELECT name FROM sqlite_master WHERE type = 'table'").use { c ->
            while (c.moveToNext()) tables += c.getString(0)
        }
        listOf(
            "medication", "medication_schedule", "medication_log", "water_day", "meal", "media_item",
            "diary_entry", "diary_checklist_item", "xp_grant", "pet_state", "unlocked_item",
        ).forEach { assertTrue("tabela $it", it in tables) }
        db.close()
    }
}
