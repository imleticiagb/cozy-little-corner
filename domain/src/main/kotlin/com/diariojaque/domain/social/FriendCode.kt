package com.diariojaque.domain.social

import kotlin.random.Random

/**
 * Código de amizade (spec 004 FR-302; contracts/domain-rules.md): 8 símbolos do alfabeto de
 * Crockford, sem I, L, O e U, que se confundem com números ou entre si. Mostrado como XXXX-XXXX.
 */
object FriendCode {
    const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
    const val LENGTH = 8

    fun generate(random: Random = Random.Default): String =
        buildString { repeat(LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) } }

    /** Maiúsculas, sem espaço nem hífen, O→0 e I/L→1; nulo se não sobrarem 8 símbolos válidos. */
    fun normalize(text: String): String? {
        val cleaned = text.uppercase()
            .filterNot { it.isWhitespace() || it == '-' }
            .map { c -> when (c) { 'O' -> '0'; 'I', 'L' -> '1'; else -> c } }
            .joinToString("")
        return cleaned.takeIf { it.length == LENGTH && it.all { c -> c in ALPHABET } }
    }

    fun display(code: String): String = if (code.length == LENGTH) "${code.take(4)}-${code.drop(4)}" else code
}
