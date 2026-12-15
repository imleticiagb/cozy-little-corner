package com.diariojaque.domain.online

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OnlineTextTest {
    @Test
    fun queryNeedsTwoCharacters() {
        assertNull(OnlineText.query(""))
        assertNull(OnlineText.query("  m "))
        assertEquals("mu", OnlineText.query(" mu "))
    }

    @Test
    fun titleIsTrimmedAndCut() {
        assertEquals(120, OnlineText.title("a".repeat(121)).length)
        assertEquals("Dark", OnlineText.title("  Dark "))
    }

    @Test
    fun synopsisLimits() {
        assertNull(OnlineText.synopsis(null))
        assertNull(OnlineText.synopsis("   "))
        val exact = "b".repeat(2000)
        assertEquals(exact, OnlineText.synopsis(exact))
        val cut = OnlineText.synopsis("c".repeat(2001))!!
        assertEquals(2000, cut.length)
        assertTrue(cut.endsWith("…"))
    }

    @Test
    fun years() {
        assertEquals(2003, OnlineText.year("2003-10-23"))
        assertEquals(1998, OnlineText.year("1998"))
        assertNull(OnlineText.year(""))
        assertNull(OnlineText.year(null))
        assertNull(OnlineText.year("sem data"))
    }

}
