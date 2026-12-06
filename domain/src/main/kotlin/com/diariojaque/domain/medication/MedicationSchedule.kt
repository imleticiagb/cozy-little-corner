package com.diariojaque.domain.medication

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Dias da semana em bits: segunda = 1 … domingo = 64; 127 = todo dia. */
object DaysMask {
    const val EVERY_DAY = 127

    fun bit(day: DayOfWeek): Int = 1 shl (day.value - 1)

    fun of(days: Collection<DayOfWeek>): Int = days.fold(0) { acc, d -> acc or bit(d) }

    fun contains(mask: Int, day: DayOfWeek): Boolean = mask and bit(day) != 0

    fun days(mask: Int): List<DayOfWeek> = DayOfWeek.entries.filter { contains(mask, it) }
}

/** Uma versão da agenda (data-model.md MedicationScheduleEntity). */
data class ScheduleVersion(
    val validFrom: LocalDate,
    val validTo: LocalDate?,
    val daysMask: Int,
    val times: List<LocalTime>,
    val startDate: LocalDate,
    val endDate: LocalDate?,
)

/** Regras de agenda informadas pela própria pessoa (FR-010a, FR-010b, FR-012). Nada é sugerido. */
object MedicationSchedule {
    const val MAX_NAME_LENGTH = 60

    fun dosesOn(date: LocalDate, versions: List<ScheduleVersion>, deletedOn: LocalDate?): List<LocalTime> {
        if (deletedOn != null && !date.isBefore(deletedOn)) return emptyList()
        val version = versions.firstOrNull { v ->
            !date.isBefore(v.validFrom) && (v.validTo == null || !date.isAfter(v.validTo))
        } ?: return emptyList()
        if (date.isBefore(version.startDate)) return emptyList()
        if (version.endDate != null && date.isAfter(version.endDate)) return emptyList()
        if (!DaysMask.contains(version.daysMask, date.dayOfWeek)) return emptyList()
        return version.times.distinct().sorted()
    }

    fun canMark(date: LocalDate, today: LocalDate): Boolean = !date.isAfter(today)

    /** Validação do cadastro; devolve a mensagem de erro ou `null`. */
    fun validate(name: String, daysMask: Int, times: List<LocalTime>, startDate: LocalDate, endDate: LocalDate?): String? = when {
        name.isBlank() -> "Informe o nome."
        name.trim().length > MAX_NAME_LENGTH -> "Use até $MAX_NAME_LENGTH caracteres."
        daysMask and DaysMask.EVERY_DAY == 0 -> "Escolha pelo menos um dia."
        times.isEmpty() -> "Adicione pelo menos um horário."
        endDate != null && endDate.isBefore(startDate) -> "O término não pode ser antes do início."
        else -> null
    }
}
