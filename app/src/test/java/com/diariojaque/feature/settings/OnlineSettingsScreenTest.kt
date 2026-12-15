package com.diariojaque.feature.settings

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T031 (US4): seção "Serviços online" e texto de "Seus dados". */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class OnlineSettingsScreenTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    // Conta disponível (fake): o "Indisponível" desta tela é só o do serviço.
    private val account = com.diariojaque.feature.account.AccountViewModel(
        com.diariojaque.testing.FakeAccountGateway(),
        com.diariojaque.testing.FakeCloudStore(com.diariojaque.testing.FakeCloudBackend()),
        env.settings,
    )

    @After
    fun tearDown() = env.close()

    private fun show(hasKey: (OnlineService) -> Boolean = { true }) {
        val vm = SettingsViewModel(env.settings, hasKey)
        compose.setContent { SketchbookTheme(reducedMotion = true) { SettingsScreen(
                    onBack = {},
                    viewModel = vm,
                    accountViewModel = account,
                ) } }
    }

    private fun state(label: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, label)

    @Test
    fun newInstallShowsEverythingOffAndTheNewDataText() {
        show()
        compose.onAllNodes(state("desligado")).fetchSemanticsNodes().let { assertEquals("TMDB e a contagem sem acesso", 2, it.size) }
        compose.onNodeWithText("Envia ao TMDB só o nome que você digita na busca.").assertIsDisplayed()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(YOUR_DATA_TEXT))
        compose.onNodeWithText(YOUR_DATA_TEXT).assertIsDisplayed()
    }

    @Test
    fun togglingSavesRightAway() {
        show()
        compose.onNodeWithText("Busca de séries e filmes (TMDB)").performClick()
        compose.awaitCondition { runBlocking { env.settings.current().onlineTmdb } }
        compose.onNodeWithText("Busca de séries e filmes (TMDB)").performClick()
        compose.awaitCondition { !runBlocking { env.settings.current().onlineTmdb } }
    }

    @Test
    fun listeningSectionWithAccessPausesAndClearsAfterConfirming() {
        runBlocking {
            env.listening.record(com.diariojaque.domain.music.PlayingTrack("Ivy", "Frank Ocean", "Blonde", 249_000))
            env.listening.record(com.diariojaque.domain.music.PlayingTrack("Hidden Place", "Björk", "Vespertine", 328_000))
        }
        val vm = SettingsViewModel(env.settings, { true }, env.listening) { true }
        compose.setContent { SketchbookTheme(reducedMotion = true) { SettingsScreen(
                    onBack = {},
                    viewModel = vm,
                    accountViewModel = account,
                ) } }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Contar as músicas que tocam"))
        compose.onNodeWithText("Contar as músicas que tocam").performClick()
        compose.awaitCondition { !runBlocking { env.settings.current() }.listeningOn }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Apagar histórico de músicas"))
        compose.onNodeWithText("Apagar histórico de músicas").performClick()
        compose.waitForText("Apagar 2 músicas do histórico? Isso não pode ser desfeito. Os álbuns guardados continuam.")
        assertEquals("nada é apagado antes de confirmar", 2, runBlocking { env.listening.count() })
        compose.onNodeWithText("Apagar").performClick()
        compose.awaitCondition { runBlocking { env.listening.count() } == 0 }
    }

    @Test
    fun withoutAccessTheCountingBoxIsDisabled() {
        val vm = SettingsViewModel(env.settings, { true }, env.listening) { false }
        compose.setContent { SketchbookTheme(reducedMotion = true) { SettingsScreen(
                    onBack = {},
                    viewModel = vm,
                    accountViewModel = account,
                ) } }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Contar as músicas que tocam"))
        compose.onNode(hasText("Contar as músicas que tocam")).assertIsNotEnabled()
        compose.onNodeWithText("Dar o acesso nas configurações do Android").assertExists()
    }

    @Test
    fun withoutKeyTheBoxIsDisabled() {
        show(hasKey = { it != OnlineService.TMDB })
        compose.onNode(hasText("Busca de séries e filmes (TMDB)"), useUnmergedTree = false).assertIsNotEnabled()
        compose.onNodeWithText(UNAVAILABLE_IN_BUILD).assertIsDisplayed()
    }
}
