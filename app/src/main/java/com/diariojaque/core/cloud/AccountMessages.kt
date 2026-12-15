package com.diariojaque.core.cloud

import com.diariojaque.domain.social.ContactQuery

/** Frases curtas e gentis da conta e das amizades (spec 004 FR-346; contracts/ui-and-navigation.md). */
object AccountMessages {
    const val UNAVAILABLE = "Indisponível nesta versão do app."
    const val OFFLINE = "Sem internet agora. Tente de novo mais tarde."
    const val FAILED = "Não deu certo agora. Tente de novo daqui a pouco."
    const val SENT = "Pedido enviado."
    const val BECAME_FRIENDS = "Vocês agora são amigas."
    const val ALREADY_FRIENDS = "Vocês já são amigas."
    const val ALREADY_SENT = "Você já mandou um pedido. Agora é esperar."
    const val IS_SELF = "Esse é o seu código."
    const val NOT_FOUND = "Não achamos ninguém com esse código ou e-mail."

    fun of(outcome: RequestOutcome): String = when (outcome) {
        RequestOutcome.SENT -> SENT
        RequestOutcome.BECAME_FRIENDS -> BECAME_FRIENDS
        RequestOutcome.ALREADY_FRIENDS -> ALREADY_FRIENDS
        RequestOutcome.ALREADY_SENT -> ALREADY_SENT
        RequestOutcome.IS_SELF -> IS_SELF
        RequestOutcome.NOT_FOUND -> NOT_FOUND
        RequestOutcome.INVALID -> ContactQuery.INVALID_MESSAGE
        RequestOutcome.OFFLINE -> OFFLINE
    }
}
