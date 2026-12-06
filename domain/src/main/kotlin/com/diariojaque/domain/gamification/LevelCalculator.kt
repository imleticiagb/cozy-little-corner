package com.diariojaque.domain.gamification

/** Cada nível exige 100 XP acumulados (FR-066). */
object LevelCalculator {
    const val XP_PER_LEVEL = 100

    fun level(totalXp: Int): Int = 1 + totalXp.coerceAtLeast(0) / XP_PER_LEVEL

    /** (XP dentro do nível atual, XP necessário para o próximo). */
    fun progressInLevel(totalXp: Int): Pair<Int, Int> = (totalXp.coerceAtLeast(0) % XP_PER_LEVEL) to XP_PER_LEVEL
}
