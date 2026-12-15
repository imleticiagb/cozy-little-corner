package com.diariojaque.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.feature.house.DecorateScreen
import com.diariojaque.feature.house.HouseScreen
import com.diariojaque.feature.house.HouseViewModel
import com.diariojaque.feature.house.PetCollectionScreen
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Duration

/** Spec 002 US1 (T035) e US3 (decoração), com os cenários da Casinha da spec 001 que continuam. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h3000dp")
class HouseScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    private fun vm() = HouseViewModel(env.selfCare, env.time)

    private fun progress() = runBlocking { env.selfCare.progress.first() }

    private fun grant(times: Int) = runBlocking {
        repeat(times) { env.selfCare.grant(XpSource.DOSE, "dose:test:$it", env.today) }
    }

    @Test
    fun firstVisitShowsMusgoAndFiveIndicators() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Musgo")
        compose.onNodeWithText("Nível 1 · 0 de 100 XP").assertIsDisplayed()
        listOf("Humor", "Fome", "Carinho", "Descanso").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        assertEquals(4, compose.countText("75"))
    }

    /** As ações de cuidado ficam num menu: abre e escolhe [label]. */
    private fun care(label: String) {
        compose.onNodeWithText("Cuidar de Musgo").performClick()
        compose.onNodeWithText(label).performClick()
    }

    @Test
    fun feedingRaisesHungerWithGentleFeedback() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Cuidar de Musgo")
        compose.onNode(hasContentDescription("Musgo está parado")).assertExists()
        care("Alimentar")
        // SC-101: indicador e reação em menos de 1 s.
        compose.waitUntil(timeoutMillis = 1_000) { progress().activePet?.vitals?.hunger == 100 && compose.countText("100") >= 1 }
        compose.waitForText("+10 XP")
    }

    @Test
    fun secondCareWithinThirtyMinutesRaisesTheMeterWithoutXp() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Cuidar de Musgo")
        care("Brincar")
        compose.awaitCondition { progress().activePet?.vitals?.mood == 95 }
        care("Brincar")
        compose.awaitCondition { progress().activePet?.vitals?.mood == 100 }
        assertEquals(10, progress().totalXp)
    }

    @Test
    fun sleepHoldsUntilAnotherAction() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Cuidar de Musgo")
        care("Colocar para dormir")
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("Musgo está dormindo")).fetchSemanticsNodes().isNotEmpty() }
        care("Fazer carinho")
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("Musgo está dormindo")).fetchSemanticsNodes().isEmpty() }
        assertEquals(100, progress().activePet?.vitals?.rest?.coerceAtMost(100))
    }

    @Test
    fun lowNeedShowsOnlyAGentleInvitation() {
        assertEquals("Que tal um lanchinho?", HouseViewModel.nudge(com.diariojaque.domain.gamification.PetVitals(75, 50, 75, 75)))
        assertEquals(null, HouseViewModel.nudge(com.diariojaque.domain.gamification.PetVitals.Initial))
    }

    @Test
    fun crossingOneHundredFiftyAnnouncesSecondPetOnce() {
        grant(9)
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Musgo")
        grant(10)
        compose.waitForText("Lume chegou para morar na Casinha.")
        compose.onNodeWithText("Que bom").performClick()
        compose.awaitCondition { compose.countText("Lume chegou para morar na Casinha.") == 0 }
        assertTrue(progress().pendingAnnouncements.isEmpty())
    }

    @Test
    fun choosingSecondPetChangesHouseAndHome() {
        grant(10)
        val vm = vm()
        compose.setContent { SketchbookTheme(reducedMotion = true) { PetCollectionScreen(onBack = {}, viewModel = vm) } }
        compose.waitForText("Escolher")
        compose.onNodeWithText("Escolher").performClick()
        compose.awaitCondition { progress().activePet?.def?.id == 2 }
        assertEquals(11, compose.countText("Ainda por chegar"))
    }

    @Test
    fun thirtyDaysAwayKeepsEverythingAndStaysCalm() {
        grant(4)
        env.advance(Duration.ofDays(30))
        runBlocking { env.selfCare.applyDecay(env.time.now()) }
        val p = progress()
        assertEquals(60, p.totalXp)
        val v = p.activePet!!.vitals
        assertTrue(listOf(v.mood, v.hunger, v.affection, v.rest).all { it >= 50 })
    }

    @Test
    fun decorPlacementPersistsAndMilestonesUnlock() {
        grant(27) // 405 XP: marcos de 200 e 400.
        val vm = vm()
        compose.setContent { SketchbookTheme(reducedMotion = true) { DecorateScreen(onBack = {}, viewModel = vm) } }
        compose.waitForText("Velas")
        val ids = progress().items.map { it.itemId }
        assertTrue("room_xp_side_table" in ids && "room_xp_chair" in ids)
        compose.onNodeWithText("Chega com 600 XP").assertIsDisplayed()
        // Itens iniciais já vêm arrumados; os novos começam guardados.
        assertEquals(0.71f, progress().items.first { it.itemId == "room_xp_candles" }.x!!, 1e-4f)
        compose.onAllNodes(androidx.compose.ui.test.hasText("Colocar"))[0].performClick()
        compose.awaitCondition { progress().items.count { it.placed } == 5 }
        compose.onNode(hasContentDescription("Mover Velas para a direita")).performClick()
        compose.awaitCondition { progress().items.first { it.itemId == "room_xp_candles" }.x!! > 0.75f }
        compose.onAllNodes(androidx.compose.ui.test.hasText("Guardar"))[0].performClick()
        compose.awaitCondition { progress().items.count { it.placed } == 4 }
    }
}
