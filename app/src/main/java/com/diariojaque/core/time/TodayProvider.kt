package com.diariojaque.core.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.diariojaque.domain.time.DayBoundary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Data de hoje como fluxo, com relógio injetável (research.md §R18). Reemite ao voltar ao app,
 * à meia-noite e quando a data, a hora ou o fuso do aparelho mudam.
 */
class TodayProvider(private val clockSource: () -> Clock = { Clock.systemDefaultZone() }) {

    private var clock: Clock = clockSource()
    private val _today = MutableStateFlow(LocalDate.now(clock))
    val today: StateFlow<LocalDate> = _today.asStateFlow()

    private var midnightJob: Job? = null
    private var receiver: BroadcastReceiver? = null

    fun now(): Instant = clock.instant()

    fun zone(): ZoneId = clock.zone

    fun todayDate(): LocalDate = LocalDate.now(clock)

    /** Data e hora locais agora, no fuso do relógio. */
    fun nowLocal(): LocalDateTime = LocalDateTime.now(clock)

    fun localDateOf(instant: Instant): LocalDate = DayBoundary.localDate(instant, clock.zone)

    fun refresh() {
        clock = clockSource()
        _today.value = LocalDate.now(clock)
    }

    /** Chamado quando o app fica visível. */
    fun start(context: Context, scope: CoroutineScope) {
        refresh()
        if (receiver == null) {
            val r = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) = refresh()
            }
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            ContextCompat.registerReceiver(context, r, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            receiver = r
        }
        midnightJob?.cancel()
        midnightJob = scope.launch {
            while (true) {
                val now = clock.instant()
                val next = DayBoundary.startOf(LocalDate.now(clock).plusDays(1), clock.zone)
                delay(Duration.between(now, next).toMillis().coerceAtLeast(1_000))
                refresh()
            }
        }
    }

    /** Chamado quando o app sai de vista. */
    fun stop(context: Context) {
        midnightJob?.cancel()
        midnightJob = null
        receiver?.let { runCatching { context.unregisterReceiver(it) } }
        receiver = null
    }
}
