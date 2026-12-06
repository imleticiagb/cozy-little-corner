package com.diariojaque.core.notifications

import android.app.PendingIntent
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.domain.diary.DiaryEntryType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Agendamento real no AlarmManager do aparelho (US4 cenários 7–8, T129): agenda, reagenda ao
 * editar, cancela ao concluir ou excluir e reagenda depois de um reinício simulado.
 */
@RunWith(AndroidJUnit4::class)
class ReminderSchedulerTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scheduler = ReminderScheduler(context)
    private val id = 987_654L
    private val now = Instant.now()
    private val tomorrow = LocalDate.now(ZoneId.systemDefault()).plusDays(1)

    private fun reminder(time: LocalTime = LocalTime.of(18, 0), completed: Boolean = false) = DiaryEntryEntity(
        id = id, type = DiaryEntryType.REMINDER, title = "Ligar para a vó", date = tomorrow, time = time,
        createdDate = tomorrow, effectiveDate = tomorrow, completed = completed, createdAt = now, updatedAt = now,
    )

    private fun scheduled(): PendingIntent? = PendingIntent.getBroadcast(
        context, id.toInt(),
        Intent(context, ReminderReceiver::class.java).setAction(ReminderScheduler.ACTION_REMIND),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
    )

    @After
    fun cleanUp() = scheduler.cancel(id)

    @Test
    fun scheduleEditCompleteAndReboot() {
        scheduler.sync(reminder(), now)
        assertNotNull(scheduled())
        assertEquals(tomorrow.atTime(18, 0).atZone(ZoneId.systemDefault()).toInstant(), scheduler.triggerAt(reminder(), now))

        scheduler.sync(reminder(LocalTime.of(19, 30)), now)
        assertNotNull(scheduled())

        scheduler.sync(reminder(completed = true), now)
        assertNull(scheduled())

        // Reinício simulado: o receiver de reagendamento chama sync de novo para os pendentes.
        scheduler.sync(reminder(), now)
        assertNotNull(scheduled())
        scheduler.cancel(id)
        assertNull(scheduled())
    }
}
