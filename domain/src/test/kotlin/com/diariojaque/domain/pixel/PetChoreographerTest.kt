package com.diariojaque.domain.pixel

import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.gamification.PetCatalog
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class PetChoreographerTest {
    private val start = RoomLayout.home
    private fun clip(sheet: SpriteSheet, kind: ClipKind) = Resolved.Clip(sheet.clip(kind)!!)

    @Test
    fun catContractTable() {
        val cat = SpriteSheets.cat
        assertEquals(
            listOf(Step.ShowProp(Prop.BOWL), Step.WalkTo(RoomLayout.bowlApproach), Step.Play(clip(cat, ClipKind.GROOM)), Step.HideProp),
            PetChoreographer.plan(cat, Trigger.Care(CareAction.FEED), start),
        )
        assertEquals(
            listOf(Step.ShowProp(Prop.TOY), Step.Play(clip(cat, ClipKind.PAW)), Step.Play(clip(cat, ClipKind.JUMP)), Step.HideProp),
            PetChoreographer.plan(cat, Trigger.Care(CareAction.PLAY), start),
        )
        assertEquals(
            listOf(Step.WalkTo(RoomLayout.bed), Step.Hold(clip(cat, ClipKind.SLEEP))),
            PetChoreographer.plan(cat, Trigger.Care(CareAction.SLEEP), start),
        )
        assertEquals(listOf(Step.Play(clip(cat, ClipKind.GROOM))), PetChoreographer.plan(cat, Trigger.Care(CareAction.PET), start))
    }

    @Test
    fun hamsterAndGoldenFallBack() {
        val h = SpriteSheets.hamster
        assertEquals(listOf(Step.Play(clip(h, ClipKind.HAPPY))), PetChoreographer.plan(h, Trigger.Care(CareAction.PET), start))
        assertEquals(
            listOf(Step.ShowProp(Prop.TOY), Step.Play(clip(h, ClipKind.HAPPY)), Step.HideProp),
            PetChoreographer.plan(h, Trigger.Care(CareAction.PLAY), start),
        )
        assertEquals(
            listOf(Step.WalkTo(RoomLayout.bed), Step.Hold(Resolved.Still(0, 0))),
            PetChoreographer.plan(SpriteSheets.toffeeGolden, Trigger.Care(CareAction.SLEEP), start),
        )
    }

    /** SC-108: 13 bichinhos × 5 gatilhos, sem animação triste e sempre com reação. */
    @Test
    fun everyPetReactsToEveryTriggerWithoutSadAnimations() {
        val triggers = CareAction.entries.map { Trigger.Care(it) } + Trigger.Celebrate
        PetCatalog.pets.forEach { pet ->
            triggers.forEach { trigger ->
                val steps = PetChoreographer.plan(pet.sheet, trigger, start)
                val shown = steps.mapNotNull {
                    when (it) { is Step.Play -> it.resolved; is Step.Hold -> it.resolved; else -> null }
                }
                assertTrue(shown.isNotEmpty(), "${pet.species} $trigger")
                shown.filterIsInstance<Resolved.Clip>().forEach { assertFalse(it.clip.kind.isSad, "${pet.species} $trigger") }
            }
        }
    }

    @Test
    fun stillFramesForReducedMotion() {
        assertEquals(Resolved.Still(6, 0), PetChoreographer.stillFrame(SpriteSheets.cat, PetActivity.SLEEPING))
        assertEquals(Resolved.Still(0, 0), PetChoreographer.stillFrame(SpriteSheets.cat, PetActivity.EATING))
        assertEquals(Resolved.Still(0, 0), PetChoreographer.stillFrame(SpriteSheets.toffeeBunny, PetActivity.SLEEPING))
    }

    @Test
    fun idleVariationsStayOnTheFloorAndAvoidSadRows() {
        val random = Random(7)
        repeat(200) {
            PetCatalog.pets.forEach { pet ->
                PetChoreographer.idleVariation(pet.sheet, start, random).forEach { step ->
                    if (step is Step.WalkTo) {
                        val f = RoomLayout.floor
                        assertTrue(step.point.x in f.x..f.right && step.point.y in f.y..f.bottom)
                    }
                    if (step is Step.Play) assertFalse((step.resolved as Resolved.Clip).clip.kind.isSad)
                }
            }
            assertTrue(PetChoreographer.nextIdleDelayMillis(random) in 6_000..12_000)
        }
    }
}
