package com.diariojaque.core.icon

import android.app.AlarmManager
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.DiarioJaqueApp
import com.diariojaque.domain.time.DayPhase
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDateTime
import java.time.ZoneId

/** Ícone de dia/noite: um só alias ligado por vez e alarme na próxima virada. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class LauncherIconTest {
    private val app = ApplicationProvider.getApplicationContext<DiarioJaqueApp>()
    private val pm = app.packageManager

    private fun state(phase: DayPhase) = pm.getComponentEnabledSetting(ComponentName(app, LauncherIcon.aliasFor(phase)))

    @Test
    fun nightSwapsTheAliasesAndSchedulesTheMorning() {
        val evening = LocalDateTime.of(2026, 12, 8, 18, 30)
        LauncherIcon.sync(app, evening)
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(DayPhase.NIGHT))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(DayPhase.DAY))
        val alarm = shadowOf(app.getSystemService(AlarmManager::class.java)).nextScheduledAlarm
        val morning = LocalDateTime.of(2026, 12, 9, 6, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals(morning, alarm!!.triggerAtTime)

        LauncherIcon.sync(app, LocalDateTime.of(2026, 12, 9, 6, 0))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(DayPhase.DAY))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(DayPhase.NIGHT))
    }
}
