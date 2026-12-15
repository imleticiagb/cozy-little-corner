package com.diariojaque.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T023: migração 2 → 3 (mesmas verificações de [Migration2To3Checks]). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class Migration2To3Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun keepsWorksAndCreatesAlbums() = Migration2To3Checks.run(helper, "migration-2-3-jvm")
}
