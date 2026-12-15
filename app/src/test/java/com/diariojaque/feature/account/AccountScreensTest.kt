package com.diariojaque.feature.account

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.cloud.AccountMessages
import com.diariojaque.core.cloud.Session
import com.diariojaque.core.cloud.SignInResult
import com.diariojaque.core.cloud.UnavailableAccountGateway
import com.diariojaque.core.cloud.UnavailableCloudStore
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.feature.settings.SettingsScreen
import com.diariojaque.feature.settings.SettingsViewModel
import com.diariojaque.testing.FakeAccountGateway
import com.diariojaque.testing.FakeCloudBackend
import com.diariojaque.testing.FakeCloudStore
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 004 T032: entrar com Google, apelido, código, sair (US1). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class AccountScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()
    private val backend = FakeCloudBackend()
    private val gateway = FakeAccountGateway()

    @After
    fun tearDown() = env.close()

    private fun show(vm: AccountViewModel = AccountViewModel(gateway, FakeCloudStore(backend), env.settings)): AccountViewModel {
        val settingsVm = SettingsViewModel(env.settings)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) {
                SettingsScreen(onBack = {}, viewModel = settingsVm, accountViewModel = vm)
            }
        }
        return vm
    }

    @Test
    fun signInChooseNicknameAndSeeTheCode() {
        show()
        compose.waitForText(SIGNED_OUT_TEXT)
        assertEquals("sem conta, nada vai para a nuvem", 0, backend.calls)
        compose.onNodeWithText("Entrar com Google").performClick()
        compose.waitForText("Como sua amiga vai te chamar?")
        // Sugestão: o primeiro nome da conta Google.
        compose.onNode(hasContentDescription("Apelido")).performTextReplacement("Leti")
        compose.onNodeWithText("Continuar").performClick()
        compose.awaitCondition { compose.countText("Como sua amiga vai te chamar?") == 0 }
        val code = backend.profiles.getValue("uid-leti").code
        compose.waitForText("Seu código de amizade: ${code.take(4)}-${code.drop(4)}")
        compose.onNodeWithText("Leti").assertIsDisplayed()
        assertEquals("Leti", backend.profiles.getValue("uid-leti").nickname)
        assertEquals("Leti", runBlocking { env.settings.current() }.account.nickname)
    }

    @Test
    fun suggestionComesFromTheFirstName() {
        show()
        compose.onNodeWithText("Entrar com Google").performClick()
        compose.waitForText("Como sua amiga vai te chamar?")
        assertEquals("Letícia", backend.profiles.getValue("uid-leti").nickname)
        compose.onNode(hasContentDescription("Apelido") and androidx.compose.ui.test.hasText("Letícia")).assertIsDisplayed()
    }

    @Test
    fun cancellingTheAccountPickerSaysNothing() {
        gateway.next = SignInResult.Cancelled
        show()
        compose.onNodeWithText("Entrar com Google").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Entrar com Google").assertIsDisplayed()
        assertEquals(0, compose.countText(AccountMessages.FAILED) + compose.countText(AccountMessages.OFFLINE))
    }

    @Test
    fun offlineSaysSo() {
        gateway.next = SignInResult.Offline
        show()
        compose.onNodeWithText("Entrar com Google").performClick()
        compose.waitForText(AccountMessages.OFFLINE)
    }

    @Test
    fun signingOutKeepsTheDeviceData() {
        runBlocking { env.media.save(MediaInput(title = "Mushi-Shi", category = MediaCategory.ANIME)).getOrThrow() }
        gateway.signInAs(Session("uid-leti", "leti@example.com", "Letícia"))
        runBlocking { env.settings.setAccountProfile("Leti", "ABCDEF12", "leti@example.com") }
        backend.profiles["uid-leti"] = com.diariojaque.core.cloud.Profile("uid-leti", "Leti", "ABCDEF12")
        show()
        compose.waitForText("Sair da conta")
        compose.onNodeWithText("Sair da conta").performClick()
        compose.waitForText("Sair da conta?")
        compose.onNodeWithText("Sair").performClick()
        compose.waitForText(SIGNED_OUT_TEXT)
        assertNull(runBlocking { env.settings.current() }.account.nickname)
        assertEquals("os registros ficam", 1, runBlocking { env.media.items(MediaQuery()).first() }.size)
    }

    @Test
    fun buildWithoutAccountSaysUnavailable() {
        show(AccountViewModel(UnavailableAccountGateway, UnavailableCloudStore, env.settings))
        compose.waitForText(AccountMessages.UNAVAILABLE)
        assertEquals(0, compose.countText("Entrar com Google"))
    }

    @Test
    fun nicknameRules() {
        gateway.signInAs(Session("uid-leti", "leti@example.com", "Letícia"))
        val vm = show()
        compose.waitForText("Como sua amiga vai te chamar?")
        compose.onNode(hasContentDescription("Apelido")).performTextReplacement("   ")
        compose.onNodeWithText("Continuar").performClick()
        compose.waitForText(AccountViewModel.NICKNAME_ERROR)
        vm.dismissNickname()
    }
}
