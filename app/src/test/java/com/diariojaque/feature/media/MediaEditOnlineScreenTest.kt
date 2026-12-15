package com.diariojaque.feature.media

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.online.OnlineMessages
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.online.OnlineServices
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.testing.FakeHttp
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.fixture
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T041 (US1): busca no TMDB dentro do cadastro de obra. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class MediaEditOnlineScreenTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()
    private val http = FakeHttp { 200 to fixture("tmdb_multi_mushishi.json") }
    private var opened: Long? = null

    @After
    fun tearDown() = env.close()

    private fun show(id: Long? = null) {
        val online = OnlineServices(env.settings, http.client, "token-falso")
        val vm = MediaEditViewModel(env.media, id, online, env.settings)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { MediaEditScreen(id = id, onDone = {}, viewModel = vm, onOpenExisting = { opened = it }) }
        }
    }

    private val searchField = hasContentDescription("Buscar")

    private fun type(text: String) {
        compose.onNode(searchField).performTextReplacement(text)
    }

    @Test
    fun askConsentThenSearchChooseAndSave() {
        show()
        compose.onNode(searchField).requestFocus()
        compose.waitForText("Buscar obras online?")
        assertEquals("nada sai antes de permitir", 0, http.count)
        compose.onNodeWithText("Permitir").performClick()
        compose.awaitCondition { runBlocking { env.settings.current().onlineTmdb } }
        type("mushishi")
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("Mushi-Shi, 2005 · Anime")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(hasContentDescription("Mushi-Shi, 2005 · Anime")).performClick()
        // Detalhes em texto, sem campos para mexer.
        compose.onNodeWithText("Mushi-Shi").assertIsDisplayed()
        compose.awaitCondition { compose.onAllNodes(androidx.compose.ui.test.hasText("Ginko", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        assertEquals(0, compose.onAllNodes(hasContentDescription("Título")).fetchSemanticsNodes().size)
        compose.onNodeWithText("Salvar").performClick()
        compose.awaitCondition { runBlocking { env.media.items(MediaQuery()).first() }.isNotEmpty() }
        val saved = runBlocking { env.media.items(MediaQuery()).first() }.single()
        assertEquals("Mushi-Shi", saved.title)
        assertEquals(MediaCategory.ANIME, saved.category)
        assertEquals("tv:31910", saved.tmdbRef)
        assertEquals("https://image.tmdb.org/t/p/w342/mushishi.jpg", saved.coverUrl)
        assertEquals(true, saved.synopsis?.startsWith("Ginko"))
    }

    /** Sem permitir a busca, nada sai e não há como cadastrar à mão (só a busca adiciona). */
    @Test
    fun notNowKeepsEverythingLocal() {
        show()
        compose.onNode(searchField).requestFocus()
        compose.waitForText("Buscar obras online?")
        compose.onNodeWithText("Agora não").performClick()
        compose.waitForText(OnlineMessages.DISABLED)
        type("mushishi")
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals(0, compose.countText("Salvar"))
        assertEquals(0, http.count)
    }

    @Test
    fun offlineSaysSo() {
        runBlocking { env.settings.setOnline(OnlineService.TMDB, true) }
        http.respond = { null }
        show()
        type("mushishi")
        compose.waitForText(OnlineMessages.OFFLINE)
        assertEquals(0, compose.countText("Salvar"))
    }

    @Test
    fun duplicateAsksBeforeSaving() {
        val existing = runBlocking {
            env.settings.setOnline(OnlineService.TMDB, true)
            env.media.save(MediaInput(title = "Mushi-Shi", category = MediaCategory.ANIME, tmdbRef = "tv:31910")).getOrThrow()
        }
        show()
        type("mushishi")
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("Mushi-Shi, 2005 · Anime")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(hasContentDescription("Mushi-Shi, 2005 · Anime")).performClick()
        compose.onNodeWithText("Salvar").performClick()
        compose.waitForText("Essa obra já está na coleção.")
        compose.onNodeWithText("Abrir a existente").performClick()
        compose.awaitCondition { opened == existing }
        compose.onNodeWithText("Salvar").performClick()
        compose.waitForText("Guardar mesmo assim")
        compose.onNodeWithText("Guardar mesmo assim").performClick()
        compose.awaitCondition { runBlocking { env.media.items(MediaQuery()).first() }.size == 2 }
    }
}
