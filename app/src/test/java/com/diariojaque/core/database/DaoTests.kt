package com.diariojaque.core.database

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.database.entity.DiaryChecklistItemEntity
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.database.entity.MealEntity
import com.diariojaque.core.database.entity.MediaItemEntity
import com.diariojaque.core.database.entity.MedicationEntity
import com.diariojaque.core.database.entity.MedicationLogEntity
import com.diariojaque.core.database.entity.MedicationScheduleEntity
import com.diariojaque.core.database.entity.WaterLogEntity
import com.diariojaque.core.database.entity.XpGrantEntity
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.gamification.XpSource
import com.diariojaque.domain.meals.MealType
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.TextNormalizer
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class DaoTests {
    private val env = TestEnv()
    private val db = env.db
    private val now = Instant.parse("2026-12-06T12:00:00Z")
    private val today = LocalDate.of(2026, 12, 6)

    @After
    fun tearDown() = env.close()

    @Test
    fun medicationLogsAreUniquePerDoseAndFilteredByDate() = runBlocking {
        val dao = db.medicationDao()
        val id = dao.insertMedication(MedicationEntity(name = "Vitamina D", createdAt = now))
        dao.insertSchedule(MedicationScheduleEntity(medicationId = id, validFrom = today, daysMask = 127, times = "08:00", startDate = today))
        val log = MedicationLogEntity(medicationId = id, date = today, time = LocalTime.of(8, 0), takenAt = now)
        dao.insertLog(log)
        dao.insertLog(log.copy(takenAt = now.plusSeconds(5)))
        dao.insertLog(log.copy(date = today.minusDays(1)))
        assertEquals(1, dao.observeLogsOn(today).first().size)
        assertEquals(1, dao.observeLogsOn(today.minusDays(1)).first().size)
        dao.deleteLog(id, today, LocalTime.of(8, 0))
        assertEquals(0, dao.observeLogsOn(today).first().size)
        assertEquals(1, dao.observeSchedules().first().size)
    }

    @Test
    fun waterDayUpsertAndHistoryOrder() = runBlocking {
        val dao = db.waterDao()
        dao.upsert(WaterLogEntity(today.minusDays(1), 1800, 2000))
        dao.upsert(WaterLogEntity(today, 200, 2000))
        dao.upsert(WaterLogEntity(today, 600, 2000))
        assertEquals(600, dao.day(today)?.totalMl)
        assertEquals(listOf(today, today.minusDays(1)), dao.observeHistory().first().map { it.date })
    }

    @Test
    fun mealsOrderedAndSoftDeleted() = runBlocking {
        val dao = db.mealDao()
        val lunch = dao.insert(MealEntity(description = "Arroz", type = MealType.LUNCH, date = today, time = LocalTime.of(12, 30), createdAt = now))
        dao.insert(MealEntity(description = "Pão", type = MealType.BREAKFAST, date = today, time = LocalTime.of(8, 0), createdAt = now))
        dao.insert(MealEntity(description = "Sopa", type = MealType.DINNER, date = today.minusDays(1), time = LocalTime.of(20, 0), createdAt = now))
        assertEquals(listOf("Pão", "Arroz", "Sopa"), dao.observeAll().first().map { it.description })
        dao.markDeleted(lunch, now)
        assertEquals(1, dao.observeOn(today).first().size)
        dao.restore(lunch)
        assertEquals(2, dao.observeOn(today).first().size)
        dao.markDeleted(lunch, now)
        assertEquals(1, dao.purgeDeleted(now.plusSeconds(11)))
    }

    @Test
    fun mediaCombinedFilters() = runBlocking {
        val dao = db.mediaDao()
        fun item(title: String, c: MediaCategory, s: WatchStatus, fav: Boolean) = MediaItemEntity(
            title = title, titleNormalized = TextNormalizer.normalize(title), category = c, status = s, favorite = fav,
            createdAt = now, updatedAt = now,
        )
        dao.insert(item("Mushishi", MediaCategory.ANIME, WatchStatus.WATCHING, true))
        dao.insert(item("Música do Coração", MediaCategory.DORAMA, WatchStatus.WATCHING, false))
        dao.insert(item("Amélie", MediaCategory.MOVIE, WatchStatus.FINISHED, true))
        suspend fun query(text: String = "", cats: List<MediaCategory> = emptyList(), sts: List<WatchStatus> = emptyList(), fav: Boolean = false) =
            dao.observe(TextNormalizer.normalize(text), cats.isEmpty(), cats, sts.isEmpty(), sts, fav).first().map { it.title }.toSet()
        assertEquals(setOf("Mushishi", "Música do Coração"), query("mus"))
        assertEquals(setOf("Mushishi"), query("MUS", listOf(MediaCategory.ANIME, MediaCategory.DORAMA), listOf(WatchStatus.WATCHING), true))
        assertEquals(setOf("Amélie", "Mushishi"), query(fav = true))
        assertEquals(setOf("Amélie"), query("ame"))
    }

    @Test
    fun diaryCountsDaysAndReminders() = runBlocking {
        val dao = db.diaryDao()
        fun entry(type: DiaryEntryType, title: String, date: LocalDate?, time: LocalTime? = null, notebook: String? = null) = DiaryEntryEntity(
            type = type, title = title, date = date, time = time, notebook = notebook, createdDate = today,
            effectiveDate = date ?: today, createdAt = now, updatedAt = now,
        )
        val list = dao.insert(entry(DiaryEntryType.LIST, "Mercado", null))
        dao.insertItems((0 until 3).map { DiaryChecklistItemEntity(entryId = list, text = "item $it", position = it, done = it < 2) })
        dao.insert(entry(DiaryEntryType.NOTE, "Sonho", today.minusDays(5), notebook = "Sonhos"))
        dao.insert(entry(DiaryEntryType.REMINDER, "Ligar", today, LocalTime.of(18, 0)))
        val all = dao.observeEntries(null).first()
        assertEquals(3, all.size)
        val counts = all.first { it.entry.id == list }
        assertEquals(3, counts.itemCount)
        assertEquals(2, counts.doneCount)
        assertEquals(2, dao.observeEntries(today).first().size)
        assertEquals(setOf(today, today.minusDays(5)), dao.observeDaysWithEntries(today.withDayOfMonth(1), today.withDayOfMonth(31)).first().toSet())
        assertEquals(listOf("Sonhos"), dao.observeNotebooks().first())
        assertEquals(1, dao.observeRemindersOn(today).first().size)
        assertEquals(1, dao.pendingReminders(today).size)
    }

    @Test
    fun xpSumAndUniqueKeys() = runBlocking {
        val dao = db.progressDao()
        val grant = XpGrantEntity(source = XpSource.MEAL, sourceKey = "meal:1", localDate = today, amount = 15, grantedAt = now)
        assertTrue(dao.insertGrant(grant) > 0)
        assertEquals(-1L, dao.insertGrant(grant.copy(amount = 99)))
        dao.insertGrant(grant.copy(source = XpSource.WATER, sourceKey = "water:1", amount = 10))
        assertEquals(25, dao.totalXp())
        assertTrue(dao.isGranted(XpSource.MEAL, "meal:1"))
        assertEquals(2, dao.grantsOn(today).size)
    }
}
