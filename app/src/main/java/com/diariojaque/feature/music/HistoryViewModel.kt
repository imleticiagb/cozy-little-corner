package com.diariojaque.feature.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.listening.Listen
import com.diariojaque.core.listening.ListeningRepository
import com.diariojaque.core.listening.NowPlaying
import com.diariojaque.core.listening.TopAlbum
import com.diariojaque.core.listening.TopArtist
import com.diariojaque.core.listening.TopTrack
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.music.ListenPeriod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** O que a aba Música mostra, escolhido no menu do topo (FR-220). */
enum class MusicView(val label: String) {
    PLAYED("Músicas tocadas"),
    TRACKS("Mais ouvidas"),
    ALBUMS("Álbuns mais ouvidos"),
    ARTISTS("Artistas mais ouvidos"),
}

/** Estado da aba Música (spec 003 US3). */
data class HistoryUi(
    /** O Android deu ao app o "Acesso a notificações"? */
    val accessGranted: Boolean = false,
)

/** Escutas de um dia, para a lista "Músicas tocadas". */
data class ListenDay(val label: String, val listens: List<Listen>)

/**
 * Histórico local de músicas: o que está tocando, as músicas tocadas por dia e os rankings de
 * músicas, álbuns e artistas no período, tudo lido do banco do aparelho (FR-230, FR-234).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val listening: ListeningRepository,
    settings: SettingsRepository,
    nowPlaying: StateFlow<NowPlaying?>,
    private val time: TodayProvider,
    /** Consulta o acesso do Android (injetada para os testes). */
    private val hasAccess: () -> Boolean,
) : ViewModel() {
    private val _ui = MutableStateFlow(HistoryUi(accessGranted = hasAccess()))
    val ui: StateFlow<HistoryUi> = _ui.asStateFlow()

    private val _view = MutableStateFlow(MusicView.PLAYED)
    val view: StateFlow<MusicView> = _view.asStateFlow()

    fun setView(view: MusicView) {
        _view.value = view
    }

    /** As últimas músicas contadas, separadas por dia (mais recente primeiro). */
    val days: StateFlow<List<ListenDay>?> = listening.recent()
        .map { list -> groupByDay(list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _period = MutableStateFlow(ListenPeriod.DEFAULT)

    /** Período dos rankings e da contagem de scrobbles (FR-234). */
    val period: StateFlow<ListenPeriod> = _period.asStateFlow()

    val topTracks: StateFlow<List<TopTrack>> = _period.flatMapLatest { listening.topTracks(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val topAlbums: StateFlow<List<TopAlbum>> = _period.flatMapLatest { listening.topAlbums(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val topArtists: StateFlow<List<TopArtist>> = _period.flatMapLatest { listening.topArtists(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val scrobbles: StateFlow<Int?> = _period.flatMapLatest { listening.scrobbles(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setPeriod(period: ListenPeriod) {
        _period.value = period
    }

    val listeningOn: StateFlow<Boolean> = settings.settings.map { it.listeningOn }.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val nowPlaying: StateFlow<NowPlaying?> = nowPlaying

    init {
        // Escutas antigas, de antes de só o primeiro artista contar (FR-230a).
        viewModelScope.launch { listening.regroupArtists() }
    }

    /** Chamado ao voltar para o app (a pessoa pode ter dado ou tirado o acesso). */
    fun refreshAccess() = _ui.update { it.copy(accessGranted = hasAccess()) }

    /** Hora em que a música tocou, ex.: "14:32". */
    fun timeText(at: Instant, zone: ZoneId = time.zone()): String = at.atZone(zone).format(HOUR)

    private fun groupByDay(list: List<Listen>): List<ListenDay> {
        val zone = time.zone()
        val today = time.now().atZone(zone).toLocalDate()
        return list.filter { it.playedAt != null }
            .groupBy { it.playedAt!!.atZone(zone).toLocalDate() }
            .map { (date, listens) -> ListenDay(dayLabel(date, today), listens) }
    }

    companion object {
        private val HOUR = DateTimeFormatter.ofPattern("HH:mm")
        private val DAY = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR"))
        private val DAY_YEAR = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR"))

        /** "Hoje", "Ontem" ou o dia por extenso, ex.: "segunda-feira, 7 de dezembro". */
        fun dayLabel(date: LocalDate, today: LocalDate): String = when (date) {
            today -> "Hoje"
            today.minusDays(1) -> "Ontem"
            else -> date.format(if (date.year == today.year) DAY else DAY_YEAR)
        }
    }
}
