package com.diariojaque.feature.wellness.meals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.MealDayGroup
import com.diariojaque.core.data.MealRepository
import com.diariojaque.core.data.UndoToken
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
class MealsViewModel(private val repository: MealRepository, initialDay: LocalDate? = null) : ViewModel() {

    private val _day = MutableStateFlow(initialDay)
    val day: StateFlow<LocalDate?> = _day.asStateFlow()

    val groups: StateFlow<List<MealDayGroup>?> = _day
        .flatMapLatest { repository.history(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _undo = MutableStateFlow<UndoToken?>(null)
    val undo: StateFlow<UndoToken?> = _undo.asStateFlow()

    fun filterDay(day: LocalDate?) {
        _day.value = day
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
}
