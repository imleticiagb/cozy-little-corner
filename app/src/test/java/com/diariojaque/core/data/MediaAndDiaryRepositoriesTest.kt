package com.diariojaque.core.data

import android.graphics.Bitmap
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.domain.diary.QuickFilter
import com.diariojaque.domain.gamification.DenyReason
import com.diariojaque.domain.gamification.RewardDecision
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalTime
import java.time.YearMonth
import android.app.AlarmManager

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MediaAndDiaryRepositoriesTest {
    private val env = TestEnv()

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    // --- Catálogo (T119) ---

    @Test
    fun combinedFiltersIgnoreCaseAndAccents() = runBlocking {
        env.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, status = WatchStatus.WATCHING, favorite = true))
        env.media.save(MediaInput(title = "Música Viva", category = MediaCategory.DORAMA, status = WatchStatus.WATCHING))
        env.media.save(MediaInput(title = "Amélie", category = MediaCategory.MOVIE, status = WatchStatus.FINISHED, season = 2))
        suspend fun titles(q: MediaQuery) = env.media.items(q).first().map { it.title }.toSet()
        assertEquals(setOf("Mushishi", "Música Viva"), titles(MediaQuery("MUS")))
        assertEquals(setOf("Mushishi"), titles(MediaQuery("mus", setOf(MediaCategory.ANIME, MediaCategory.DORAMA), setOf(WatchStatus.WATCHING), true)))
        assertEquals(setOf("Amélie"), titles(MediaQuery("ame")))
        // Filme não guarda temporada nem episódio.
        assertNull(env.media.items(MediaQuery("ame")).first().single().season)
    }

    @Test
    fun galleryCoverSurvivesRemovalOfOriginal() = runBlocking {
        val original = File(env.context.cacheDir, "original.png")
        original.outputStream().use { Bitmap.createBitmap(2000, 1000, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }
        val id = env.media.save(
            MediaInput(title = "Mushishi", category = MediaCategory.ANIME, cover = CoverChange.Gallery(Uri.fromFile(original))),
        ).getOrThrow()
        original.delete()
        val cover = env.media.item(id)?.coverModel as File
        assertTrue(cover.exists())
        assertTrue(cover.path.contains("covers"))
        // Trocar por link apaga a cópia antiga.
        env.media.save(MediaInput(id = id, title = "Mushishi", category = MediaCategory.ANIME, cover = CoverChange.Link("https://exemplo.org/c.jpg")))
        assertFalse(cover.exists())
        assertEquals("https://exemplo.org/c.jpg", env.media.item(id)?.coverModel)
    }

    @Test
    fun invalidInputsAreRejected() = runBlocking {
        assertTrue(env.media.save(MediaInput(title = " ", category = MediaCategory.SERIES)).isFailure)
        assertTrue(env.media.save(MediaInput(title = "X", category = MediaCategory.SERIES, cover = CoverChange.Link("ftp://x"))).isFailure)
        assertTrue(env.media.save(MediaInput(title = "X", category = MediaCategory.SERIES, rating = 6)).isFailure)
    }

    @Test
    fun favoriteRatingAndUndo() = runBlocking {
        val id = env.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME)).getOrThrow()
        assertTrue(env.media.toggleFavorite(id))
        env.media.setRating(id, 4)
        assertEquals(4, env.media.item(id)?.rating)
        env.media.setRating(id, null)
        assertNull(env.media.item(id)?.rating)
        val token = env.media.delete(id)
        assertTrue(env.media.items(MediaQuery()).first().isEmpty())
        env.media.undo(token)
        assertEquals(1, env.media.items(MediaQuery()).first().size)
    }

    // --- Diário (T128) ---

    @Test
    fun completedFilterCoversRemindersAndFullLists() = runBlocking {
        val today = env.today
        env.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Sonho", notebook = "Sonhos", date = today.minusDays(4)))
        env.diary.save(
            DiaryInput(
                type = DiaryEntryType.LIST, title = "Mercado",
                items = listOf(ListItemInput(text = "Pão"), ListItemInput(text = "Leite"), ListItemInput(text = "Mel")),
            ),
        )
        env.diary.save(DiaryInput(type = DiaryEntryType.LIST, title = "Vazia"))
        env.diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Ligar", date = today))
        val reminderId = env.diary.entries(DiaryQuery(QuickFilter.REMINDERS)).first().single().entry.id
        assertTrue(env.diary.entries(DiaryQuery(QuickFilter.COMPLETED)).first().isEmpty())

        val list = env.diary.entries(DiaryQuery(QuickFilter.LISTS)).first().first { it.entry.title == "Mercado" }
        env.diary.details(list.entry.id)!!.items.forEach { env.diary.setItemDone(it.id, true) }
        env.diary.setReminderCompleted(reminderId, true)
        assertEquals(setOf("Mercado", "Ligar"), env.diary.entries(DiaryQuery(QuickFilter.COMPLETED)).first().map { it.entry.title }.toSet())

        // Dia efetivo: data associada ou de criação.
        assertEquals(listOf("Sonho"), env.diary.entries(DiaryQuery(day = today.minusDays(4))).first().map { it.entry.title })
        assertEquals(setOf(today, today.minusDays(4)), env.diary.daysWithEntries(YearMonth.from(today)).first())
        assertEquals(listOf("Sonhos"), env.diary.notebooks().first())
    }

    @Test
    fun diaryXpLimitIsFivePerDay() = runBlocking {
        val outcomes = (1..6).map { env.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Nota $it")).getOrThrow() }
        assertEquals(DenyReason.DAILY_LIMIT, (outcomes.last()?.decision as RewardDecision.Denied).reason)
        assertEquals(75, env.selfCare.progress.first().totalXp)
    }

    @Test
    fun reminderAlarmFollowsEditsCompletionAndDeletion() = runBlocking {
        val alarms = shadowOf(env.context.getSystemService(AlarmManager::class.java))
        val today = env.today
        env.diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Ligar para a vó", date = today, time = LocalTime.of(18, 0)))
        val id = env.diary.entries(DiaryQuery()).first().single().entry.id
        assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(today.atTime(18, 0).atZone(env.time.zone()).toInstant().toEpochMilli(), alarms.peekNextScheduledAlarm()!!.triggerAtTime)

        env.diary.setReminderCompleted(id, true)
        assertNull(alarms.peekNextScheduledAlarm())
        env.diary.setReminderCompleted(id, false)
        assertNotNull(alarms.peekNextScheduledAlarm())

        val token = env.diary.delete(id)
        assertNull(alarms.peekNextScheduledAlarm())
        env.diary.undo(token)
        assertNotNull(alarms.peekNextScheduledAlarm())

        // Hora no passado não agenda.
        env.diary.save(DiaryInput(id = id, type = DiaryEntryType.REMINDER, title = "Ligar", date = today, time = LocalTime.of(6, 0)))
        assertNull(alarms.peekNextScheduledAlarm())
        assertTrue(env.diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Sem data", time = LocalTime.NOON)).isFailure)
    }
}
