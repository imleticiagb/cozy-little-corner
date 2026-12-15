package com.diariojaque.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.listening.NowPlaying
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.music.ListenPeriod
import com.diariojaque.domain.music.PlayingTrack
import com.diariojaque.feature.music.HistoryViewModel
import com.diariojaque.feature.music.LISTENING_EXPLANATION
import com.diariojaque.feature.music.MusicScreen
import com.diariojaque.feature.music.MusicView
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.countText
import com.diariojaque.testing.playingIvy
import com.diariojaque.testing.seedListens
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.LocalDate

/** Spec 003 T058: aba Música, só com o histórico local (FR-220, FR-230, FR-234). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class MusicScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()
    private val nowPlaying = MutableStateFlow<NowPlaying?>(null)
    private var access = true

    @After
    fun tearDown() = env.close()

    private fun showMusic(): HistoryViewModel {
        val history = HistoryViewModel(env.listening, env.settings, nowPlaying, env.time) { access }
        compose.setContent { SketchbookTheme(reducedMotion = true) { MusicScreen(viewModel = history) } }
        return history
    }

    @Test
    fun withoutAccessExplainsAndOpensAndroidSettings() {
        access = false
        showMusic()
        compose.waitForText("Contar as músicas que tocam?")
        compose.onNodeWithText(LISTENING_EXPLANATION).assertIsDisplayed()
        compose.onNodeWithText("Abrir as configurações do Android").assertIsDisplayed()
        compose.onNodeWithText("As músicas aparecem aqui depois que você permitir.").assertIsDisplayed()
        compose.onNodeWithText("Agora não").performClick()
        compose.awaitCondition { compose.countText("Contar as músicas que tocam?") == 0 }
    }

    @Test
    fun emptyHistoryWithAccess() {
        showMusic()
        compose.waitForText("Nenhuma música contada ainda.")
    }

    @Test
    fun playedSongsAreGroupedByDay() {
        env.seedListens()
        runBlocking {
            env.advance(Duration.ofDays(1))
            env.listening.record(PlayingTrack("Levitating", "Dua Lipa e DaBaby", "Future Nostalgia", 203_000))
        }
        nowPlaying.value = playingIvy
        showMusic()
        compose.waitForText("Ontem")
        compose.onNodeWithText("Hoje").assertExists()
        compose.onNodeWithText("tocando agora").assertIsDisplayed()
        compose.onNodeWithText("12:30").assertExists()
        // Os rankings ficam em outra visão do menu.
        assertEquals(0, compose.countText("Mais ouvidas"))
    }

    @Test
    fun menuSwitchesBetweenRankingsAndPeriods() {
        env.seedListens()
        val history = showMusic()
        compose.waitForText("Hoje")
        compose.onNode(hasContentDescription("Mostrar: Músicas tocadas")).performClick()
        compose.onNodeWithText("Mais ouvidas").performClick()
        compose.waitForText("4 scrobbles nos últimos 7 dias")
        compose.onNode(hasContentDescription("1º, Ivy, Frank Ocean, 2 scrobbles")).assertExists()
        history.setView(MusicView.ALBUMS)
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("1º, Blonde, Frank Ocean, 2 scrobbles")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(hasContentDescription("2º, Vespertine, Björk, 1")).assertExists()
        history.setView(MusicView.ARTISTS)
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("1º, Frank Ocean, 2 scrobbles")).fetchSemanticsNodes().isNotEmpty() }
        // Uma semana depois, os 7 dias ficam vazios e "Sempre" ainda mostra tudo.
        env.advance(Duration.ofDays(8))
        history.setPeriod(ListenPeriod.MONTH)
        history.setPeriod(ListenPeriod.WEEK)
        compose.waitForText("Nenhum scrobble nos últimos 7 dias.")
        compose.onNode(hasContentDescription("Período: 7 dias")).performClick()
        compose.onNodeWithText("Sempre").performClick()
        compose.waitForText("4 scrobbles desde o começo")
    }

    /** FR-230a: só o primeiro artista conta, inclusive nas escutas gravadas antes da regra. */
    @Test
    fun onlyTheFirstArtistCounts() {
        runBlocking {
            // Dua Lipa por último: no empate, quem tocou mais recente fica na frente.
            env.listening.record(PlayingTrack("Malandramente", "DENNIS", null, 160_000))
            env.advance(Duration.ofMinutes(5))
            // Escuta antiga, agrupada pelo crédito inteiro.
            env.db.openHelper.writableDatabase.execSQL(
                "INSERT INTO listen (track, artist, artist_normalized, album, duration_ms, listened_at) VALUES " +
                    "('Sim ou Não', 'DENNIS, Xamã e LUDMILLA', 'dennis, xama e ludmilla', NULL, 150000, ${env.time.now().toEpochMilli()})",
            )
            env.advance(Duration.ofMinutes(5))
            env.listening.record(PlayingTrack("Levitating", "Dua Lipa e DaBaby", "Future Nostalgia", 203_000))
            env.advance(Duration.ofMinutes(5))
            env.listening.record(PlayingTrack("Houdini", "Dua Lipa", "Radical Optimism", 185_000))
        }
        val history = showMusic()
        history.setView(MusicView.ARTISTS)
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("1º, Dua Lipa, 2 scrobbles")).fetchSemanticsNodes().isNotEmpty() }
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("2º, DENNIS, 2")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun dayLabels() {
        val today = LocalDate.of(2026, 12, 9)
        assertEquals("Hoje", HistoryViewModel.dayLabel(today, today))
        assertEquals("Ontem", HistoryViewModel.dayLabel(today.minusDays(1), today))
        assertEquals("segunda-feira, 7 de dezembro", HistoryViewModel.dayLabel(today.minusDays(2), today))
        assertEquals("quarta-feira, 31 de dezembro de 2025", HistoryViewModel.dayLabel(LocalDate.of(2025, 12, 31), today))
    }
}
