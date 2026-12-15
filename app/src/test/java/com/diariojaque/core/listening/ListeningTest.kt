package com.diariojaque.core.listening

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.music.ListenPeriod
import com.diariojaque.domain.music.PlayingTrack
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.Instant

/** Spec 003 US3 (ADR 0013): gravador das escutas e consultas do histórico local. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ListeningTest {
    private val env = TestEnv(Instant.parse("2026-12-09T12:00:00Z"))
    private val ivy = PlayingTrack("Ivy", "Frank Ocean", "Blonde", 249_000)
    private val hidden = PlayingTrack("Hidden Place", "Björk", "Vespertine", 328_000)

    @After
    fun tearDown() = env.close()

    private fun recorded() = runBlocking { env.listening.recent().first() }

    /** O banco grava fora do agendador de teste; espera a gravação aparecer. */
    private fun awaitRecorded(size: Int) {
        val deadline = System.currentTimeMillis() + 5_000
        while (recorded().size != size && System.currentTimeMillis() < deadline) Thread.sleep(20)
        assertEquals(size, recorded().size)
    }

    @Test
    fun recorderCountsAfterThirtySeconds() {
        val scope = TestScope(StandardTestDispatcher())
        var on = true
        val recorder = ListeningRecorder(env.listening, { on }, scope, elapsedMs = { scope.testScheduler.currentTime })
        recorder.onUpdate(ivy, playing = true)
        assertEquals(NowPlaying(ivy, true), recorder.nowPlaying.value)
        scope.advanceTimeBy(29_000)
        scope.runCurrent()
        assertTrue(recorded().isEmpty())
        scope.advanceTimeBy(1_000)
        scope.runCurrent()
        awaitRecorded(1)
        assertEquals("Ivy", recorded().single().track)
        assertTrue("tocando agora mostra que já contou", recorder.nowPlaying.value!!.counted)

        // Pausada antes dos 30 s não conta.
        recorder.onUpdate(hidden, playing = true)
        scope.advanceTimeBy(20_000)
        recorder.onUpdate(hidden, playing = false)
        scope.advanceTimeBy(600_000)
        scope.runCurrent()
        assertEquals(1, recorded().size)

        // Contagem pausada pela pessoa em Configurações: nada é gravado.
        on = false
        recorder.onUpdate(hidden, playing = true)
        scope.advanceTimeBy(200_000)
        scope.runCurrent()
        Thread.sleep(200)
        assertEquals(1, recorded().size)

        recorder.onUpdate(null, playing = false)
        assertNull(recorder.nowPlaying.value)
    }

    @Test
    fun rankingsFollowThePeriodAndRecentOrder() = runBlocking {
        repeat(3) { env.listening.record(ivy) }
        env.advance(Duration.ofMinutes(5))
        env.listening.record(hidden)
        env.listening.record(hidden.copy(title = "HIDDEN PLACE", artist = "BJORK"))
        val week = ListenPeriod.WEEK
        val top = env.listening.topArtists(week).first()
        assertEquals(listOf(3, 2), top.map { it.playCount })
        assertEquals("Frank Ocean", top[0].name)
        val tracks = env.listening.topTracks(week).first()
        assertEquals("a mesma música em outra caixa conta junto", listOf(3, 2), tracks.map { it.playCount })
        assertEquals("Ivy", tracks[0].track)
        assertEquals(5, env.listening.scrobbles(week).first())
        assertEquals("HIDDEN PLACE", env.listening.recent().first().first().track)

        // Oito dias depois, os 7 dias recomeçam; 30 dias e "Sempre" ainda contam tudo.
        env.advance(Duration.ofDays(8))
        assertTrue(env.listening.topTracks(week).first().isEmpty())
        assertEquals(0, env.listening.scrobbles(week).first())
        assertEquals(5, env.listening.scrobbles(ListenPeriod.MONTH).first())
        assertEquals(5, env.listening.scrobbles(ListenPeriod.ALL).first())
        assertEquals(5, env.listening.recent().first().size)
        assertEquals(5, env.listening.clear())
        assertTrue(env.listening.recent().first().isEmpty())
    }

    /** FR-235: a capa do player vira miniatura, uma por álbum, e some ao apagar o histórico. */
    @Test
    fun playerArtBecomesThumbnailPerAlbum() = runBlocking {
        val art = Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888)
        val file = env.listening.saveArt(ivy, art)
        assertNotNull(file)
        assertTrue(file!!.isFile)
        assertEquals(file, env.listening.artFor(ivy.copy(title = "Nikes")))
        assertNull("outro álbum não herda a capa", env.listening.artFor(hidden))
        env.listening.record(ivy)
        assertEquals(file, env.listening.recent().first().single().art)
        assertEquals(file, env.listening.topTracks(ListenPeriod.WEEK).first().single().art)
        env.listening.clear()
        assertFalse(file.exists())
    }

    /** FR-235: com a contagem pausada, a capa não é guardada. */
    @Test
    fun recorderStoresArtOnlyWhenCounting() {
        val scope = TestScope()
        var on = false
        val recorder = ListeningRecorder(env.listening, { on }, scope, { 0L })
        val art = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        recorder.onUpdate(ivy, playing = true, art = art)
        scope.runCurrent()
        assertNull(env.listening.artFor(ivy))
        on = true
        recorder.onUpdate(ivy, playing = true, art = art)
        scope.runCurrent()
        Thread.sleep(300)
        scope.runCurrent()
        assertNotNull(env.listening.artFor(ivy))
        assertEquals(env.listening.artFor(ivy), recorder.nowPlaying.value?.art)
    }
}
