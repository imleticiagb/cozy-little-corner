package com.diariojaque.core.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.gamification.DenyReason
import com.diariojaque.domain.gamification.RewardDecision
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.meals.MealType
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class WellnessRepositoriesTest {
    private val env = TestEnv()

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    // --- Água (T096) ---

    @Test
    fun waterIsClampedAndRewardsFourAdditionsOnlyToday() = runBlocking {
        val today = env.today
        assertEquals(10, env.water.add(today, 400)?.granted)
        env.water.add(today, 200)
        env.water.add(today, 200)
        env.water.add(today, 200)
        val fifth = env.water.add(today, 200)
        assertEquals(DenyReason.DAILY_LIMIT, (fifth?.decision as RewardDecision.Denied).reason)
        assertEquals(1200, env.water.day(today).first().totalMl)
        assertNull(env.water.add(today.minusDays(1), 200))
        repeat(10) { env.water.remove(today) }
        assertEquals(0, env.water.day(today).first().totalMl)
        assertEquals(40, env.selfCare.progress.first().totalXp)
    }

    @Test
    fun goalChangeKeepsPastDays() = runBlocking {
        val today = env.today
        env.water.add(today.minusDays(1), 200)
        env.water.add(today, 200)
        assertTrue(env.water.setGoal(3000).isSuccess)
        assertTrue(env.water.setGoal(100).isFailure)
        assertEquals(2000, env.water.day(today.minusDays(1)).first().goalMl)
        assertEquals(3000, env.water.day(today).first().goalMl)
        assertEquals(listOf(today, today.minusDays(1)), env.water.history().first().map { it.date })
    }

    // --- Medicamentos (T102) ---

    private fun everyDay(at: LocalTime = LocalTime.of(8, 0)) = ScheduleInput(DaysMask.EVERY_DAY, listOf(at), env.today, null)

    @Test
    fun dosesFollowFrequencyAndHistorySurvivesDeletion() = runBlocking {
        val today = env.today
        val id = env.medications.create("Vitamina D", everyDay()).getOrThrow()
        assertEquals(1, env.medications.dosesFor(today).first().size)
        assertTrue(env.medications.dosesFor(today.minusDays(1)).first().isEmpty())
        env.medications.setTaken(id, today, LocalTime.of(8, 0), true)
        env.advance(Duration.ofDays(1))
        env.medications.delete(id)
        assertTrue(env.medications.dosesFor(env.today).first().isEmpty())
        val history = env.medications.dosesFor(today).first()
        assertEquals(1, history.size)
        assertTrue(history.single().taken)
    }

    @Test
    fun weekdayFrequency() = runBlocking {
        val today = env.today
        val tomorrow = today.plusDays(1)
        env.medications.create("Ômega", ScheduleInput(DaysMask.of(listOf(today.dayOfWeek)), listOf(LocalTime.of(9, 0)), today, null))
        assertEquals(1, env.medications.dosesFor(today).first().size)
        assertTrue(env.medications.dosesFor(tomorrow).first().isEmpty())
        val future = env.medications.dosesFor(tomorrow.plusDays(6)).first().single()
        assertEquals(false, future.canMark)
        assertTrue(DayOfWeek.entries.contains(today.dayOfWeek))
    }

    @Test
    fun editingScheduleOnlyAffectsTodayOnwards() = runBlocking {
        val day0 = env.today
        val id = env.medications.create("Ferro", everyDay()).getOrThrow()
        env.advance(Duration.ofDays(2))
        env.medications.update(id, "Ferro", everyDay(LocalTime.of(20, 0)).copy(startDate = day0)).getOrThrow()
        assertEquals(LocalTime.of(8, 0), env.medications.dosesFor(env.today.minusDays(1)).first().single().time)
        assertEquals(LocalTime.of(20, 0), env.medications.dosesFor(env.today).first().single().time)
    }

    @Test
    fun doseXpOnlyOnceAndOnlyToday() = runBlocking {
        val today = env.today
        val id = env.medications.create("Vitamina D", everyDay().copy(startDate = today.minusDays(5))).getOrThrow()
        assertEquals(15, env.medications.setTaken(id, today, LocalTime.of(8, 0), true)?.granted)
        env.medications.setTaken(id, today, LocalTime.of(8, 0), false)
        val again = env.medications.setTaken(id, today, LocalTime.of(8, 0), true)
        assertEquals(DenyReason.ALREADY_GRANTED, (again?.decision as RewardDecision.Denied).reason)
        assertNull(env.medications.setTaken(id, today.plusDays(1), LocalTime.of(8, 0), true))
        assertEquals(15, env.selfCare.progress.first().totalXp)
    }

    @Test
    fun invalidMedicationIsRejected() = runBlocking {
        assertTrue(env.medications.create("  ", everyDay()).isFailure)
        assertTrue(env.medications.create("A", everyDay().copy(times = emptyList())).isFailure)
    }

    // --- Refeições (T106) ---

    @Test
    fun mealXpLimitAndUndo() = runBlocking {
        val today = env.today
        val outcomes = (1..6).map {
            env.meals.save(MealInput(description = "Refeição $it", type = MealType.SNACK, date = today, time = LocalTime.of(10, it))).getOrThrow()
        }
        assertEquals(listOf(15, 15, 15, 15, 15, 0), outcomes.map { it?.granted })
        val groups = env.meals.history().first()
        assertEquals(6, groups.single().meals.size)
        val target = groups.single().meals.first().id
        val token = env.meals.delete(target)
        assertEquals(5, env.meals.history().first().single().meals.size)
        env.meals.undo(token)
        assertEquals(6, env.meals.history().first().single().meals.size)
        assertTrue(env.meals.save(MealInput(description = " ", type = MealType.LUNCH, date = today, time = LocalTime.NOON)).isFailure)
    }
}
