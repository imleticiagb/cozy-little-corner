package com.diariojaque.feature.welcome

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.navigation.AppNavHost
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** FR-131: boas-vindas só no primeiro uso; quem atualizou da versão 1 não vê (T054). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class WelcomeTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun newInstallSeesWelcomeUntilStart() {
        val env = TestEnv()
        try {
            assertFalse(runBlocking { env.settings.current().welcomeSeen })
            runBlocking { env.seeder.seedIfNeeded() }
            assertFalse("semear o catálogo não conta como ver as boas-vindas", runBlocking { env.settings.current().welcomeSeen })
            runBlocking { env.settings.markWelcomeSeen() }
            assertTrue(runBlocking { env.settings.current().welcomeSeen })
        } finally {
            env.close()
        }
    }

    @Test
    fun updateFromVersionOneSkipsWelcome() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File.createTempFile("versao1", ".preferences_pb", context.cacheDir).also { it.delete() }
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { file }
        // Versão 1: catálogo semeado e nenhuma chave de boas-vindas.
        runBlocking { store.edit { it[booleanPreferencesKey("catalog_seeded")] = true } }
        assertTrue(runBlocking { SettingsRepository(store).current().welcomeSeen })
        file.delete()
    }

    @Test
    fun startGoesHomeAndDoesNotComeBack() {
        var done = 0
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { AppNavHost(startWithWelcome = true, onWelcomeDone = { done++ }) }
        }
        compose.onNodeWithText("cozy little corner").assertIsDisplayed()
        compose.onNodeWithText("Começar").performClick()
        compose.waitForText("Início")
        assertEquals(1, done)
        assertEquals(0, compose.onAllNodes(androidx.compose.ui.test.hasText("Começar")).fetchSemanticsNodes().size)
    }
}
