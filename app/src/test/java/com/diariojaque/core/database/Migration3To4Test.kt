package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 (histórico local): migração 3 → 4 (mesmas verificações de [Migration3To4Checks]). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class Migration3To4Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun keepsDataAndCreatesListens() = Migration3To4Checks.run(helper, "migration-3-4-jvm")
}
