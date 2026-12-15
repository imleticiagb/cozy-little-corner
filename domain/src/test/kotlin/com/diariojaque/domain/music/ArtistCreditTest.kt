package com.diariojaque.domain.music

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ArtistCreditTest {
    @Test
    fun keepsOnlyTheFirstArtist() {
        assertEquals("Dua Lipa", ArtistCredit.primary("Dua Lipa e DaBaby"))
        assertEquals("DENNIS", ArtistCredit.primary("DENNIS, Xamã e LUDMILLA"))
        assertEquals("PEDRO SAMPAIO", ArtistCredit.primary("PEDRO SAMPAIO e El Bogueto"))
        assertEquals("Calvin Harris", ArtistCredit.primary("Calvin Harris feat. Rihanna"))
        assertEquals("Anitta", ArtistCredit.primary("Anitta & Becky G"))
        assertEquals("MC Kevin", ArtistCredit.primary("MC Kevin x MC Davi"))
        assertEquals("Drake", ArtistCredit.primary("Drake ft. Future"))
    }

    @Test
    fun leavesSingleNamesAlone() {
        assertEquals("Five Finger Death Punch", ArtistCredit.primary("Five Finger Death Punch"))
        assertEquals("Nickelback", ArtistCredit.primary("  Nickelback "))
        assertEquals("Camila Cabello", ArtistCredit.primary("Camila Cabello"))
        assertEquals("Lil Nas X", ArtistCredit.primary("Lil Nas X"))
        assertEquals("Florence and the Machine", ArtistCredit.primary("Florence and the Machine"))
    }
}
