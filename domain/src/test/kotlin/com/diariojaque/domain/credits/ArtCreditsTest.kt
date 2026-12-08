package com.diariojaque.domain.credits

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArtCreditsTest {
    @Test
    fun everyEntryHasAnAuthorAndPacksHaveAnAddress() {
        ArtCredits.all.forEach { assertTrue(it.author.isNotBlank(), it.work) }
        ArtCredits.all.filter { it.origin == ArtOrigin.PACK }.forEach { assertTrue(!it.address.isNullOrBlank(), it.work) }
    }

    @Test
    fun fourPacksAiAndUnknownAreMarked() {
        assertEquals(
            setOf("Elthen's Pixel Art Shop", "ToffeeCraft", "shubibubi", "Kelano Studio"),
            ArtCredits.all.filter { it.origin == ArtOrigin.PACK }.map { it.author }.toSet(),
        )
        assertEquals(2, ArtCredits.all.count { it.origin == ArtOrigin.AI })
        assertEquals(1, ArtCredits.all.count { it.origin == ArtOrigin.UNKNOWN })
    }
}
