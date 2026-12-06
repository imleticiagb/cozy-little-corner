package com.diariojaque.domain.water

/** Regras de água (FR-020 a FR-024). */
object WaterRules {
    const val DEFAULT_GOAL = 2000
    const val MIN_GOAL = 250
    const val MAX_GOAL = 10_000
    const val MAX_TOTAL = 10_000
    const val SMALL = 200
    const val LARGE = 400

    fun add(total: Int, ml: Int): Int = (total + ml).coerceAtMost(MAX_TOTAL)

    fun remove(total: Int, ml: Int = SMALL): Int = (total - ml).coerceAtLeast(0)

    fun isValidGoal(goal: Int): Boolean = goal in MIN_GOAL..MAX_GOAL

    /** Percentual inteiro, arredondado para baixo; pode passar de 100. */
    fun percent(total: Int, goal: Int): Int = if (goal <= 0) 0 else total * 100 / goal

    /** Fração para o desenho em aquarela, limitada a 1. */
    fun fillFraction(total: Int, goal: Int): Float = if (goal <= 0) 0f else (total.toFloat() / goal).coerceIn(0f, 1f)
}
