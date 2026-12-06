package com.diariojaque.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.HomeSummary
import com.diariojaque.core.data.HomeSummaryRepository
import com.diariojaque.core.data.WaterRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.water.WaterRules
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    repository: HomeSummaryRepository,
    private val water: WaterRepository,
    private val time: TodayProvider,
) : ViewModel() {

    val summary: StateFlow<HomeSummary?> = repository.summary.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** Atalho +200 ml sem sair da tela inicial (FR-006). */
    fun addWater() {
        viewModelScope.launch {
            _message.value = rewardMessage(water.add(time.todayDate(), WaterRules.SMALL), time.zone()) ?: "+${WaterRules.SMALL} ml registrados"
        }
    }

    fun messageShown() {
        _message.value = null
    }
}
