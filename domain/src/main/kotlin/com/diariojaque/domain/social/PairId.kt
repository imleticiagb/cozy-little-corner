package com.diariojaque.domain.social

/** Id da amizade entre duas contas, igual dos dois lados (contracts/domain-rules.md). */
object PairId {
    fun of(a: String, b: String): String = if (a <= b) "${a}_$b" else "${b}_$a"
}
