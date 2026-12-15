package com.diariojaque.feature.common

import com.diariojaque.core.online.OnlineMessages
import com.diariojaque.core.online.OnlineResult
import com.diariojaque.domain.online.OnlineText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado da busca online mostrado na tela (research.md §R8). */
data class OnlineSearchUi<T>(
    val query: String = "",
    val results: List<T> = emptyList(),
    /** Frase curta do estado (FR-203) ou `null`. */
    val status: String? = null,
    /** Mostrar o cartão de consentimento antes de qualquer envio (FR-200). */
    val needsConsent: Boolean = false,
)

/**
 * Busca enquanto digita, compartilhada por obras e álbuns: espera 350 ms sem digitação, exige 2
 * letras e cancela a busca anterior (só a última vale). O consentimento é pedido no primeiro
 * foco; "Só cadastro manual" não pergunta de novo enquanto a tela estiver aberta.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class OnlineSearchController<T>(
    private val scope: CoroutineScope,
    private val hasKey: Boolean,
    private val isEnabled: suspend () -> Boolean,
    private val enable: suspend () -> Unit,
    private val search: suspend (String) -> OnlineResult<List<T>>,
    debounceMillis: Long = DEBOUNCE_MS,
) {
    private val _ui = MutableStateFlow(OnlineSearchUi<T>())
    val ui: StateFlow<OnlineSearchUi<T>> = _ui.asStateFlow()

    /** Texto + contador de nova tentativa (depois de permitir, a mesma busca roda de novo). */
    private val trigger = MutableStateFlow("" to 0)
    private var declined = false

    init {
        trigger
            .debounce(debounceMillis)
            .transformLatest { (text, _) ->
                val q = OnlineText.query(text)
                if (q == null) {
                    emit(Outcome.Idle)
                } else {
                    emit(Outcome.Loading)
                    emit(Outcome.Done(search(q)))
                }
            }
            .onEach { outcome -> apply(outcome) }
            .launchIn(scope)
    }

    fun onQueryChange(text: String) {
        _ui.update { it.copy(query = text) }
        trigger.update { text to it.second }
    }

    /** Primeiro foco no campo: pede consentimento se o serviço estiver desligado e houver chave. */
    fun onFocus() {
        if (!hasKey) {
            _ui.update { it.copy(status = OnlineMessages.UNAVAILABLE) }
            return
        }
        if (declined) return
        scope.launch { if (!isEnabled()) _ui.update { it.copy(needsConsent = true) } }
    }

    fun allow() {
        scope.launch {
            enable()
            _ui.update { it.copy(needsConsent = false) }
            trigger.update { it.first to it.second + 1 }
        }
    }

    fun manualOnly() {
        declined = true
        _ui.update { it.copy(needsConsent = false, status = OnlineMessages.DISABLED, results = emptyList()) }
    }

    /** Depois de escolher um resultado, a lista some e o texto fica. */
    fun clearResults() = _ui.update { it.copy(results = emptyList(), status = null) }

    private fun apply(outcome: Outcome<T>) = _ui.update { ui ->
        when (outcome) {
            Outcome.Idle -> ui.copy(results = emptyList(), status = if (declined) OnlineMessages.DISABLED else null)
            Outcome.Loading -> ui.copy(status = SEARCHING)
            is Outcome.Done -> when (val r = outcome.result) {
                is OnlineResult.Ok -> ui.copy(results = r.value, status = if (r.value.isEmpty()) OnlineMessages.EMPTY else null)
                else -> ui.copy(results = emptyList(), status = OnlineMessages.of(r))
            }
        }
    }

    private sealed interface Outcome<out T> {
        data object Idle : Outcome<Nothing>
        data object Loading : Outcome<Nothing>
        data class Done<T>(val result: OnlineResult<List<T>>) : Outcome<T>
    }

    companion object {
        const val DEBOUNCE_MS = 350L
        const val SEARCHING = "Buscando…"
    }
}
