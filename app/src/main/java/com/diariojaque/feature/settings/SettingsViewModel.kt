package com.diariojaque.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.datastore.AppSettings
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.listening.ListeningRepository
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Estado do histórico local de músicas em Configurações (spec 003 US3). */
data class ListeningSettingsUi(
    val accessGranted: Boolean = false,
    /** Pedido de apagar aberto: quantas músicas serão apagadas. */
    val confirmClear: Int? = null,
    val notice: String? = null,
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    /** O build tem a chave do serviço? Sem ela a caixa fica desativada (FR-203, FR-204). */
    val hasKey: (OnlineService) -> Boolean = { false },
    private val listening: ListeningRepository? = null,
    private val hasAccess: () -> Boolean = { false },
) : ViewModel() {

    val state: StateFlow<AppSettings> = settings.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _listening = MutableStateFlow(ListeningSettingsUi(accessGranted = hasAccess()))
    val listeningUi: StateFlow<ListeningSettingsUi> = _listening.asStateFlow()

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    /** Liga ou desliga na hora (FR-201). */
    fun setOnline(service: OnlineService, enabled: Boolean) {
        viewModelScope.launch { settings.setOnline(service, enabled) }
    }

    fun setListeningOn(on: Boolean) {
        viewModelScope.launch { settings.setListeningOn(on) }
    }

    fun refreshAccess() = _listening.value.let { _listening.value = it.copy(accessGranted = hasAccess()) }

    /** Apagar tudo pede confirmação com a quantidade (Princípio IV). */
    fun askClear() {
        val repo = listening ?: return
        viewModelScope.launch { _listening.value = _listening.value.copy(confirmClear = repo.count(), notice = null) }
    }

    fun cancelClear() {
        _listening.value = _listening.value.copy(confirmClear = null)
    }

    fun confirmClear() {
        val repo = listening ?: return
        viewModelScope.launch {
            repo.clear()
            _listening.value = _listening.value.copy(confirmClear = null, notice = "Histórico de músicas apagado.")
        }
    }
}
