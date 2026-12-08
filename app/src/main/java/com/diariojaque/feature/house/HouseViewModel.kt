package com.diariojaque.feature.house

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.Progress
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.gamification.LevelCalculator
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.pixel.PetActivity
import com.diariojaque.domain.pixel.PetChoreographer
import com.diariojaque.domain.pixel.Trigger
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Uma reação pedida ao bichinho; [id] muda a cada pedido para a cena recomeçar a coreografia. */
data class Reaction(val id: Long, val triggers: List<Trigger>)

/**
 * Casinha, coleção e decoração compartilham o mesmo estado de progresso. A coreografia em si
 * vem de [PetChoreographer]; aqui só se decide qual reação tocar e o que o bichinho está
 * fazendo, para o leitor de tela (FR-117).
 */
class HouseViewModel(private val repository: SelfCareRepository, private val time: TodayProvider) : ViewModel() {

    val progress: StateFlow<Progress?> = repository.progress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _reaction = MutableStateFlow<Reaction?>(null)
    val reaction: StateFlow<Reaction?> = _reaction.asStateFlow()

    private val _activity = MutableStateFlow(PetActivity.IDLE)
    val activity: StateFlow<PetActivity> = _activity.asStateFlow()

    private var nextId = 0L

    /** Efeito, XP e reação (FR-062, FR-111). Uma nova ação interrompe a anterior. */
    fun care(action: CareAction) {
        viewModelScope.launch {
            val outcome = repository.care(action)
            val before = outcome.totalXp - outcome.granted
            val levelUp = LevelCalculator.level(outcome.totalXp) > LevelCalculator.level(before)
            val celebrate = levelUp || outcome.newPets.isNotEmpty() || outcome.newItems.isNotEmpty()
            val care = Trigger.Care(action)
            _reaction.value = Reaction(++nextId, if (celebrate && action != CareAction.SLEEP) listOf(care, Trigger.Celebrate) else listOf(care))
            _activity.value = PetChoreographer.activityOf(care)
            _message.value = rewardMessage(outcome, time.zone()) ?: "${action.label}: feito."
        }
    }

    /** A cena terminou a coreografia (exceto dormir, que fica até a próxima ação). */
    fun reactionFinished(id: Long) {
        if (_reaction.value?.id == id && _activity.value != PetActivity.SLEEPING) _activity.value = PetActivity.IDLE
    }

    /** Ao sair da Casinha, o bichinho volta a ficar parado e acordado (caso de borda da spec). */
    fun leftHouse() {
        _reaction.value = null
        _activity.value = PetActivity.IDLE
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

    fun placeItem(itemId: String, x: Float, y: Float) {
        viewModelScope.launch { repository.placeItem(itemId, x, y) }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch { repository.removeItem(itemId) }
    }

    fun messageShown() {
        _message.value = null
    }

    companion object {
        /** Convite gentil para a necessidade mais baixa, se alguma estiver abaixo de 60 (FR-113). */
        fun nudge(vitals: PetVitals): String? {
            val lowest = listOf(
                vitals.hunger to "Que tal um lanchinho?",
                vitals.mood to "Que tal brincar um pouquinho?",
                vitals.affection to "Um carinho cairia bem.",
                vitals.rest to "Talvez seja hora de um cochilo.",
            ).minBy { it.first }
            return lowest.second.takeIf { lowest.first < NUDGE_BELOW }
        }

        const val NUDGE_BELOW = 60
    }
}
