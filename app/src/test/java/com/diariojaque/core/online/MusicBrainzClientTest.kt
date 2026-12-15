package com.diariojaque.core.online

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.musicFakeHttp
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T044 (ADR 0013): busca de álbuns no MusicBrainz com resposta salva. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MusicBrainzClientTest {
    private val env = TestEnv()
    private val http = musicFakeHttp()
    private val online = OnlineServices(env.settings, http.client, "")

    @Before
    fun enable() = runBlocking { env.settings.setOnline(OnlineService.MUSICBRAINZ, true) }

    @After
    fun tearDown() = env.close()

    @Test
    fun albumSearch() = runBlocking {
        val albums = (online.searchAlbums("blonde") as OnlineResult.Ok).value
        assertEquals(listOf("Blonde", "Blonde on Blonde", "Blonde Duets"), albums.map { it.title })
        assertEquals("Frank Ocean", albums[0].artist)
        assertEquals("Primeira Pessoa & Segunda Pessoa", albums[2].artist)
        assertEquals("0da340a2-b6ee-4ef7-a3b3-3a7d5b3c1f3a", albums[0].mbid)
        assertEquals("https://coverartarchive.org/release-group/0da340a2-b6ee-4ef7-a3b3-3a7d5b3c1f3a/front-500", albums[0].coverUrl)
        val request = http.requests.single()
        assertEquals("musicbrainz.org", request.url.host)
        assertEquals("json", request.url.queryParameter("fmt"))
        assertEquals("20", request.url.queryParameter("limit"))
        assertEquals("releasegroup:(blonde) AND (primarytype:album OR primarytype:ep)", request.url.queryParameter("query"))
        assertTrue("User-Agent identifica o app, sem dados pessoais", request.header("User-Agent")!!.startsWith("cozy-little-corner/"))
    }

    @Test
    fun specialCharactersAreEscaped() {
        assertEquals("releasegroup:(AC\\/DC \\: \\(live\\)) AND (primarytype:album OR primarytype:ep)", MusicBrainzClient_luceneQuery("AC/DC : (live)"))
    }

    @Test
    fun errors() = runBlocking {
        http.respond = { 503 to "" }
        assertEquals(OnlineResult.RateLimited, online.searchAlbums("blonde"))
        http.respond = { 500 to "{}" }
        assertEquals(OnlineResult.Error, online.searchAlbums("blonde"))
        http.respond = { null }
        assertEquals(OnlineResult.Offline, online.searchAlbums("blonde"))
        http.respond = { 200 to """{"release-groups": []}""" }
        assertEquals(OnlineResult.Ok(emptyList<AlbumSearchResult>()), online.searchAlbums("nada"))
    }

    private fun MusicBrainzClient_luceneQuery(text: String) = MusicBrainzClient.luceneQuery(text)
}
