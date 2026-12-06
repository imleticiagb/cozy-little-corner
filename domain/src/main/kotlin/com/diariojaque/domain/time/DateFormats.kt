package com.diariojaque.domain.time

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatos de data em português do Brasil (FR-001, FR-000e). */
object DateFormats {
    val PT_BR: Locale = Locale.forLanguageTag("pt-BR")

    private val long = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", PT_BR)
    private val dayMonth = DateTimeFormatter.ofPattern("d 'de' MMMM", PT_BR)
    private val monthYear = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PT_BR)
    private val time = DateTimeFormatter.ofPattern("HH:mm", PT_BR)

    /** "sábado, 5 de dezembro de 2026". */
    fun longPtBr(date: LocalDate): String = date.format(long)

    /** "5 de dezembro". */
    fun dayMonth(date: LocalDate): String = date.format(dayMonth)

    /** "dezembro de 2026". */
    fun monthYear(date: LocalDate): String = date.format(monthYear)

    /** "08:00". */
    fun time(value: LocalTime): String = value.format(time)
}

/** Fronteiras do dia local: o "dia" começa à meia-noite no fuso do aparelho. */
object DayBoundary {
    fun localDate(instant: Instant, zone: ZoneId): LocalDate = instant.atZone(zone).toLocalDate()

    fun startOf(date: LocalDate, zone: ZoneId): Instant = date.atStartOfDay(zone).toInstant()
}
