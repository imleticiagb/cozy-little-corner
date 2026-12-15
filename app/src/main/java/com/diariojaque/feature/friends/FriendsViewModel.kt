package com.diariojaque.feature.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.cloud.AccountGateway
import com.diariojaque.core.cloud.AccountMessages
import com.diariojaque.core.cloud.CloudResult
import com.diariojaque.core.cloud.CloudStore
import com.diariojaque.core.cloud.Person
import com.diariojaque.core.cloud.Profile
import com.diariojaque.core.cloud.Relations
import com.diariojaque.core.cloud.RequestOutcome
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.domain.social.ContactQuery
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** O que pede confirmação antes de acontecer (FR-314, FR-315). */
sealed interface FriendConfirm {
    data class Unfriend(val person: Person) : FriendConfirm
    data class Block(val person: Person) : FriendConfirm
}

data class FriendsUi(
    val query: String = "",
    val message: String? = null,
    val busy: Boolean = false,
    val confirm: FriendConfirm? = null,
)

/**
 * Amizades (spec 004 US2): pedir por código ou e-mail exato, aceitar, recusar, desistir, desfazer,
 * bloquear e desbloquear. As respostas são as frases de [AccountMessages].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FriendsViewModel(
    account: AccountGateway,
    private val cloud: CloudStore,
    settings: SettingsRepository,
) : ViewModel() {
    private val _ui = MutableStateFlow(FriendsUi())
    val ui: StateFlow<FriendsUi> = _ui.asStateFlow()

    /** Meu perfil: sessão + cópia local do apelido e do código. */
    val me: StateFlow<Profile?> = combine(account.session, settings.settings) { s, prefs ->
        val nickname = prefs.account.nickname
        val code = prefs.account.friendCode
        if (s == null || nickname == null || code == null) null else Profile(s.uid, nickname, code)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val relations: StateFlow<Relations> = account.session
        .flatMapLatest { s -> if (s == null) flowOf(Relations()) else cloud.relations(s.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Relations())

    fun setQuery(text: String) = _ui.update { it.copy(query = text, message = null) }

    fun send() {
        val profile = me.value ?: return
        if (_ui.value.busy) return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true, message = null) }
            val outcome = cloud.sendRequest(profile, ContactQuery.parse(_ui.value.query))
            val clear = outcome == RequestOutcome.SENT || outcome == RequestOutcome.BECAME_FRIENDS
            _ui.update { it.copy(busy = false, message = AccountMessages.of(outcome), query = if (clear) "" else it.query) }
        }
    }

    fun accept(person: Person) = act { me -> cloud.accept(me, person.uid) }

    /** Recusar um pedido recebido (sem avisar quem pediu, FR-312) ou desistir de um enviado. */
    fun drop(person: Person) = act { me -> cloud.dropRequest(me.uid, person.uid) }

    fun askUnfriend(person: Person) = _ui.update { it.copy(confirm = FriendConfirm.Unfriend(person)) }

    fun askBlock(person: Person) = _ui.update { it.copy(confirm = FriendConfirm.Block(person)) }

    fun cancelConfirm() = _ui.update { it.copy(confirm = null) }

    fun confirm() {
        when (val c = _ui.value.confirm) {
            is FriendConfirm.Unfriend -> act { me -> cloud.unfriend(me.uid, c.person.uid) }
            is FriendConfirm.Block -> act { me -> cloud.block(me.uid, c.person) }
            null -> Unit
        }
        _ui.update { it.copy(confirm = null) }
    }

    /** Desbloquear não refaz a amizade: é preciso um pedido novo (edge case). */
    fun unblock(person: Person) = act { me -> cloud.unblock(me.uid, person.uid) }

    private fun act(block: suspend (Profile) -> CloudResult<Unit>) {
        val profile = me.value ?: return
        viewModelScope.launch {
            val message = when (block(profile)) {
                is CloudResult.Ok -> null
                CloudResult.Offline -> AccountMessages.OFFLINE
                CloudResult.Failed -> AccountMessages.FAILED
            }
            _ui.update { it.copy(message = message) }
        }
    }
}
