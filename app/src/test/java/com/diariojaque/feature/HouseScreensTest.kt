package com.diariojaque.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.feature.house.DecorateScreen
import com.diariojaque.feature.house.HouseScreen
import com.diariojaque.feature.house.HouseViewModel
import com.diariojaque.feature.house.PetCollectionScreen
import com.diariojaque.feature.house.WardrobeScreen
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

/** US5 cenários 1–7 (T134) e US8 cenários 1–4 (T140). */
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

    @Test
    fun feedingRaisesHungerWithGentleFeedback() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { HouseScreen(viewModel = vm()) } }
        compose.waitForText("Alimentar")
        compose.onNodeWithText("Alimentar").performClick()
        compose.awaitCondition { progress().activePet?.vitals?.hunger == 100 }
        compose.waitForText("+10 XP")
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
        assertEquals(8, compose.countText("Ainda por chegar"))
    }

    @Test
    fun thirtyDaysAwayKeepsEverythingAndStaysCalm() {
        grant(4)
        runBlocking { env.selfCare.equip(1, "wardrobe_flower_crown", Slot.HEAD) }
        env.advance(Duration.ofDays(30))
        runBlocking { env.selfCare.applyDecay(env.time.now()) }
        val p = progress()
        assertEquals(60, p.totalXp)
        assertEquals("wardrobe_flower_crown", p.activePet?.equipped?.get(Slot.HEAD))
        val v = p.activePet!!.vitals
        assertTrue(listOf(v.mood, v.hunger, v.affection, v.rest).all { it >= 50 })
    }

    @Test
    fun wardrobeLockedItemsShowLevelAndWearingUpdatesIllustration() {
        val vm = vm()
        compose.setContent { SketchbookTheme(reducedMotion = true) { WardrobeScreen(onBack = {}, viewModel = vm) } }
        compose.waitForText("Coroa de flores")
        compose.onNodeWithText("Liberado no nível 2").assertIsDisplayed()
        compose.onNodeWithText("Liberado no nível 11").assertIsDisplayed()
        compose.onAllNodes(androidx.compose.ui.test.hasText("Vestir"))[0].performClick()
        compose.awaitCondition { progress().activePet?.equipped?.get(Slot.HEAD) == "wardrobe_flower_crown" }
        compose.awaitCondition {
            compose.onAllNodes(hasContentDescription("vestindo coroa de flores", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun decorPlacementPersistsAndMilestonesUnlock() {
        grant(27) // 405 XP: marcos de 200 e 400.
        val vm = vm()
        compose.setContent { SketchbookTheme(reducedMotion = true) { DecorateScreen(onBack = {}, viewModel = vm) } }
        compose.waitForText("Luminária de lua")
        assertTrue(progress().totalXp >= 400)
        val ids = progress().decor.map { it.itemId }
        assertTrue("decor_patch_cushion" in ids && "decor_jar_shelf" in ids)
        compose.onNodeWithText("Chega com 600 XP").assertIsDisplayed()
        // Itens iniciais já vêm arrumados; os novos começam guardados.
        assertEquals(0.14f, progress().decor.first { it.itemId == "decor_moon_lamp" }.x)
        compose.onAllNodes(androidx.compose.ui.test.hasText("Colocar"))[0].performClick()
        compose.awaitCondition { progress().decor.first { it.itemId == "decor_patch_cushion" }.x != null }
        compose.onNode(hasContentDescription("Mover Luminária de lua para a direita")).performClick()
        compose.awaitCondition { progress().decor.first { it.itemId == "decor_moon_lamp" }.x == 0.19f }
        compose.onAllNodes(androidx.compose.ui.test.hasText("Guardar"))[0].performClick()
        compose.awaitCondition { progress().decor.count { it.x == null } == 2 }
        assertEquals(6, progress().decor.size)
    }
}
