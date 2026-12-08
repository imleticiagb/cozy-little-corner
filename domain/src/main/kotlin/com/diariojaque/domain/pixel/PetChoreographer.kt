package com.diariojaque.domain.pixel

import com.diariojaque.domain.gamification.CareAction
import kotlin.math.abs
import kotlin.random.Random

/** O que provoca uma reação do bichinho. */
sealed interface Trigger {
    data class Care(val action: CareAction) : Trigger
    /** Subir de nível ou liberar item (FR-111). */
    data object Celebrate : Trigger
}

/** O que o bichinho está fazendo agora (spec: entidade "Estado de animação do bichinho"). */
enum class PetActivity(val label: String) {
    IDLE("parado"),
    EATING("comendo"),
    PLAYING("brincando"),
    SLEEPING("dormindo"),
    CELEBRATING("celebrando"),
}

/** Um passo da coreografia; a UI executa os passos em ordem. */
sealed interface Step {
    data class ShowProp(val prop: Prop) : Step
    data object HideProp : Step
    /** Anda até [point] usando a animação de andar, se houver; sem ela, aparece lá. */
    data class WalkTo(val point: ArtPoint) : Step
    data class Play(val resolved: Resolved, val loops: Int = 1) : Step
    /** Fica nessa animação até a próxima ação ou até sair da Casinha. */
    data class Hold(val resolved: Resolved) : Step
}

/** Coreografia de cada ação para cada folha (FR-111, FR-119b; contracts/domain-rules.md). */
object PetChoreographer {
    private const val NEAR_PX = 4

    fun activityOf(trigger: Trigger): PetActivity = when (trigger) {
        Trigger.Celebrate -> PetActivity.CELEBRATING
        is Trigger.Care -> when (trigger.action) {
            CareAction.FEED -> PetActivity.EATING
            CareAction.PLAY -> PetActivity.PLAYING
            CareAction.SLEEP -> PetActivity.SLEEPING
            CareAction.PET -> PetActivity.CELEBRATING
        }
    }

    fun plan(sheet: SpriteSheet, trigger: Trigger, from: ArtPoint): List<Step> = when (trigger) {
        Trigger.Celebrate -> listOf(Step.Play(ClipResolver.resolve(sheet, ClipKind.JUMP)))
        is Trigger.Care -> when (trigger.action) {
            CareAction.FEED -> listOf(Step.ShowProp(Prop.BOWL)) +
                walk(from, RoomLayout.bowlApproach) +
                listOf(Step.Play(ClipResolver.resolve(sheet, ClipKind.GROOM)), Step.HideProp)
            CareAction.PET -> listOf(Step.Play(ClipResolver.resolve(sheet, ClipKind.GROOM)))
            CareAction.PLAY -> buildList {
                add(Step.ShowProp(Prop.TOY))
                sheet.clip(ClipKind.PAW)?.let { add(Step.Play(Resolved.Clip(it))) }
                add(Step.Play(ClipResolver.resolve(sheet, ClipKind.JUMP)))
                add(Step.HideProp)
            }
            CareAction.SLEEP -> walk(from, RoomLayout.bed) +
                Step.Hold(sheet.clip(ClipKind.SLEEP)?.let { Resolved.Clip(it) } ?: ClipResolver.resting(sheet))
        }
    }

    /** Quadro parado que representa [activity], para redução de movimento (FR-116). */
    fun stillFrame(sheet: SpriteSheet, activity: PetActivity): Resolved.Still {
        val kind = if (activity == PetActivity.SLEEPING) ClipKind.SLEEP else ClipKind.IDLE
        val clip = sheet.clip(kind) ?: sheet.clip(ClipKind.IDLE)
        return clip?.let { Resolved.Still(it.row, 0) } ?: ClipResolver.still(sheet)
    }

    /** Pequena variação enquanto parado: lamber-se ou andar até outro ponto do chão. */
    fun idleVariation(sheet: SpriteSheet, from: ArtPoint, random: Random): List<Step> {
        val options = buildList {
            sheet.clip(ClipKind.GROOM)?.let { add(listOf(Step.Play(Resolved.Clip(it)))) }
            sheet.clip(ClipKind.IDLE_ALT)?.let { add(listOf(Step.Play(Resolved.Clip(it)))) }
            if (sheet.has(ClipKind.WALK)) {
                val floor = RoomLayout.floor
                val target = ArtPoint(
                    random.nextInt(floor.x + 16, floor.right - 16),
                    random.nextInt(floor.y + 40, floor.bottom - 8),
                )
                add(walk(from, target))
            }
        }
        return if (options.isEmpty()) emptyList() else options[random.nextInt(options.size)]
    }

    /** Espera entre variações ociosas: 6 a 12 s. */
    fun nextIdleDelayMillis(random: Random): Long = random.nextLong(6_000, 12_001)

    private fun walk(from: ArtPoint, to: ArtPoint): List<Step> =
        if (abs(from.x - to.x) <= NEAR_PX && abs(from.y - to.y) <= NEAR_PX) emptyList() else listOf(Step.WalkTo(to))
}
