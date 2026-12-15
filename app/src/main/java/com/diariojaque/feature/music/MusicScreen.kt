package com.diariojaque.feature.music

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.listening.ListeningAccess
import com.diariojaque.core.listening.NowPlaying
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.ConsentCard
import com.diariojaque.core.theme.components.ListenRow
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.RankRow
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchDropdown
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.music.ListenPeriod
import com.diariojaque.feature.common.appViewModel
import java.io.File

/**
 * Aba Música: o histórico local de músicas (US3). Um menu no topo troca entre as músicas
 * tocadas, por dia, e os rankings de músicas, álbuns e artistas no período escolhido.
 */
@Composable
fun MusicScreen(
    viewModel: HistoryViewModel = appViewModel {
        HistoryViewModel(it.listening, it.settings, it.listeningRecorder.nowPlaying, it.time) { ListeningAccess.isGranted(it.context) }
    },
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val view by viewModel.view.collectAsStateWithLifecycle()
    val days by viewModel.days.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    val scrobbles by viewModel.scrobbles.collectAsStateWithLifecycle()
    val topTracks by viewModel.topTracks.collectAsStateWithLifecycle()
    val topAlbums by viewModel.topAlbums.collectAsStateWithLifecycle()
    val topArtists by viewModel.topArtists.collectAsStateWithLifecycle()
    val nowPlaying by viewModel.nowPlaying.collectAsStateWithLifecycle()
    val listeningOn by viewModel.listeningOn.collectAsStateWithLifecycle()
    var consentDismissed by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    // A pessoa pode ter dado ou tirado o acesso nas configurações do Android.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshAccess()
        onPauseOrDispose {}
    }
    SketchScreen(title = "Música", headerArt = Reference.Elfo) {
        if (!ui.accessGranted && !consentDismissed) {
            item(key = "history-consent") {
                ConsentCard(
                    title = "Contar as músicas que tocam?",
                    explanation = LISTENING_EXPLANATION,
                    onAllow = { context.startActivity(ListeningAccess.settingsIntent(context)) },
                    onManualOnly = { consentDismissed = true },
                    allowLabel = "Abrir as configurações do Android",
                    manualLabel = "Agora não",
                )
            }
        } else if (ui.accessGranted && !listeningOn) {
            item(key = "history-paused") {
                SketchText("A contagem está pausada. Você pode retomar em Configurações.", color = SketchTheme.palette.textSecondary)
            }
        }
        item(key = "menus") {
            Row(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                SketchDropdown(
                    text = view.label,
                    label = "Mostrar",
                    options = MusicView.entries,
                    labelOf = { it.label },
                    selected = { it == view },
                    onSelect = viewModel::setView,
                )
                if (view != MusicView.PLAYED) {
                    SketchDropdown(
                        text = period.label,
                        label = "Período",
                        options = ListenPeriod.entries,
                        labelOf = { it.label },
                        selected = { it == period },
                        onSelect = viewModel::setPeriod,
                    )
                }
            }
        }
        when (view) {
            MusicView.PLAYED -> playedContent(days, nowPlaying, ui.accessGranted, viewModel)
            MusicView.TRACKS -> ranking(
                key = "top-tracks", period = period, scrobbles = scrobbles,
                rows = topTracks.map { RankItem(it.track, it.artist, it.playCount, it.art) }, showArt = true,
            )
            MusicView.ALBUMS -> ranking(
                key = "top-albums", period = period, scrobbles = scrobbles,
                rows = topAlbums.map { RankItem(it.album, it.artist, it.playCount, it.art) }, showArt = true,
            )
            MusicView.ARTISTS -> ranking(
                key = "top-artists", period = period, scrobbles = scrobbles,
                rows = topArtists.map { RankItem(it.name, null, it.playCount, null) }, showArt = false,
            )
        }
    }
}

private fun LazyListScope.playedContent(
    days: List<ListenDay>?,
    nowPlaying: NowPlaying?,
    accessGranted: Boolean,
    viewModel: HistoryViewModel,
) {
    nowPlaying?.takeIf { it.playing }?.let { np ->
        item(key = "now-playing") {
            ListenRow(
                track = np.track.title,
                artist = np.track.artist,
                album = np.track.album,
                whenText = "tocando agora",
                art = np.art,
            )
        }
    }
    val list = days ?: return
    if (list.isEmpty()) {
        item(key = "history-empty") {
            NightEmptyState(if (accessGranted) "Nenhuma música contada ainda." else "As músicas aparecem aqui depois que você permitir.")
        }
        return
    }
    list.forEach { day ->
        item(key = "day-${day.label}") {
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                SectionTitle(day.label)
                day.listens.forEach { listen ->
                    ListenRow(
                        track = listen.track,
                        artist = listen.artist,
                        album = listen.album,
                        whenText = listen.playedAt?.let { viewModel.timeText(it) } ?: "tocando agora",
                        art = listen.art,
                    )
                }
            }
        }
    }
}

/** Ranking no período (FR-234): total de scrobbles e as linhas com barra proporcional. */
private fun LazyListScope.ranking(
    key: String,
    period: ListenPeriod,
    scrobbles: Int?,
    rows: List<RankItem>,
    showArt: Boolean,
) {
    item(key = key) {
        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            scrobbles?.let { count ->
                SketchText("${ListenPeriod.scrobbles(count)} ${period.phrase}", color = SketchTheme.palette.textSecondary)
            }
            if (rows.isEmpty()) {
                SketchText("Nenhum scrobble ${period.phrase}.", color = SketchTheme.palette.textSecondary)
            }
            val max = rows.maxOfOrNull { it.plays } ?: 1
            rows.forEachIndexed { i, r ->
                RankRow(
                    rank = i + 1,
                    title = r.title,
                    subtitle = r.subtitle,
                    countText = if (i == 0) ListenPeriod.scrobbles(r.plays) else r.plays.toString(),
                    fraction = r.plays.toFloat() / max,
                    showArt = showArt,
                    art = r.art,
                )
            }
        }
    }
}

/** Uma linha de ranking: música, álbum ou artista. */
private data class RankItem(val title: String, val subtitle: String?, val plays: Int, val art: File?)

/** Explicação do "Acesso a notificações" (Princípio V: na hora de usar, com o motivo). */
internal const val LISTENING_EXPLANATION =
    "Para contar o que você ouve, o app precisa do \"Acesso a notificações\" do Android. O Android avisa que isso permite ler todas as notificações, mas o app só olha o player de música (título, artista, álbum, duração e capa) e ignora o resto. As músicas e as capas ficam só neste aparelho, e você pode tirar o acesso quando quiser."

