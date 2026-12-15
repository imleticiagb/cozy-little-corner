package com.diariojaque.core.online

/** Resultado de um pedido a serviço online (contracts/online-services.md "Resultado comum"). */
sealed interface OnlineResult<out T> {
    data class Ok<T>(val value: T) : OnlineResult<T>

    /** Nenhum pedido saiu (desligado ou sem chave) ou a chave foi recusada. */
    data class Unavailable(val reason: Reason) : OnlineResult<Nothing>
    data object Offline : OnlineResult<Nothing>
    data object RateLimited : OnlineResult<Nothing>
    data object Error : OnlineResult<Nothing>

    enum class Reason { DISABLED, NO_KEY, KEY_REJECTED }
}

/** Frase curta de cada estado (FR-203); nunca inclui URL, chave ou mensagem crua do serviço. */
object OnlineMessages {
    const val DISABLED = "A busca online está desligada. Você pode ligar em Configurações ou cadastrar à mão."
    const val UNAVAILABLE = "Busca online indisponível. O cadastro à mão continua aqui."
    const val OFFLINE = "Sem internet agora. O cadastro à mão continua aqui."
    const val RATE_LIMITED = "Muitas buscas seguidas. Tente de novo em alguns minutos."
    const val ERROR = "A busca não respondeu. Tente de novo daqui a pouco."
    const val EMPTY = "Nada encontrado com esse nome."

    fun of(result: OnlineResult<*>): String? = when (result) {
        is OnlineResult.Ok -> null
        is OnlineResult.Unavailable -> if (result.reason == OnlineResult.Reason.DISABLED) DISABLED else UNAVAILABLE
        OnlineResult.Offline -> OFFLINE
        OnlineResult.RateLimited -> RATE_LIMITED
        OnlineResult.Error -> ERROR
    }
}
