package com.diariojaque.core.icon

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.diariojaque.domain.time.DayPhase
import com.diariojaque.domain.time.DayPhases
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Ícone do app que acompanha o relógio: desenho das galhadas de dia (06:00–17:59) e o da lua de
 * noite. Cada ícone é um `activity-alias` de [com.diariojaque.MainActivity]; trocar de ícone é
 * ligar um alias e desligar o outro.
 *
 * A troca só acontece com o app fora da tela (ao sair dele, no alarme da virada ou após
 * reiniciar), porque alguns launchers fecham o app quando o alias muda.
 */
object LauncherIcon {
    private const val DAY_ALIAS = "com.diariojaque.LauncherDay"
    private const val NIGHT_ALIAS = "com.diariojaque.LauncherNight"
    const val ACTION_SWITCH = "com.diariojaque.action.SWITCH_ICON"

    /** Margem de atraso aceita na virada: o alarme é inexato para não pedir permissão extra. */
    private const val WINDOW_MS = 10 * 60 * 1000L

    fun aliasFor(phase: DayPhase): String = if (phase == DayPhase.DAY) DAY_ALIAS else NIGHT_ALIAS

    /** Ajusta o ícone à fase atual e agenda a próxima virada. */
    fun sync(context: Context, now: LocalDateTime = LocalDateTime.now()) {
        apply(context, DayPhases.of(now.toLocalTime()))
        scheduleNext(context, now)
    }

    fun apply(context: Context, phase: DayPhase) {
        val pm = context.packageManager
        val on = ComponentName(context, aliasFor(phase))
        val off = ComponentName(context, aliasFor(if (phase == DayPhase.DAY) DayPhase.NIGHT else DayPhase.DAY))
        // Liga o novo antes de desligar o antigo: nunca fica sem ícone.
        if (pm.getComponentEnabledSetting(on) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
            pm.setComponentEnabledSetting(on, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        }
        if (pm.getComponentEnabledSetting(off) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
            pm.setComponentEnabledSetting(off, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
    }

    fun scheduleNext(context: Context, now: LocalDateTime = LocalDateTime.now()) {
        val at = DayPhases.nextChange(now).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(context, IconSwitchReceiver::class.java).setAction(ACTION_SWITCH)
        val pending = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        context.getSystemService(AlarmManager::class.java).setWindow(AlarmManager.RTC, at, WINDOW_MS, pending)
    }
}

/** Alarme da virada de 06:00 ou 18:00. Com o app na tela, deixa a troca para quando ele sair. */
class IconSwitchReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != LauncherIcon.ACTION_SWITCH) return
        val visible = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        if (visible) LauncherIcon.scheduleNext(context) else LauncherIcon.sync(context)
    }
}
