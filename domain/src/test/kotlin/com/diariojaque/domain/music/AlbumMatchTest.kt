package com.diariojaque.domain.music

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class AlbumMatchTest {
    private data class R(val title: String, val artist: String)

    private fun pick(list: List<R>, title: String, artist: String) =
        AlbumMatch.pick(list, title, artist, R::title, R::artist)

    private val blonde = R("Blonde", "Frank Ocean")
    private val dylan = R("Blonde on Blonde", "Bob Dylan")

    @Test
    fun picksSameTitleAndArtistIgnoringAccentsAndCase() {
        assertEquals(blonde, pick(listOf(dylan, blonde), "blonde", "FRANK OCEAN"))
        assertEquals(R("Vespertine", "Björk"), pick(listOf(R("Vespertine", "Björk")), "Vespertine", "Bjork"))
    }

    @Test
    fun acceptsArtistCreditThatStartsWithThePlayerArtist() {
        val duo = R("Pink Matter", "Frank Ocean & André 3000")
        assertEquals(duo, pick(listOf(duo), "Pink Matter", "Frank Ocean"))
    }

    @Test
    fun prefersExactArtistOverLongerCredit() {
        val credit = R("Blonde", "Frank Ocean & Friends")
        assertEquals(blonde, pick(listOf(credit, blonde), "Blonde", "Frank Ocean"))
    }

    @Test
    fun rejectsDifferentTitleOrArtist() {
        assertNull(pick(listOf(dylan), "Blonde", "Frank Ocean"))
        assertNull(pick(listOf(R("Blonde", "Cœur de pirate")), "Blonde", "Frank Ocean"))
        assertNull(pick(listOf(R("Blonde", "Frank Oceanic")), "Blonde", "Frank Ocean"))
        assertNull(pick(listOf(blonde), "", "Frank Ocean"))
    }
}
