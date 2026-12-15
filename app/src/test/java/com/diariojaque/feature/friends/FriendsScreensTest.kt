package com.diariojaque.feature.friends

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.cloud.AccountMessages
import com.diariojaque.core.cloud.Person
import com.diariojaque.core.cloud.Profile
import com.diariojaque.core.cloud.RequestOutcome
import com.diariojaque.core.cloud.Session
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.social.ContactQuery
import com.diariojaque.domain.social.PairId
import com.diariojaque.feature.home.HomeActions
import com.diariojaque.feature.home.HomeScreen
import com.diariojaque.feature.home.HomeViewModel
import com.diariojaque.testing.FakeAccountGateway
import com.diariojaque.testing.FakeCloudBackend
import com.diariojaque.testing.FakeCloudStore
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 004 T040: pedido, aceite, recusa, desfazer, bloqueio e o cartão no Início (US2). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class FriendsScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()
    private val backend = FakeCloudBackend()
    private val leti = Profile("uid-leti", "Leti", "ABCDEF12")
    private val bia = Profile("uid-bia", "Bia", "QRST2345")
    private val biaStore = FakeCloudStore(backend)
    private val gateway = FakeAccountGateway()

    @Before
    fun setUp() {
        backend.profiles[leti.uid] = leti
        backend.profiles[bia.uid] = bia
        backend.emails[ContactQuery.emailHash("bia@example.com")] = bia.uid
        gateway.signInAs(Session(leti.uid, "leti@example.com", "Letícia"))
        runBlocking { env.settings.setAccountProfile(leti.nickname, leti.code, "leti@example.com") }
    }

    @After
    fun tearDown() = env.close()

    private fun show(): FriendsViewModel {
        val vm = FriendsViewModel(gateway, FakeCloudStore(backend), env.settings)
        compose.setContent { SketchbookTheme(reducedMotion = true) { FriendsScreen(onBack = {}, viewModel = vm) } }
        compose.awaitCondition { vm.me.value != null }
        return vm
    }

    private fun send(text: String) {
        compose.onNode(hasContentDescription("Código ou e-mail da amiga")).performTextReplacement(text)
        compose.onNodeWithText("Enviar pedido").performClick()
    }

    @Test
    fun requestByCodeThenTheOtherAccepts() {
        show()
        send("qrst-2345")
        compose.waitForText(AccountMessages.SENT)
        compose.waitForText("Bia · aguardando")
        runBlocking { biaStore.accept(bia, leti.uid) }
        compose.waitForText("Suas amizades")
        compose.awaitCondition { compose.countText("Bia · aguardando") == 0 && compose.countText("Bia") >= 1 }
        assertTrue(PairId.of(leti.uid, bia.uid) in backend.friendships)
    }

    @Test
    fun receivedRequestCanBeAcceptedOrDeclined() {
        runBlocking { biaStore.sendRequest(bia, ContactQuery.Code(leti.code)) }
        show()
        compose.waitForText("Bia quer ser sua amiga")
        compose.onNodeWithText("Recusar").performClick()
        compose.awaitCondition { compose.countText("Bia quer ser sua amiga") == 0 }
        assertTrue(backend.requests.isEmpty())
        runBlocking { biaStore.sendRequest(bia, ContactQuery.Code(leti.code)) }
        compose.waitForText("Bia quer ser sua amiga")
        compose.onNodeWithText("Aceitar").performClick()
        compose.awaitCondition { PairId.of(leti.uid, bia.uid) in backend.friendships }
    }

    @Test
    fun answersForEveryCase() {
        show()
        send("ZZZZ-ZZZZ")
        compose.waitForText(AccountMessages.NOT_FOUND)
        send("ABCD-EF12")
        compose.waitForText(AccountMessages.IS_SELF)
        send("abc")
        compose.waitForText(ContactQuery.INVALID_MESSAGE)
        send("Bia@Example.com")
        compose.waitForText(AccountMessages.SENT)
        send("bia@example.com")
        compose.waitForText(AccountMessages.ALREADY_SENT)
    }

    @Test
    fun crossedRequestsBecomeFriendsRightAway() {
        runBlocking { biaStore.sendRequest(bia, ContactQuery.Code(leti.code)) }
        show()
        send("QRST2345")
        compose.waitForText(AccountMessages.BECAME_FRIENDS)
        assertTrue(backend.requests.isEmpty())
        assertTrue(PairId.of(leti.uid, bia.uid) in backend.friendships)
    }

    @Test
    fun blockedPersonCannotFindWhoBlocked() {
        backend.friendships += PairId.of(leti.uid, bia.uid)
        val vm = show()
        compose.waitForText("Bia")
        vm.askBlock(Person(bia.uid, bia.nickname))
        compose.waitForText("Bloquear Bia?")
        vm.confirm()
        compose.awaitCondition { (leti.uid to bia.uid) in backend.blocks }
        assertTrue("amizade some", backend.friendships.isEmpty())
        // Do lado da Bia: procurar pelo código da Leti dá a mesma resposta de quem não existe.
        assertEquals(RequestOutcome.NOT_FOUND, runBlocking { biaStore.sendRequest(bia, ContactQuery.Code(leti.code)) })
        // Desbloquear não refaz a amizade.
        compose.onNodeWithText("Bloqueadas (1)").performClick()
        compose.onNodeWithText("Desbloquear").performClick()
        compose.awaitCondition { backend.blocks.isEmpty() }
        assertTrue(backend.friendships.isEmpty())
    }

    @Test
    fun unfriendRemovesForBoth() {
        backend.friendships += PairId.of(leti.uid, bia.uid)
        val vm = show()
        compose.waitForText("Bia")
        vm.askUnfriend(Person(bia.uid, bia.nickname))
        compose.waitForText("Desfazer a amizade com Bia?")
        compose.onNodeWithText("Desfazer amizade").performClick()
        compose.awaitCondition { backend.friendships.isEmpty() }
    }

    @Test
    fun offlineSaysSo() {
        show()
        backend.offline = true
        send("QRST2345")
        compose.waitForText(AccountMessages.OFFLINE)
    }

    @Test
    fun homeShowsRequestsAndFriendsOnlyWhenThereAreAny() {
        val home = HomeViewModel(env.homeSummary, env.water, env.time)
        val friends = FriendsViewModel(gateway, FakeCloudStore(backend), env.settings)
        compose.setContent { SketchbookTheme(reducedMotion = true) { HomeScreen(HomeActions(), home, friends) } }
        compose.awaitCondition { home.summary.value != null }
        compose.waitForText("Hoje")
        assertEquals(0, compose.countText("pedido de amizade", substring = true))
        runBlocking { biaStore.sendRequest(bia, ContactQuery.Code(leti.code)) }
        compose.waitForText("1 pedido de amizade")
        runBlocking { FakeCloudStore(backend).accept(leti, bia.uid) }
        compose.awaitCondition { compose.countText("pedido de amizade", substring = true) == 0 }
        compose.waitForText("Amizade")
        compose.onNodeWithText("Bia").assertExists()
    }
}
