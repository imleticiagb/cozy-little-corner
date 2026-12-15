package com.diariojaque.domain.online

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class DuplicateKeyTest {
    @Test
    fun ignoresCaseAccentsAndSpaces() {
        assertEquals(DuplicateKey.album("Vespertine", "Björk"), DuplicateKey.album(" VESPERTINE ", "bjork"))
    }

    @Test
    fun differentArtistsDiffer() {
        assertNotEquals(DuplicateKey.album("Blonde", "Frank Ocean"), DuplicateKey.album("Blonde", "Outra Pessoa"))
    }
}
