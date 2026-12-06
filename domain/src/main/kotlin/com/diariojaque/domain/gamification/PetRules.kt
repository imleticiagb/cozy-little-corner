package com.diariojaque.domain.gamification

import java.time.Duration
import java.time.Instant

/** Humor, Fome, Carinho e Descanso: 0–100, maior = necessidade atendida (FR-061). */
data class PetVitals(val mood: Int, val hunger: Int, val affection: Int, val rest: Int) {
    companion object {
        const val START = 75
        const val MAX = 100
        val Initial = PetVitals(START, START, START, START)
    }
}

enum class CareAction(val xpSource: XpSource, val label: String) {
    FEED(XpSource.CARE_FEED, "Alimentar"),
    PET(XpSource.CARE_PET, "Fazer carinho"),
    SLEEP(XpSource.CARE_SLEEP, "Colocar para dormir"),
    PLAY(XpSource.CARE_PLAY, "Brincar"),
}

/** Efeitos das ações de cuidado (FR-062). Sempre se aplicam, com ou sem XP. */
object CareRules {
    fun apply(v: PetVitals, action: CareAction): PetVitals = when (action) {
        CareAction.FEED -> v.copy(hunger = cap(v.hunger + 25))
        CareAction.PET -> v.copy(affection = cap(v.affection + 20), mood = cap(v.mood + 5))
        CareAction.SLEEP -> v.copy(rest = cap(v.rest + 30))
        CareAction.PLAY -> v.copy(mood = cap(v.mood + 20))
    }

    private fun cap(value: Int) = value.coerceAtMost(PetVitals.MAX)
}

/**
 * Decaimento suave calculado ao abrir o app (FR-061a, research.md §R7): −5 por indicador a
 * cada 3 h completas, nunca abaixo de 50 ("tranquilo"). A âncora avança só pelos passos
 * aplicados, preservando o tempo restante. Relógio que volta no tempo não altera nada.
 */
object PetDecay {
    const val FLOOR = 50
    const val STEP = 5
    val INTERVAL: Duration = Duration.ofHours(3)

    data class Result(val vitals: PetVitals, val newAnchor: Instant)

    fun apply(v: PetVitals, anchor: Instant, now: Instant): Result {
        if (now.isBefore(anchor)) return Result(v, now)
        val steps = Duration.between(anchor, now).toMillis() / INTERVAL.toMillis()
        if (steps == 0L) return Result(v, anchor)
        val drop = (steps * STEP).coerceAtMost(PetVitals.MAX.toLong()).toInt()
        fun decay(value: Int) = if (value <= FLOOR) value else (value - drop).coerceAtLeast(FLOOR)
        return Result(
            vitals = PetVitals(decay(v.mood), decay(v.hunger), decay(v.affection), decay(v.rest)),
            newAnchor = anchor.plus(INTERVAL.multipliedBy(steps)),
        )
    }
}
