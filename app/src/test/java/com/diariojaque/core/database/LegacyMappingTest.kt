package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** T018: a mesma migração 1 → 2 no Robolectric, para rodar a cada `check`. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class LegacyMappingTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun keepsEveryDataPoint() = MigrationChecks.run(helper, "migration-1-2-jvm")
}
