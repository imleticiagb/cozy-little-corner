package com.diariojaque.feature.wellness.water

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.WaterDay
import com.diariojaque.core.data.WaterRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.water.WaterRules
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
class WaterViewModel(
    private val repository: WaterRepository,
    private val time: TodayProvider,
    initialDate: LocalDate? = null,
) : ViewModel() {

    private val _date = MutableStateFlow(initialDate ?: time.todayDate())
    val date: StateFlow<LocalDate> = _date.asStateFlow()
    val today: StateFlow<LocalDate> = time.today

    val day: StateFlow<WaterDay> = _date
        .flatMapLatest { repository.day(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WaterDay(_date.value, 0, WaterRules.DEFAULT_GOAL))

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _goalError = MutableStateFlow<String?>(null)
    val goalError: StateFlow<String?> = _goalError.asStateFlow()

    fun selectDate(date: LocalDate) {
        _date.value = date
    }

    fun add(ml: Int) {
        viewModelScope.launch { _message.value = rewardMessage(repository.add(_date.value, ml), time.zone()) }
    }

    fun remove() {
        viewModelScope.launch { repository.remove(_date.value) }
    }

    fun setGoal(text: String) {
        val ml = text.trim().toIntOrNull()
        viewModelScope.launch {
            val result = if (ml == null) Result.failure(IllegalArgumentException()) else repository.setGoal(ml)
            _goalError.value = if (result.isSuccess) null else "Use um valor entre ${WaterRules.MIN_GOAL} e ${WaterRules.MAX_GOAL} ml."
        }
    }

    fun messageShown() {
        _message.value = null
    }
}
