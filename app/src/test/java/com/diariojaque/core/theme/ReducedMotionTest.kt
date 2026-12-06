package com.diariojaque.core.theme

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TweenSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReducedMotionTest {

    @Test
    fun reducedMotionSnapsEverything() {
        val motion = SketchMotion(reduced = true)
        assertTrue(motion.screenEnter<Float>() is SnapSpec)
        assertTrue(motion.press<Float>() is SnapSpec)
        assertTrue(motion.reveal<Float>() is SnapSpec)
        assertTrue(motion.tabCrossfade<Float>() is SnapSpec)
        assertNull(motion.loadingCycle<Float>())
        assertFalse(motion.useEnterBlur)
        assertFalse(motion.useEnterRise)
    }

    @Test
    fun normalMotionUsesConstitutionDurations() {
        val motion = SketchMotion(reduced = false)
        assertEquals(450, (motion.screenEnter<Float>() as TweenSpec).durationMillis)
        assertEquals(250, (motion.press<Float>() as TweenSpec).durationMillis)
        assertEquals(600, (motion.reveal<Float>() as TweenSpec).durationMillis)
        assertEquals(300, (motion.tabCrossfade<Float>() as TweenSpec).durationMillis)
        assertNotNull(motion.loadingCycle<Float>())
        assertTrue(motion.useEnterRise)
    }
}
