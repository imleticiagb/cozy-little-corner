package com.diariojaque.core.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PencilPathTest {

    private val size = Size(300f, 120f)

    @Test
    fun sameSeedGivesSameOutline() {
        assertEquals(PencilPath.roundRectPoints(size, 30f, 42, 2f), PencilPath.roundRectPoints(size, 30f, 42, 2f))
        assertEquals(PencilPath.circlePoints(Offset(50f, 50f), 40f, 9, 2f), PencilPath.circlePoints(Offset(50f, 50f), 40f, 9, 2f))
    }

    @Test
    fun differentSeedsTremble() {
        assertNotEquals(PencilPath.roundRectPoints(size, 30f, 1, 2f), PencilPath.roundRectPoints(size, 30f, 2, 2f))
    }

    @Test
    fun tremorStaysWithinAmplitude() {
        val amplitude = 2f
        val trembling = PencilPath.roundRectPoints(size, 30f, 5, amplitude)
        val clean = PencilPath.roundRectPoints(size, 30f, 5, 0f)
        trembling.zip(clean).forEach { (a, b) ->
            assertTrue(abs(a.x - b.x) <= amplitude + 0.01f && abs(a.y - b.y) <= amplitude + 0.01f)
        }
    }

    @Test
    fun noiseIsBounded() {
        for (i in 0 until 500) {
            val n = PencilPath.noise(i * 0.137f, 77)
            assertTrue(n in -1f..1f)
        }
    }
}
