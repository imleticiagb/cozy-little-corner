package com.diariojaque.domain.music

/**
 * Regra de quando uma música conta como ouvida (spec 003 FR-230; revisão de 2026-12-09 a pedido
 * da autora, cuja playlist tem músicas curtas): a faixa precisa ter mais de 30 s e tocar 30 s,
 * somando as pausas. Sem duração conhecida, também conta com 30 s tocando.
 */
object ListenRule {
    const val MIN_TRACK_MS = 30_000L
    const val REQUIRED_MS = 30_000L

    /** Tempo tocando necessário para contar, ou `null` se a faixa é curta demais para contar. */
    fun requiredMs(durationMs: Long?): Long? = when {
        durationMs == null || durationMs <= 0 -> REQUIRED_MS
        durationMs <= MIN_TRACK_MS -> null
        else -> REQUIRED_MS
    }
}

/** A música que está tocando, como o player informa. */
data class PlayingTrack(
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long?,
) {
    /** Mesma música = mesmo título, artista e álbum (sem diferenciar maiúsculas e acentos). */
    val key: String get() = listOf(title, artist, album.orEmpty()).joinToString("|") {
        com.diariojaque.domain.media.TextNormalizer.normalize(it.trim())
    }
}

/**
 * Conta escutas a partir dos eventos do player, sem relógio próprio (lógica pura): quem chama
 * passa o tempo monotônico em milissegundos. Cada execução de uma faixa conta no máximo uma vez;
 * pausas não zeram o tempo acumulado; trocar de faixa começa uma nova contagem.
 */
class ListenTracker {
    var current: PlayingTrack? = null
        private set
    private var playedMs = 0L
    private var playingSinceMs: Long? = null
    private var counted = false

    val isPlaying: Boolean get() = playingSinceMs != null

    /** A faixa atual já contou nesta execução? */
    val hasCounted: Boolean get() = counted

    /** Nova faixa (ou a mesma de novo depois de um "parar"). Devolve a faixa anterior se ela acabou de alcançar a regra. */
    fun onTrack(track: PlayingTrack?, playing: Boolean, nowMs: Long): PlayingTrack? {
        if (track != null && current != null && track.key == current!!.key) {
            // Metadados repetidos (ex.: capa chegou depois): continua a mesma contagem.
            current = track
            return onPlaying(playing, nowMs)
        }
        val finished = check(nowMs)
        current = track
        playedMs = 0
        counted = false
        playingSinceMs = if (track != null && playing) nowMs else null
        return finished
    }

    /** Tocando ou pausado. Devolve a faixa se ela alcançou a regra agora. */
    fun onPlaying(playing: Boolean, nowMs: Long): PlayingTrack? {
        val result = check(nowMs)
        if (playing && playingSinceMs == null && current != null) playingSinceMs = nowMs
        if (!playing && playingSinceMs != null) {
            playedMs += nowMs - playingSinceMs!!
            playingSinceMs = null
        }
        return result
    }

    /** Conferência periódica enquanto toca. */
    fun tick(nowMs: Long): PlayingTrack? = check(nowMs)

    /** Quanto falta tocar para a faixa atual contar, ou `null` se não há o que esperar. */
    fun msUntilCount(nowMs: Long): Long? {
        val track = current ?: return null
        if (counted || playingSinceMs == null) return null
        val required = ListenRule.requiredMs(track.durationMs) ?: return null
        return (required - played(nowMs)).coerceAtLeast(0)
    }

    private fun played(nowMs: Long) = playedMs + (playingSinceMs?.let { nowMs - it } ?: 0)

    private fun check(nowMs: Long): PlayingTrack? {
        val track = current ?: return null
        if (counted) return null
        val required = ListenRule.requiredMs(track.durationMs) ?: return null
        if (played(nowMs) < required) return null
        counted = true
        return track
    }
}
