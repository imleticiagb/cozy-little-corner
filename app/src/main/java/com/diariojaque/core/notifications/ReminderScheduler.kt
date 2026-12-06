package com.diariojaque.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.domain.diary.DiaryEntryType
import java.time.Instant
import java.time.ZoneId

/**
 * Agenda os lembretes com hora (FR-051a, FR-051b; ADR 0005). Alarme exato quando o sistema
 * permite; senão, janela de até 10 minutos. Funciona offline e com o app fechado.
 */
open class ReminderScheduler(private val context: Context, private val zone: () -> ZoneId = { ZoneId.systemDefault() }) {

    private val alarms get() = context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    /** Quando o lembrete deve tocar, ou `null` se não deve gerar aviso. */
    fun triggerAt(entry: DiaryEntryEntity, now: Instant): Instant? {
        if (entry.type != DiaryEntryType.REMINDER || entry.completed || entry.deletedAt != null) return null
        val date = entry.date ?: return null
        val time = entry.time ?: return null
        val at = date.atTime(time).atZone(zone()).toInstant()
        return if (at.isAfter(now)) at else null
    }

    /** Agenda (ou cancela, se não houver mais o que avisar). */
    open fun sync(entry: DiaryEntryEntity, now: Instant) {
        val at = triggerAt(entry, now)
        if (at == null) {
            cancel(entry.id)
            return
        }
        val intent = pendingIntent(entry.id, entry.title, create = true)!!
        val millis = at.toEpochMilli()
        if (canScheduleExact()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, intent)
        } else {
            alarms.setWindow(AlarmManager.RTC_WAKEUP, millis, WINDOW_MS, intent)
        }
    }

    open fun cancel(entryId: Long) {
        pendingIntent(entryId, null, create = false)?.let {
            alarms.cancel(it)
            it.cancel()
        }
    }

    private fun pendingIntent(entryId: Long, title: String?, create: Boolean): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .putExtra(EXTRA_ID, entryId)
            .putExtra(EXTRA_TITLE, title)
        val flags = PendingIntent.FLAG_IMMUTABLE or if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        return PendingIntent.getBroadcast(context, entryId.toInt(), intent, flags)
    }

    companion object {
        const val ACTION_REMIND = "com.diariojaque.action.REMIND"
        const val EXTRA_ID = "entry_id"
        const val EXTRA_TITLE = "title"
        const val WINDOW_MS = 10 * 60 * 1000L
    }
}
