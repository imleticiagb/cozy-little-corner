package com.diariojaque.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

/** Canal único "Lembretes", com importância padrão (sem urgência artificial, Princípio XI). */
object NotificationChannels {
    const val REMINDERS = "reminders"

    fun ensure(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(REMINDERS) == null) {
            manager.createNotificationChannel(
                NotificationChannel(REMINDERS, "Lembretes", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Avisos dos lembretes com hora que você criou no diário."
                },
            )
        }
    }
}
