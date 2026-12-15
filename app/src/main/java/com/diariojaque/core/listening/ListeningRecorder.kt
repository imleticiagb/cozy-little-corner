package com.diariojaque.core.listening

import android.graphics.Bitmap
import com.diariojaque.domain.music.ListenTracker
import com.diariojaque.domain.music.PlayingTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** O que o player informa agora (só em memória); [art] é a miniatura guardada da capa. */
data class NowPlaying(
    val track: PlayingTrack,
    val playing: Boolean,
    val art: File? = null,
    /** Esta execução da faixa já virou scrobble? */
    val counted: Boolean = false,
)

/**
 * Recebe do serviço o que está tocando e grava a escuta quando a regra é alcançada
 * ([ListenTracker]). Separado do serviço do Android para ser testado com relógio falso.
 */
class ListeningRecorder(
    private val repository: ListeningRepository,
    /** A pessoa deixou a contagem ligada? (Configurações) */
    private val isOn: suspend () -> Boolean,
    private val scope: CoroutineScope,
    private val elapsedMs: () -> Long,
) {
    private val tracker = ListenTracker()
    private var tickJob: Job? = null
    private val _nowPlaying = MutableStateFlow<NowPlaying?>(null)
    val nowPlaying: StateFlow<NowPlaying?> = _nowPlaying.asStateFlow()

    /**
     * Novo estado do player: faixa (ou nenhuma), se está tocando e a capa que o player mandou.
     * Com a contagem ligada, a capa vira miniatura no aparelho (FR-235).
     */
    @Synchronized
    fun onUpdate(track: PlayingTrack?, playing: Boolean, art: Bitmap? = null) {
        val now = elapsedMs()
        tracker.onTrack(track, playing, now)?.let(::save)
        val previous = _nowPlaying.value
        if (track != null && previous?.track?.key != track.key) {
            val need = com.diariojaque.domain.music.ListenRule.requiredMs(track.durationMs)
            runCatching { android.util.Log.i(TAG, "faixa nova: " + (need?.let { "conta com ${it / 1000} s tocando" } ?: "curta demais, não conta")) }
        }
        _nowPlaying.value = track?.let { NowPlaying(it, playing, previous?.takeIf { p -> p.track.key == it.key }?.art, tracker.hasCounted) }
        reschedule(now)
        if (track != null) loadArt(track, art)
    }

    private fun loadArt(track: PlayingTrack, art: Bitmap?) {
        scope.launch {
            val file = if (art != null && isOn()) {
                repository.saveArt(track, art)
            } else {
                withContext(Dispatchers.IO) { repository.artFor(track) }
            } ?: return@launch
            _nowPlaying.update { np -> if (np?.track?.key == track.key && np.art != file) np.copy(art = file) else np }
        }
    }

    @Synchronized
    private fun tick() {
        val now = elapsedMs()
        tracker.tick(now)?.let(::save)
        _nowPlaying.update { it?.copy(counted = tracker.hasCounted) }
        reschedule(now)
    }

    private fun reschedule(now: Long) {
        tickJob?.cancel()
        val wait = tracker.msUntilCount(now) ?: return
        tickJob = scope.launch {
            delay(wait)
            tick()
        }
    }

    private fun save(track: PlayingTrack) {
        scope.launch {
            val on = isOn()
            if (on) repository.record(track)
            // Diagnóstico sem título nem artista (só no logcat do aparelho).
            runCatching { android.util.Log.i(TAG, if (on) "scrobble gravado" else "scrobble ignorado: contagem pausada") }
        }
    }

    private companion object {
        const val TAG = "cozy-listen"
    }
}
