package com.diariojaque.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.meals.MealType
import com.diariojaque.feature.wellness.meals.MealEditScreen
import com.diariojaque.feature.wellness.meals.MealEditViewModel
import com.diariojaque.feature.wellness.meals.MealsScreen
import com.diariojaque.feature.wellness.meals.MealsViewModel
import com.diariojaque.feature.wellness.medication.MedicationsScreen
import com.diariojaque.feature.wellness.medication.MedicationsViewModel
import com.diariojaque.feature.wellness.water.WaterScreen
import com.diariojaque.feature.wellness.water.WaterViewModel
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import com.diariojaque.testing.awaitCondition
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalTime

/** Cenários de aceitação de US3, US2 e US6 nas telas (T096, T102, T106). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp")
class WellnessScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    @Test
    fun waterScenarios() {
        val vm = WaterViewModel(env.water, env.time)
        compose.setContent { SketchbookTheme(reducedMotion = true) { WaterScreen(onBack = {}, onOpenHistory = {}, viewModel = vm) } }
        compose.waitForText("0 ml de 2000 ml (0%)")
        compose.onNodeWithText("+400 ml").performClick()
        compose.waitForText("400 ml de 2000 ml (20%)")
        compose.onNodeWithText("+200 ml").performClick()
        compose.waitForText("600 ml de 2000 ml (30%)")
        repeat(4) {
            compose.onNodeWithText("−200 ml").performClick()
            compose.waitForIdle()
        }
        compose.waitForText("0 ml de 2000 ml (0%)")
        // Dia anterior: a adição vale para aquele dia, não para hoje (US3 cenário 6).
        compose.onNodeWithContentDescription("Dia anterior").performClick()
        compose.onNodeWithText("+200 ml").performClick()
        compose.awaitCondition { runBlocking { env.water.day(env.today.minusDays(1)).first().totalMl } == 200 }
        assertEquals(0, runBlocking { env.water.day(env.today).first().totalMl })
    }

    @Test
    fun medicationScenarios() {
        runBlocking {
            env.medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0)), env.today, null))
        }
        val vm = MedicationsViewModel(env.medications, env.time)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { MedicationsScreen(onBack = {}, onAdd = {}, onEdit = {}, viewModel = vm) }
        }
        compose.onNodeWithText("apenas um organizador pessoal", substring = true).assertIsDisplayed()
        compose.waitForText("Vitamina D — pendente")
        compose.onNodeWithText("Vitamina D — pendente").performClick()
        compose.waitForText("Vitamina D — tomada")
        compose.waitForText("+15 XP")
        compose.onNodeWithContentDescription("Próximo dia").performClick()
        compose.waitForText("Vitamina D — prevista")
        compose.onNodeWithText("apenas um organizador pessoal", substring = true).assertIsDisplayed()
    }

    @Test
    fun mealTypeSelectorHasExactlyFiveCategories() {
        val vm = MealEditViewModel(env.meals, env.time, null)
        compose.setContent { SketchbookTheme(reducedMotion = true) { MealEditScreen(id = null, onDone = {}, viewModel = vm) } }
        listOf("Café da manhã", "Almoço", "Lanche", "Jantar", "Ceia").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        assertEquals(MealType.entries.size, 5)
        // Data e hora atuais por padrão (US6 cenário 2).
        assertEquals(env.today, vm.form.value.date)
    }

    @Test
    fun mealsGroupedByDayAndFiltered() {
        runBlocking {
            env.meals.save(MealInput(description = "Pão", type = MealType.BREAKFAST, date = env.today, time = LocalTime.of(8, 0)))
            env.meals.save(MealInput(description = "Arroz", type = MealType.LUNCH, date = env.today, time = LocalTime.of(12, 0)))
            env.meals.save(MealInput(description = "Sopa", type = MealType.DINNER, date = env.today.minusDays(1), time = LocalTime.of(20, 0)))
        }
        val vm = MealsViewModel(env.meals)
        compose.setContent { SketchbookTheme(reducedMotion = true) { MealsScreen(onBack = {}, onAdd = {}, onEdit = {}, viewModel = vm) } }
        compose.waitForText("Sopa")
        assertEquals(1, compose.countText("Pão"))
        vm.filterDay(env.today.minusDays(1))
        compose.awaitCondition { compose.countText("Pão") == 0 }
        compose.onNodeWithText("Sopa").assertIsDisplayed()
    }
}
