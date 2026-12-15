package com.diariojaque.core.online

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.testing.FakeHttp
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.fixture
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T036: mapeamento do TMDB com respostas salvas. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class TmdbClientTest {
    private val env = TestEnv()
    private val http = FakeHttp { 200 to fixture("tmdb_multi_mushishi.json") }
    private val online = OnlineServices(env.settings, http.client, "token-falso")

    @Before
    fun enable() = runBlocking { env.settings.setOnline(OnlineService.TMDB, true) }

    @After
    fun tearDown() = env.close()

    private fun ok(result: OnlineResult<List<WorkSearchResult>>) = (result as OnlineResult.Ok).value

    @Test
    fun mapsMoviesAndSeriesAndSkipsPeople() = runBlocking {
        val results = ok(online.searchWorks("mushishi"))
        assertEquals(2, results.size)
        val anime = results[0]
        assertEquals("tv:31910", anime.ref)
        assertEquals("Mushi-Shi", anime.title)
        assertEquals(2005, anime.year)
        assertEquals(MediaCategory.ANIME, anime.category)
        assertEquals("https://image.tmdb.org/t/p/w342/mushishi.jpg", anime.posterUrl)
        assertEquals("https://image.tmdb.org/t/p/w154/mushishi.jpg", anime.thumbUrl)
        assertTrue(anime.overview!!.startsWith("Ginko"))
        val movie = results[1]
        assertEquals(MediaCategory.MOVIE, movie.category)
        assertNull("sem capa", movie.posterUrl)
        assertNull("sinopse vazia vira nula", movie.overview)
    }

    @Test
    fun sendsTokenInHeaderAndPortugueseQuery() = runBlocking {
        online.searchWorks("  mushishi ")
        val request = http.requests.single()
        assertEquals("Bearer token-falso", request.header("Authorization"))
        assertEquals("mushishi", request.url.queryParameter("query"))
        assertEquals("pt-BR", request.url.queryParameter("language"))
        assertEquals("false", request.url.queryParameter("include_adult"))
        assertNull("a chave nunca vai na URL", request.url.queryParameter("api_key"))
    }

    @Test
    fun referenceWorksGetTheExpectedCategory() = runBlocking {
        http.respond = { 200 to fixture("tmdb_multi_sc202.json") }
        val byTitle = ok(online.searchWorks("sc202")).associate { it.title to it.category }
        val expected = mapOf(
            "A Viagem de Chihiro" to MediaCategory.MOVIE, "Parasita" to MediaCategory.MOVIE,
            "O Fabuloso Destino de Amélie Poulain" to MediaCategory.MOVIE, "Central do Brasil" to MediaCategory.MOVIE,
            "Your Name." to MediaCategory.MOVIE, "Breaking Bad" to MediaCategory.SERIES, "Dark" to MediaCategory.SERIES,
            "Mushi-Shi" to MediaCategory.ANIME, "Fullmetal Alchemist: Brotherhood" to MediaCategory.ANIME,
            "Pousando no Amor" to MediaCategory.DORAMA,
        )
        assertEquals(expected, byTitle)
    }

    @Test
    fun errorsBecomeShortStates() = runBlocking {
        http.respond = { 401 to fixture("tmdb_401.json") }
        assertEquals(OnlineResult.Unavailable(OnlineResult.Reason.KEY_REJECTED), online.searchWorks("dark"))
        http.respond = { 429 to "{}" }
        assertEquals(OnlineResult.RateLimited, online.searchWorks("dark"))
        http.respond = { 500 to "{}" }
        assertEquals(OnlineResult.Error, online.searchWorks("dark"))
        http.respond = { 200 to "isto não é json" }
        assertEquals(OnlineResult.Error, online.searchWorks("dark"))
        http.respond = { null }
        assertEquals(OnlineResult.Offline, online.searchWorks("dark"))
    }

    @Test
    fun atMostTwentyResults() = runBlocking {
        val many = (1..30).joinToString(",") { """{"id": $it, "media_type": "movie", "title": "Filme $it"}""" }
        http.respond = { 200 to """{"results": [$many]}""" }
        assertEquals(20, ok(online.searchWorks("filme")).size)
    }
}
