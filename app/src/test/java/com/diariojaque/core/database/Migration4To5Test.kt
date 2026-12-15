package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 004 T016: migração 4 → 5 (mesmas verificações de [Migration4To5Checks]). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class Migration4To5Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun keepsDataAndSeedsSyncRefs() = Migration4To5Checks.run(helper, "migration-4-5-jvm")
}
