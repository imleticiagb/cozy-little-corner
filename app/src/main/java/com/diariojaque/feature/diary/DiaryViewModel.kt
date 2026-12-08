package com.diariojaque.feature.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.DiaryEntrySummary
import com.diariojaque.core.data.DiaryRepository
import com.diariojaque.core.data.UndoToken
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.domain.diary.QuickFilter
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** Filtros rápidos combinados com o dia e o calendário mensal (FR-054 a FR-058). */
@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModel(
    private val repository: DiaryRepository,
    private val time: TodayProvider,
    initialDay: LocalDate? = null,
    initialFilter: QuickFilter = QuickFilter.ALL,
) : ViewModel() {

    private val _query = MutableStateFlow(DiaryQuery(initialFilter, initialDay))
    val query: StateFlow<DiaryQuery> = _query.asStateFlow()

    val entries: StateFlow<List<DiaryEntrySummary>?> = _query
        .flatMapLatest { repository.entries(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _calendarMonth = MutableStateFlow<YearMonth?>(null)
    val calendarMonth: StateFlow<YearMonth?> = _calendarMonth.asStateFlow()

    val markedDays: StateFlow<Set<LocalDate>> = _calendarMonth
        .flatMapLatest { month -> if (month == null) flowOf(emptySet()) else repository.daysWithEntries(month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _undo = MutableStateFlow<UndoToken?>(null)
    val undo: StateFlow<UndoToken?> = _undo.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun today(): LocalDate = time.todayDate()

    fun setFilter(filter: QuickFilter) = _query.update { it.copy(quick = filter) }

    fun clearDay() = _query.update { it.copy(day = null) }

    fun openCalendar() {
        _calendarMonth.value = YearMonth.from(_query.value.day ?: time.todayDate())
    }

    fun changeMonth(month: YearMonth) {
        _calendarMonth.value = month
    }

    fun closeCalendar() {
        _calendarMonth.value = null
    }

    /** Tocar num dia fecha o calendário e filtra imediatamente (FR-058). */
    fun pickDay(day: LocalDate) {
        _query.update { it.copy(day = day) }
        _calendarMonth.value = null
    }

    fun toggleReminder(summary: DiaryEntrySummary) {
        viewModelScope.launch {
            _message.value = rewardMessage(repository.setReminderCompleted(summary.entry.id, !summary.entry.completed), time.zone())
        }
    }

    /** Marca ou desmarca um item direto do cartão da lista (to-do). */
    fun toggleItem(itemId: Long, done: Boolean) {
        viewModelScope.launch {
            _message.value = rewardMessage(repository.setItemDone(itemId, done), time.zone())
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { _undo.value = repository.delete(id) }
    }

    fun undoDelete() {
        val token = _undo.value ?: return
        viewModelScope.launch {
            repository.undo(token)
            _undo.value = null
        }
    }

    fun undoExpired() {
        _undo.value = null
    }

    fun messageShown() {
        _message.value = null
    }
}
