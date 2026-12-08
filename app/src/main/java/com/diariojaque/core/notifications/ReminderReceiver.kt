package com.diariojaque.core.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.diariojaque.DiarioJaqueApp
import com.diariojaque.MainActivity
import com.diariojaque.R
import com.diariojaque.core.icon.LauncherIcon
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Mostra a notificação do lembrete, em linguagem neutra (FR-051d). */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_REMIND) return
        val id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: return
        if (id < 0 || !canNotify(context)) return
        NotificationChannels.ensure(context)
        val open = Intent(Intent.ACTION_VIEW, "diariojaque://diary/entry/$id".toUri(), context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val content = PendingIntent.getActivity(context, id.toInt(), open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(context, NotificationChannels.REMINDERS)
            .setSmallIcon(R.drawable.ic_moon)
            .setContentTitle(title)
            .setContentText("Lembrete do seu diário")
            .setContentIntent(content)
            .setAutoCancel(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(id.toInt(), notification)
    }

    private fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

/** Reagenda os lembretes futuros após reinício, mudança de hora/fuso ou atualização do app. */
class RescheduleReceiver : BroadcastReceiver() {
    private companion object {
        val RESCHEDULE_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESCHEDULE_ACTIONS) return
        val container = (context.applicationContext as DiarioJaqueApp).container
        val pending = goAsync()
        container.appScope.launch {
            try {
                val now = container.time.now()
                container.time.refresh()
                LauncherIcon.sync(context)
                container.database.diaryDao().pendingReminders(LocalDate.now(container.time.zone()).minusDays(1))
                    .forEach { container.reminders.sync(it, now) }
            } finally {
                pending.finish()
            }
        }
    }
}
