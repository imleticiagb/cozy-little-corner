package com.diariojaque.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.online.OnlineService
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** Spec 004 T020: sem conta, sem sincronização e com tudo escondido até a pessoa ligar. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AccountSettingsTest {
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    @Test
    fun newInstallHasNoAccountAndEverythingOff() {
        val a = runBlocking { env.settings.current() }.account
        assertEquals(AccountPrefs(), a)
        assertFalse(a.syncOn || a.shareMusic || a.shareMedia || a.sharePet)
    }

    @Test
    fun updateFromPreviousVersionStartsOff() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File.createTempFile("versao4", ".preferences_pb", context.cacheDir).also { it.delete() }
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { file }
        runBlocking { store.edit { it[booleanPreferencesKey("catalog_seeded")] = true; it[booleanPreferencesKey("online_tmdb")] = true } }
        assertEquals(AccountPrefs(), runBlocking { SettingsRepository(store).current() }.account)
        file.delete()
    }

    @Test
    fun clearingTheAccountKeepsEverythingElse() = runBlocking {
        env.settings.setOnline(OnlineService.TMDB, true)
        env.settings.setWaterGoal(2500)
        env.settings.setAccountProfile("Leti", "ABCDEF12", "leti@example.com")
        env.settings.setShare(SharePart.PET, true)
        env.settings.setSyncOn(true)
        val on = env.settings.current().account
        assertEquals("Leti", on.nickname)
        assertTrue(on.sharePet && on.syncOn && !on.shareMusic)

        env.settings.clearAccount()
        val after = env.settings.current()
        assertEquals(AccountPrefs(), after.account)
        assertNull(after.account.email)
        assertTrue("o resto continua", after.onlineTmdb)
        assertEquals(2500, after.waterGoalMl)
    }
}
