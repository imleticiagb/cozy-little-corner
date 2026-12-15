package com.diariojaque.feature.account

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.cloud.AccountGateway
import com.diariojaque.core.cloud.AccountMessages
import com.diariojaque.core.cloud.CloudResult
import com.diariojaque.core.cloud.CloudStore
import com.diariojaque.core.cloud.Profile
import com.diariojaque.core.cloud.Relations
import com.diariojaque.core.cloud.Session
import com.diariojaque.core.cloud.SignInResult
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.domain.social.Nickname
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado da seção "Conta e amizades" (spec 004 US1). */
data class AccountUi(
    val available: Boolean = false,
    val session: Session? = null,
    val profile: Profile? = null,
    /** Não nulo: mostrar a folha do apelido com este texto (primeira entrada ou "Trocar apelido"). */
    val nicknameDraft: String? = null,
    val nicknameError: String? = null,
    val message: String? = null,
    val busy: Boolean = false,
    /** Pedir confirmação para sair da conta. */
    val confirmSignOut: Boolean = false,
)

/**
 * Entrar com Google, escolher o apelido, mostrar o código e sair (spec 004 FR-300–FR-304). Sair
 * apaga só as preferências da conta; os registros do aparelho ficam (FR-301).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModel(
    private val account: AccountGateway,
    private val cloud: CloudStore,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val _ui = MutableStateFlow(AccountUi(available = account.available))
    val ui: StateFlow<AccountUi> = _ui.asStateFlow()

    /** Minhas relações, para a marquinha de pedidos e o cartão do Início (FR-312, FR-317). */
    val relations: StateFlow<Relations> = account.session
        .flatMapLatest { s -> if (s == null) flowOf(Relations()) else cloud.relations(s.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Relations())

    val pendingRequests: StateFlow<Int> = relations.map { it.received.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch {
            account.session.collect { s ->
                if (s == null) _ui.update { it.copy(session = null, profile = null, nicknameDraft = null) } else load(s)
            }
        }
    }

    private suspend fun load(session: Session) {
        _ui.update { it.copy(session = session) }
        val saved = settings.current().account
        val firstTime = saved.nickname == null
        when (val r = cloud.ensureProfile(session, saved.nickname ?: Nickname.suggestFrom(session.displayName))) {
            is CloudResult.Ok -> {
                settings.setAccountProfile(r.value.nickname, r.value.code, session.email)
                _ui.update { it.copy(profile = r.value, nicknameDraft = if (firstTime) r.value.nickname else it.nicknameDraft) }
            }
            else -> {
                // Sem internet: usa a cópia local, se houver (Princípio III).
                val local = if (saved.nickname != null && saved.friendCode != null) Profile(session.uid, saved.nickname, saved.friendCode) else null
                _ui.update { it.copy(profile = local, message = if (local == null) AccountMessages.OFFLINE else null) }
            }
        }
    }

    fun signIn(activity: Activity) {
        if (_ui.value.busy) return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true, message = null) }
            val message = when (account.signIn(activity)) {
                is SignInResult.Ok, SignInResult.Cancelled -> null
                SignInResult.Offline -> AccountMessages.OFFLINE
                SignInResult.Unavailable -> AccountMessages.UNAVAILABLE
                SignInResult.Failed -> AccountMessages.FAILED
            }
            _ui.update { it.copy(busy = false, message = message) }
        }
    }

    fun editNickname() = _ui.update { it.copy(nicknameDraft = it.profile?.nickname.orEmpty(), nicknameError = null) }

    fun changeDraft(text: String) = _ui.update { it.copy(nicknameDraft = text, nicknameError = null) }

    fun dismissNickname() = _ui.update { it.copy(nicknameDraft = null, nicknameError = null) }

    fun saveNickname() {
        val profile = _ui.value.profile ?: return
        val clean = Nickname.validate(_ui.value.nicknameDraft.orEmpty())
        if (clean == null) {
            _ui.update { it.copy(nicknameError = NICKNAME_ERROR) }
            return
        }
        viewModelScope.launch {
            when (cloud.setNickname(profile.uid, clean)) {
                is CloudResult.Ok -> {
                    settings.setNickname(clean)
                    _ui.update { it.copy(profile = profile.copy(nickname = clean), nicknameDraft = null) }
                }
                CloudResult.Offline -> _ui.update { it.copy(nicknameError = AccountMessages.OFFLINE) }
                CloudResult.Failed -> _ui.update { it.copy(nicknameError = AccountMessages.FAILED) }
            }
        }
    }

    fun askSignOut() = _ui.update { it.copy(confirmSignOut = true) }

    fun cancelSignOut() = _ui.update { it.copy(confirmSignOut = false) }

    /** Sai da conta: os registros do aparelho continuam (FR-301). */
    fun signOut() {
        viewModelScope.launch {
            // Limpa antes de desconectar: quando a tela volta ao "sem conta", já está tudo limpo.
            settings.clearAccount()
            account.signOut()
            _ui.update { AccountUi(available = account.available) }
        }
    }

    fun messageShown() = _ui.update { it.copy(message = null) }

    companion object {
        const val NICKNAME_ERROR = "O apelido precisa ter de 1 a 30 letras, numa linha só."
    }
}
