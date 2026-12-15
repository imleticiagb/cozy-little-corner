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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** Spec 003 T013: serviços online nascem desligados (FR-200); a contagem de músicas pode ser pausada. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class OnlineSettingsTest {

    @Test
    fun newInstallStartsWithEverythingOff() = withEnv { env ->
        val s = runBlocking { env.settings.current() }
        OnlineService.entries.forEach { assertFalse(it.name, s.isOnline(it)) }
        assertTrue("contagem de músicas: ligada por padrão, mas só age com o acesso do Android", s.listeningOn)
    }

    @Test
    fun updateFromPreviousVersionStartsOff() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File.createTempFile("versao2", ".preferences_pb", context.cacheDir).also { it.delete() }
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { file }
        runBlocking { store.edit { it[booleanPreferencesKey("catalog_seeded")] = true; it[booleanPreferencesKey("welcome_seen")] = true } }
        val s = runBlocking { SettingsRepository(store).current() }
        OnlineService.entries.forEach { assertFalse(it.name, s.isOnline(it)) }
        file.delete()
    }

    @Test
    fun eachServiceTogglesOnItsOwn() = withEnv { env ->
        runBlocking { env.settings.setOnline(OnlineService.TMDB, true) }
        val s = runBlocking { env.settings.current() }
        assertTrue(s.onlineTmdb)
        assertFalse(s.onlineMusicBrainz)
        runBlocking { env.settings.setOnline(OnlineService.TMDB, false) }
        assertFalse(runBlocking { env.settings.current() }.onlineTmdb)
    }

    @Test
    fun listeningCanBePaused() = withEnv { env ->
        runBlocking { env.settings.setListeningOn(false) }
        assertFalse(runBlocking { env.settings.current() }.listeningOn)
        runBlocking { env.settings.setListeningOn(true) }
        assertTrue(runBlocking { env.settings.current() }.listeningOn)
    }

    private fun withEnv(block: (TestEnv) -> Unit) {
        val env = TestEnv()
        try {
            block(env)
        } finally {
            env.close()
        }
    }
}
