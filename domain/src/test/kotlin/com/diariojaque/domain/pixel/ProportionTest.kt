package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.round

/**
 * Bichinhos e objetos proporcionais ao gato cinza. As faixas valem antes de
 * [SpriteSheets.PET_SIZE] (gato = 12 px), que aumenta todos juntos.
 */
class ProportionTest {
    /** Altura visível do primeiro quadro parado de cada folha, medida nas imagens. */
    private val visibleHeight = mapOf(
        SpriteSheets.cat to 12, SpriteSheets.hamster to 18, SpriteSheets.ourico to 15,
        SpriteSheets.tartaruga to 13, SpriteSheets.axolote to 13, SpriteSheets.patinho to 19,
        SpriteSheets.sapo to 14, SpriteSheets.cobra to 9, SpriteSheets.peixinho to 14,
        SpriteSheets.toffeeCat to 45, SpriteSheets.toffeeCatBlack to 45,
        SpriteSheets.toffeeBunny to 18, SpriteSheets.toffeeGolden to 29,
    )

    private fun sceneHeight(sheet: SpriteSheet) = round(visibleHeight.getValue(sheet) * sheet.displayScale / SpriteSheets.PET_SIZE).toInt()

    @Test
    fun everyPetHasAMeasuredHeight() {
        assertTrue(visibleHeight.keys.containsAll(SpriteSheets.all))
    }

    @Test
    fun smallAnimalsAreSmallerThanTheCat() {
        listOf(SpriteSheets.hamster, SpriteSheets.ourico, SpriteSheets.tartaruga, SpriteSheets.axolote,
            SpriteSheets.patinho, SpriteSheets.sapo, SpriteSheets.cobra, SpriteSheets.peixinho, SpriteSheets.toffeeBunny)
            .forEach { assertTrue(sceneHeight(it) in 4..10, "${it.resource}: ${sceneHeight(it)} px") }
    }

    @Test
    fun catsMatchAndTheDogIsBigger() {
        assertTrue(sceneHeight(SpriteSheets.toffeeCat) in 11..14)
        assertTrue(sceneHeight(SpriteSheets.toffeeGolden) in 14..20)
    }

    @Test
    fun bowlAndToyAreSmallerThanTheCat() {
        val bowl = PixelAtlas.props.getValue(Prop.BOWL)
        val toy = PixelAtlas.props.getValue(Prop.TOY)
        val cat = round(12 * SpriteSheets.PET_SIZE).toInt()
        assertTrue(bowl.displayHeight < cat && bowl.displayWidth <= cat, "tigela ${bowl.displayWidth} × ${bowl.displayHeight}, gato $cat")
        assertTrue(toy.displayHeight <= cat / 2, "brinquedo ${toy.displayHeight}")
    }
}
