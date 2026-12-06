package com.diariojaque.domain.diary

import java.time.LocalDate

enum class DiaryEntryType(val label: String) { NOTE("Nota"), REMINDER("Lembrete"), LIST("Lista") }

enum class QuickFilter(val label: String) {
    ALL("Todos"), NOTES("Notas"), REMINDERS("Lembretes"), LISTS("Listas"), COMPLETED("Concluídos"),
}

data class DiaryQuery(val quick: QuickFilter = QuickFilter.ALL, val day: LocalDate? = null)

/** Regras do diário (FR-053 a FR-056). */
object DiaryFilter {
    const val MAX_TITLE_LENGTH = 120
    const val MAX_ITEM_LENGTH = 200

    /** Dia do registro: a data associada ou, sem ela, a data de criação (FR-054). */
    fun effectiveDate(date: LocalDate?, createdDate: LocalDate): LocalDate = date ?: createdDate

    /** Lembrete concluído ou lista com todos os itens concluídos (listas vazias não contam). */
    fun isCompleted(type: DiaryEntryType, reminderCompleted: Boolean, itemCount: Int, doneCount: Int): Boolean = when (type) {
        DiaryEntryType.NOTE -> false
        DiaryEntryType.REMINDER -> reminderCompleted
        DiaryEntryType.LIST -> itemCount > 0 && doneCount == itemCount
    }

    fun matches(query: DiaryQuery, type: DiaryEntryType, effectiveDate: LocalDate, completed: Boolean): Boolean {
        if (query.day != null && query.day != effectiveDate) return false
        return when (query.quick) {
            QuickFilter.ALL -> true
            QuickFilter.NOTES -> type == DiaryEntryType.NOTE
            QuickFilter.REMINDERS -> type == DiaryEntryType.REMINDER
            QuickFilter.LISTS -> type == DiaryEntryType.LIST
            QuickFilter.COMPLETED -> completed
        }
    }
}
