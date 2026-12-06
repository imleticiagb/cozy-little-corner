package com.diariojaque.domain.media

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MediaFilterTest {
    @Test
    fun normalizer() {
        assertEquals("mushishi — a", TextNormalizer.normalize("Mushishi — Ã"))
        assertEquals("coracao", TextNormalizer.normalize("Coração"))
    }

    @Test
    fun combinedFilters() {
        val q = MediaQuery("mus", setOf(MediaCategory.ANIME, MediaCategory.DORAMA), setOf(WatchStatus.WATCHING), onlyFavorites = true)
        assertTrue(MediaFilter.matches(q, "Mushishi", MediaCategory.ANIME, WatchStatus.WATCHING, true))
        assertFalse(MediaFilter.matches(q, "Mushishi", MediaCategory.MOVIE, WatchStatus.WATCHING, true))
        assertFalse(MediaFilter.matches(q, "Mushishi", MediaCategory.ANIME, WatchStatus.FINISHED, true))
        assertFalse(MediaFilter.matches(q, "Mushishi", MediaCategory.ANIME, WatchStatus.WATCHING, false))
        assertTrue(MediaFilter.matches(MediaQuery(), "Qualquer", MediaCategory.MOVIE, WatchStatus.FINISHED, false))
        assertTrue(MediaFilter.matches(MediaQuery("ÁGUA"), "Água Viva", MediaCategory.SERIES, WatchStatus.WATCHING, false))
    }

    @Test
    fun coverUrls() {
        assertTrue(MediaFilter.isValidCoverUrl("https://exemplo.org/capa.jpg"))
        assertTrue(MediaFilter.isValidCoverUrl("http://exemplo.org/capa.jpg"))
        assertFalse(MediaFilter.isValidCoverUrl("ftp://exemplo.org/capa.jpg"))
        assertFalse(MediaFilter.isValidCoverUrl("file:///sdcard/a.jpg"))
    }
}
