package com.diariojaque.core.online

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.testing.FakeHttp
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.fixture
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T016 / SC-204: nenhum pedido sai sem o serviço ligado e sem chave. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class OnlineServicesGateTest {
    private val env = TestEnv()
    private val http = FakeHttp { 200 to fixture("tmdb_multi_mushishi.json") }

    @After
    fun tearDown() = env.close()

    private fun services(tmdb: String = "token-falso") = OnlineServices(env.settings, http.client, tmdb)

    @Test
    fun newInstallSendsNothing() = runBlocking {
        val online = services()
        assertEquals(OnlineResult.Unavailable(OnlineResult.Reason.DISABLED), online.searchWorks("mushishi"))
        assertEquals(OnlineResult.Unavailable(OnlineResult.Reason.DISABLED), online.searchAlbums("blonde"))
        assertEquals(0, http.count)
    }

    @Test
    fun missingKeySendsNothing() = runBlocking {
        OnlineService.entries.forEach { env.settings.setOnline(it, true) }
        val online = services(tmdb = "")
        assertEquals(OnlineResult.Unavailable(OnlineResult.Reason.NO_KEY), online.searchWorks("mushishi"))
        assertEquals("o MusicBrainz não precisa de chave", true, online.hasKey(OnlineService.MUSICBRAINZ))
        assertEquals(0, http.count)
    }

    @Test
    fun shortQuerySendsNothing() = runBlocking {
        env.settings.setOnline(OnlineService.TMDB, true)
        assertEquals(OnlineResult.Ok(emptyList<WorkSearchResult>()), services().searchWorks(" m "))
        assertEquals(0, http.count)
    }

    @Test
    fun onAndOffAgain() = runBlocking {
        val online = services()
        env.settings.setOnline(OnlineService.TMDB, true)
        assertTrue(online.searchWorks("mushishi") is OnlineResult.Ok)
        assertEquals(1, http.count)
        env.settings.setOnline(OnlineService.TMDB, false)
        online.searchWorks("mushishi")
        online.searchWorks("dark")
        assertEquals(1, http.count)
    }
}
