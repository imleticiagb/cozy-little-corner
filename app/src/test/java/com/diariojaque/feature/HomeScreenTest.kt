package com.diariojaque.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.meals.MealType
import com.diariojaque.feature.home.HOME_MAX_ITEMS
import com.diariojaque.feature.home.HomeActions
import com.diariojaque.feature.home.HomeScreen
import com.diariojaque.feature.home.HomeViewModel
import com.diariojaque.feature.home.SUMMARY_ITEM_TAG
import com.diariojaque.testing.TestEnv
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
import java.time.Instant
import java.time.LocalTime

/** US1 cenários 1, 2 e 4; SC-003; limite de 7 itens; virada do dia (T112). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class HomeScreenTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv(Instant.parse("2026-12-05T12:00:00Z"))
    private var opened = ""

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    private fun show() {
        val vm = HomeViewModel(env.homeSummary, env.water, env.time)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) {
                HomeScreen(HomeActions(openMedications = { opened = "medications" }), viewModel = vm)
            }
        }
    }

    private fun reminder(title: String) = runBlocking {
        val now = env.time.now()
        env.db.diaryDao().insert(
            DiaryEntryEntity(
                type = DiaryEntryType.REMINDER, title = title, date = env.today, time = LocalTime.of(18, 0),
                createdDate = env.today, effectiveDate = env.today, createdAt = now, updatedAt = now,
            ),
        )
    }

    @Test
    fun dateInFullPortugueseAndDaySummary() {
        runBlocking {
            val meds = env.medications
            val a = meds.create("A", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0), LocalTime.of(14, 0)), env.today, null)).getOrThrow()
            meds.create("B", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(20, 0)), env.today, null))
            meds.setTaken(a, env.today, LocalTime.of(8, 0), true)
            meds.setTaken(a, env.today, LocalTime.of(14, 0), true)
            repeat(6) { env.water.add(env.today, 200) }
            env.meals.save(MealInput(description = "Pão", type = MealType.BREAKFAST, date = env.today, time = LocalTime.of(8, 0)))
            env.meals.save(MealInput(description = "Arroz", type = MealType.LUNCH, date = env.today, time = LocalTime.of(12, 0)))
        }
        reminder("Ligar para a vó")
        show()
        compose.waitForText("sábado, 5 de dezembro de 2026")
        compose.waitForText("2 de 3 doses")
        compose.onNodeWithText("1200 ml de 2000 ml (60%)").assertIsDisplayed()
        compose.onNodeWithText("2 refeições").assertIsDisplayed()
        compose.onNodeWithText("Ligar para a vó").assertIsDisplayed()
        compose.onNodeWithText("Musgo").assertIsDisplayed()
    }

    @Test
    fun neverMoreThanSevenSummaryItems() {
        repeat(6) { reminder("Lembrete $it") }
        show()
        compose.waitForText("Lembrete 0")
        val count = compose.onAllNodesWithTag(SUMMARY_ITEM_TAG, useUnmergedTree = true).fetchSemanticsNodes().size
        assertTrue("itens: $count", count <= HOME_MAX_ITEMS)
        compose.onNodeWithText("Ver todos os 6 lembretes de hoje").assertIsDisplayed()
    }

    @Test
    fun waterShortcutIsOneTapAndDoseIsTwoTaps() {
        show()
        compose.waitForText("0 ml de 2000 ml (0%)")
        compose.onNodeWithText("+200 ml de água").performClick()
        compose.waitForText("200 ml de 2000 ml (10%)")
        compose.onNodeWithText("Nenhuma dose para hoje").performClick()
        assertEquals("medications", opened)
    }

    @Test
    fun midnightRollsTheSummaryToTheNewDay() {
        runBlocking { env.water.add(env.today, 400) }
        show()
        compose.waitForText("400 ml de 2000 ml (20%)")
        env.advance(Duration.ofHours(13))
        compose.waitForText("domingo, 6 de dezembro de 2026")
        compose.waitForText("0 ml de 2000 ml (0%)")
        assertEquals(400, runBlocking { env.water.history().first().single().totalMl })
    }
}
