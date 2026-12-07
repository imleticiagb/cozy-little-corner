package com.diariojaque

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.di.AppContainer
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.meals.MealType
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalTime

/**
 * Tudo sobrevive a recriar a tela e a reabrir o banco do zero, como depois de o sistema
 * encerrar o processo (T145, SC-002).
 */
@RunWith(AndroidJUnit4::class)
class PersistenceTest {

    @Test
    fun everyModuleSurvivesRecreationAndReopen() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as DiarioJaqueApp
        val c = app.container
        runBlocking {
            c.seeder.seedIfNeeded()
            val today = c.time.todayDate()
            val med = c.medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0)), today, null)).getOrThrow()
            c.medications.setTaken(med, today, LocalTime.of(8, 0), true)
            c.water.add(today, 400)
            c.meals.save(MealInput(description = "Sopa", type = MealType.DINNER, date = today, time = LocalTime.of(20, 0)))
            c.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, rating = 5, favorite = true))
            c.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Sonho", notebook = "Sonhos"))
            c.selfCare.equip(1, "wardrobe_flower_crown", Slot.HEAD)
            c.settings.setThemeMode(ThemeMode.DARK)
        }

        ActivityScenario.launch(MainActivity::class.java).use { it.recreate() }

        // Novo contêiner = novo Room e novo DataStore sobre os mesmos arquivos.
        c.database.close()
        val reopened = AppContainer(app)
        runBlocking {
            val today = reopened.time.todayDate()
            assertTrue(reopened.medications.dosesFor(today).first().single().taken)
            assertEquals(400, reopened.water.day(today).first().totalMl)
            assertEquals("Sopa", reopened.meals.history().first().single().meals.single().description)
            assertEquals(5, reopened.media.items(MediaQuery()).first().single().rating)
            assertEquals("Sonhos", reopened.diary.entries(DiaryQuery()).first().single().entry.notebook)
            val progress = reopened.selfCare.progress.first()
            assertEquals(15 + 10 + 15 + 15, progress.totalXp)
            assertEquals("wardrobe_flower_crown", progress.activePet?.equipped?.get(Slot.HEAD))
            assertEquals(ThemeMode.DARK, reopened.settings.current().themeMode)
        }
    }
}
