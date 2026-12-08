package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RoomBoundsTest {
    private fun assertPair(expected: Pair<Float, Float>, actual: Pair<Float, Float>) {
        assertEquals(expected.first, actual.first, 1e-4f)
        assertEquals(expected.second, actual.second, 1e-4f)
    }

    @Test
    fun clampContractTable() {
        assertPair(0.5f to 0.8f, RoomBounds.clamp(RoomArea.FLOOR, 0.5f, 0.8f))
        assertPair(0.5f to 140f / 256, RoomBounds.clamp(RoomArea.FLOOR, 0.5f, 0.1f))
        assertPair(136f / 144 to 0.9f, RoomBounds.clamp(RoomArea.FLOOR, 1.4f, 0.9f))
        assertPair(0.5f to 124f / 256, RoomBounds.clamp(RoomArea.WALL, 0.5f, 0.8f))
    }

    @Test
    fun legacySquareGoesToTheFloor() {
        assertPair(0.3f to 140f / 256, RoomBounds.fromLegacySquare(0.3f, 0f))
        assertPair(0.3f to 248f / 256, RoomBounds.fromLegacySquare(0.3f, 1f))
        val (x, y) = RoomBounds.fromLegacySquare(0.7f, 0.5f)
        assertPair(x to y, RoomBounds.clamp(RoomArea.FLOOR, x, y))
    }
}
