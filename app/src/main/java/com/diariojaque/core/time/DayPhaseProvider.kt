package com.diariojaque.core.time

import androidx.compose.runtime.staticCompositionLocalOf
import com.diariojaque.domain.time.DayPhase
import com.diariojaque.domain.time.DayPhases
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Duration

/**
 * Dia ou noite como fluxo (FR-102, FR-103; research.md §R5). Emite a fase atual e volta a olhar
 * o relógio na próxima virada, esperando no máximo [maxWaitMs] por vez: assim uma mudança de
 * hora ou de fuso (que o [TodayProvider] já acompanha) aparece em até 1 minuto. O laço só roda
 * enquanto alguém coleta, isto é, com o app na tela.
 */
class DayPhaseProvider(private val time: TodayProvider, private val maxWaitMs: Long = 60_000) {

    fun current(): DayPhase = DayPhases.of(time.nowLocal().toLocalTime())

    val phase: Flow<DayPhase> = flow {
        while (true) {
            val now = time.nowLocal()
            emit(DayPhases.of(now.toLocalTime()))
            val untilChange = Duration.between(now, DayPhases.nextChange(now)).toMillis()
            delay(untilChange.coerceIn(1, maxWaitMs))
        }
    }.distinctUntilChanged()
}

/** Fase do dia para as cenas; o `MainActivity` fornece a do relógio, os testes fixam uma. */
val LocalDayPhase = staticCompositionLocalOf { DayPhase.DAY }
