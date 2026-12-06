package com.diariojaque.feature.house

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.Progress
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Casinha, coleção, guarda-roupa e decoração compartilham o mesmo estado de progresso. */
class HouseViewModel(private val repository: SelfCareRepository, private val time: TodayProvider) : ViewModel() {

    val progress: StateFlow<Progress?> = repository.progress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun care(action: CareAction) {
        viewModelScope.launch { _message.value = rewardMessage(repository.care(action), time.zone()) ?: "${action.label}: feito." }
    }

    fun announced(petId: Int) {
        viewModelScope.launch { repository.markUnlockAnnounced(petId) }
    }

    fun setActive(petId: Int) {
        viewModelScope.launch { repository.setActivePet(petId) }
    }

    fun rename(petId: Int, name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch { onResult(repository.renamePet(petId, name).exceptionOrNull()?.message) }
    }

    fun equip(petId: Int, itemId: String?, slot: Slot) {
        viewModelScope.launch { repository.equip(petId, itemId, slot) }
    }

    fun placeDecor(itemId: String, x: Float?, y: Float?) {
        viewModelScope.launch { repository.placeDecor(itemId, x, y) }
    }

    fun messageShown() {
        _message.value = null
    }
}
