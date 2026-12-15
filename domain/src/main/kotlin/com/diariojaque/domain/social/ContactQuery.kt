package com.diariojaque.domain.social

import java.security.MessageDigest

/** O que a pessoa digitou para achar uma amiga: código ou e-mail exato (spec 004 FR-310). */
sealed interface ContactQuery {
    data class Code(val code: String) : ContactQuery

    /** O e-mail nunca sai em texto: só o SHA-256 dele em minúsculas (research.md §R6). */
    data class Email(val hashHex: String) : ContactQuery
    data object Invalid : ContactQuery

    companion object {
        const val INVALID_MESSAGE = "Digite um código de 8 letras ou um e-mail."

        fun parse(text: String): ContactQuery {
            val trimmed = text.trim()
            if ('@' in trimmed) {
                val email = trimmed.lowercase()
                val valid = email.count { it == '@' } == 1 && email.substringBefore('@').isNotEmpty() &&
                    email.substringAfter('@').contains('.') && email.none { it.isWhitespace() }
                return if (valid) Email(emailHash(email)) else Invalid
            }
            return FriendCode.normalize(trimmed)?.let(::Code) ?: Invalid
        }

        fun emailHash(email: String): String =
            MessageDigest.getInstance("SHA-256").digest(email.trim().lowercase().toByteArray())
                .joinToString("") { "%02x".format(it) }
    }
}
