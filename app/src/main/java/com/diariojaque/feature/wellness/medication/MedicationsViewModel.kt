package com.diariojaque.feature.wellness.medication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.DoseItem
import com.diariojaque.core.data.MedicationRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MedicationsViewModel(
    private val repository: MedicationRepository,
    private val time: TodayProvider,
    initialDate: LocalDate? = null,
) : ViewModel() {

    private val _date = MutableStateFlow(initialDate ?: time.todayDate())
    val date: StateFlow<LocalDate> = _date.asStateFlow()
    val today: StateFlow<LocalDate> = time.today

    val doses: StateFlow<List<DoseItem>?> = _date
        .flatMapLatest { repository.dosesFor(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun selectDate(date: LocalDate) {
        _date.value = date
    }

    fun toggle(dose: DoseItem) {
        viewModelScope.launch {
            val outcome = repository.setTaken(dose.medicationId, _date.value, dose.time, !dose.taken)
            _message.value = rewardMessage(outcome, time.zone())
        }
    }

    fun messageShown() {
        _message.value = null
    }
}
