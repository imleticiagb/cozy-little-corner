package com.diariojaque.feature.wellness.medication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.MedicationRepository
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.medication.MedicationSchedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class MedicationForm(
    val name: String = "",
    val times: List<LocalTime> = emptyList(),
    val everyDay: Boolean = true,
    val days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val error: String? = null,
    val loaded: Boolean = false,
    val done: Boolean = false,
) {
    val daysMask: Int get() = if (everyDay) DaysMask.EVERY_DAY else DaysMask.of(days)
}

class MedicationEditViewModel(
    private val repository: MedicationRepository,
    time: TodayProvider,
    private val id: Long?,
) : ViewModel() {

    private val _form = MutableStateFlow(MedicationForm(startDate = time.todayDate(), loaded = id == null))
    val form: StateFlow<MedicationForm> = _form.asStateFlow()
    val isNew: Boolean get() = id == null

    init {
        if (id != null) {
            viewModelScope.launch {
                val details = repository.details(id)
                if (details == null) {
                    _form.update { it.copy(done = true) }
                    return@launch
                }
                val s = details.schedule
                _form.update {
                    it.copy(
                        name = details.name,
                        times = s.times,
                        everyDay = s.daysMask == DaysMask.EVERY_DAY,
                        days = DaysMask.days(s.daysMask).toSet(),
                        startDate = s.startDate,
                        endDate = s.endDate,
                        loaded = true,
                    )
                }
            }
        }
    }

    fun setName(value: String) = _form.update { it.copy(name = value.take(MedicationSchedule.MAX_NAME_LENGTH), error = null) }

    fun addTime(value: LocalTime) = _form.update { it.copy(times = (it.times + value).distinct().sorted(), error = null) }

    fun removeTime(value: LocalTime) = _form.update { it.copy(times = it.times - value) }

    fun replaceTime(old: LocalTime, new: LocalTime) = _form.update { it.copy(times = (it.times - old + new).distinct().sorted()) }

    fun setEveryDay(value: Boolean) = _form.update {
        it.copy(everyDay = value, days = if (value) DayOfWeek.entries.toSet() else it.days, error = null)
    }

    fun toggleDay(day: DayOfWeek) = _form.update {
        val days = if (day in it.days) it.days - day else it.days + day
        it.copy(everyDay = false, days = days, error = null)
    }

    fun setStart(value: LocalDate) = _form.update { it.copy(startDate = value, error = null) }

    fun setEnd(value: LocalDate?) = _form.update { it.copy(endDate = value, error = null) }

    fun save() {
        val f = _form.value
        val input = ScheduleInput(f.daysMask, f.times, f.startDate, f.endDate)
        viewModelScope.launch {
            val result = if (id == null) repository.create(f.name, input).map { } else repository.update(id, f.name, input)
            _form.update { form ->
                result.fold(onSuccess = { form.copy(done = true) }, onFailure = { e -> form.copy(error = e.message) })
            }
        }
    }

    fun delete() {
        val target = id ?: return
        viewModelScope.launch {
            repository.delete(target)
            _form.update { it.copy(done = true) }
        }
    }
}
