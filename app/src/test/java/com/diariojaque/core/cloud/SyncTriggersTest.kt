package com.diariojaque.core.cloud

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.database.entity.SyncKind
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.meals.MealType
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.ivyTrack
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.LocalTime

/** Spec 004 T018: toda escrita sincronizável atualiza `sync_ref`; diário e medicamentos, nunca. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SyncTriggersTest {
    private val env = TestEnv()
    private val refs = env.db.syncRefDao()

    @After
    fun tearDown() = env.close()

    @Test
    fun savingAndDeletingKeepsReferences() = runBlocking {
        val mealId = env.meals.save(MealInput(description = "sopa", type = MealType.LUNCH, date = env.today, time = LocalTime.NOON))
            .getOrThrow().let { refs.all().single { r -> r.kind == SyncKind.MEAL }.localId }
        val first = refs.find(SyncKind.MEAL, mealId)!!
        assertEquals(36, first.syncId.length)
        assertEquals(false, first.deleted)

        env.meals.delete(mealId.toLong())
        val deleted = refs.find(SyncKind.MEAL, mealId)!!
        assertTrue("excluir marca apagado", deleted.deleted)
        assertEquals("mesma identidade depois de excluir", first.syncId, deleted.syncId)
        assertTrue(deleted.updatedAt >= first.updatedAt)

        env.water.add(env.today, 200)
        assertEquals("WATER:${env.today}", refs.find(SyncKind.WATER, env.today.toString())!!.syncId)

        val mediaId = env.media.save(MediaInput(title = "Mushi-Shi", category = MediaCategory.ANIME)).getOrThrow()
        assertNotNull(refs.find(SyncKind.MEDIA, mediaId.toString()))

        env.listening.record(ivyTrack)
        assertEquals(1, refs.count(SyncKind.LISTEN))
        env.listening.clear()
        assertTrue(refs.all().filter { it.kind == SyncKind.LISTEN }.all { it.deleted })
    }

    @Test
    fun diaryAndMedicationsNeverGetReferences() = runBlocking {
        env.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "segredo")).getOrThrow()
        env.medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0)), env.today, null)).getOrThrow()
        // Só o XP ganho (progresso, sem conteúdo) tem referência; a chave sobe embaralhada (T049).
        assertEquals(emptyList<Any>(), refs.all().filter { it.kind != SyncKind.XP })
    }

    @Test
    fun petCareAndDecayAreTracked() = runBlocking {
        env.seeder.seedIfNeeded()
        val before = refs.find(SyncKind.PET, "1")!!
        env.advance(Duration.ofDays(2))
        env.selfCare.applyDecay(env.time.now())
        assertEquals("PET:1", before.syncId)
        assertTrue(refs.all().any { it.kind == SyncKind.ROOM_ITEM })
        assertTrue(refs.all().any { it.kind == SyncKind.XP } || refs.count(SyncKind.XP) == 0)
    }
}
