package com.diariojaque.domain.music

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AlbumFilterTest {
    @Test
    fun textMatchesTitleOrArtistWithoutAccents() {
        assertTrue(AlbumFilter.matches(AlbumQuery("vesper"), "Vespertine", "Björk", ListenStatus.LISTENED, false))
        assertTrue(AlbumFilter.matches(AlbumQuery("BJORK"), "Vespertine", "Björk", ListenStatus.LISTENED, false))
        assertFalse(AlbumFilter.matches(AlbumQuery("ocean"), "Vespertine", "Björk", ListenStatus.LISTENED, false))
    }

    @Test
    fun statusesAreOr() {
        val q = AlbumQuery(statuses = setOf(ListenStatus.LISTENING, ListenStatus.LISTENED))
        assertTrue(AlbumFilter.matches(q, "A", "B", ListenStatus.LISTENING, false))
        assertTrue(AlbumFilter.matches(q, "A", "B", ListenStatus.LISTENED, false))
        assertFalse(AlbumFilter.matches(q, "A", "B", ListenStatus.WANT_TO_LISTEN, false))
    }

    @Test
    fun criteriaCombineWithAnd() {
        val q = AlbumQuery("blonde", setOf(ListenStatus.LISTENING), onlyFavorites = true)
        assertTrue(AlbumFilter.matches(q, "Blonde", "Frank Ocean", ListenStatus.LISTENING, true))
        assertFalse(AlbumFilter.matches(q, "Blonde", "Frank Ocean", ListenStatus.LISTENING, false))
        assertFalse(AlbumFilter.matches(q, "Blonde", "Frank Ocean", ListenStatus.LISTENED, true))
        assertTrue(AlbumFilter.matches(AlbumQuery(), "Qualquer", "Um", ListenStatus.WANT_TO_LISTEN, false))
        assertTrue(AlbumQuery().isEmpty)
    }
}
