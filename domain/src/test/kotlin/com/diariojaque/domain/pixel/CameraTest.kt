package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class CameraTest {
    @ParameterizedTest
    @CsvSource("288,72,96", "336,84,112", "200,64,85", "800,144,192")
    fun viewportFollowsAvailableWidth(widthDp: Int, w: Int, h: Int) {
        assertEquals(w to h, Camera.viewport(widthDp))
    }

    @Test
    fun followsThePetShowingTheFootOfTheWallAndStaysInsideTheRoom() {
        // Bichinho a 14 px do pé da janela (15% de 96): o resto mostra o chão e o pé da parede.
        assertEquals(ArtRect(48, 118, 72, 96), Camera.follow(ArtPoint(84, 200), 72, 96))
        val corner = Camera.follow(ArtPoint(140, 250), 72, 96)
        assertEquals(ArtRect(72, 160, 72, 96), corner)
        val bed = Camera.follow(RoomLayout.bed, 72, 96)
        assertEquals(0, bed.x)
        assertTrue(RoomLayout.bed.y in bed.y..bed.bottom)
    }
}
