package com.diariojaque.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PetCatalogTest {

    @Test
    fun thirteenPetsInFixedOrder() {
        assertEquals(13, PetCatalog.pets.size)
        assertEquals((1..13).toList(), PetCatalog.pets.map { it.id })
        assertEquals((0..12).map { it * 150 }, PetCatalog.pets.map { it.xpRequired })
        assertEquals("gato", PetCatalog.pet(1).species)
        assertEquals("cobra", PetCatalog.pet(13).species)
    }

    @Test
    fun legacyNamesKeepTheirPosition() {
        assertEquals(PetCatalog.legacyDefaultNames, PetCatalog.pets.take(10).map { it.defaultName })
    }

    @ParameterizedTest
    @CsvSource("0,1", "149,1", "150,2", "1000,7", "1600,11", "1800,13", "5000,13")
    fun unlockThresholds(xp: Int, pets: Int) {
        assertEquals(pets, PetCatalog.unlockedAt(xp).size)
    }
}
