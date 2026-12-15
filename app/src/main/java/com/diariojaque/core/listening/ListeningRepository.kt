package com.diariojaque.core.listening

import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.ListenEntity
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.media.TextNormalizer
import com.diariojaque.domain.music.ArtistCredit
import com.diariojaque.domain.music.ListenPeriod
import com.diariojaque.domain.music.PlayingTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.File
import java.time.Instant

/** Uma música do histórico local; `playedAt == null` = tocando agora. */
data class Listen(
    val track: String,
    val artist: String,
    val album: String?,
    val playedAt: Instant?,
    /** Miniatura da capa guardada do player (FR-235), ou `null`. */
    val art: File? = null,
)

data class TopArtist(val name: String, val playCount: Int)

data class TopAlbum(val album: String, val artist: String, val playCount: Int, val art: File? = null)

data class TopTrack(val track: String, val artist: String, val album: String?, val playCount: Int, val art: File? = null)

/** Histórico local de músicas (spec 003 US3; data-model.md §2b). Nada sai do aparelho. */
class ListeningRepository(
    private val db: AppDatabase,
    private val time: TodayProvider,
    private val art: ListeningArt,
) {
    private val dao = db.listenDao()

    suspend fun record(track: PlayingTrack) {
        dao.insert(
            ListenEntity(
                track = track.title.trim(),
                artist = track.artist.trim(),
                artistNormalized = artistKey(track.artist),
                album = track.album?.trim()?.ifEmpty { null },
                durationMs = track.durationMs,
                listenedAt = time.now(),
            ),
        )
    }

    fun recent(limit: Int = RECENT_LIMIT): Flow<List<Listen>> = dao.recent(limit).map { list ->
        list.map { Listen(it.track, it.artist, it.album, it.listenedAt, art.file(it.artist, it.album, it.track)) }
    }.flowOn(Dispatchers.IO)

    /** Músicas mais ouvidas no período (FR-234). */
    fun topTracks(period: ListenPeriod, limit: Int = TOP_LIMIT): Flow<List<TopTrack>> =
        dao.topTracks(period.since(time.now()), limit).map { list ->
            list.map { TopTrack(it.track, it.artist, it.album, it.plays, art.file(it.artist, it.album, it.track)) }
        }.flowOn(Dispatchers.IO)

    /** Artistas mais ouvidos no período (FR-234). */
    fun topArtists(period: ListenPeriod, limit: Int = TOP_LIMIT): Flow<List<TopArtist>> =
        dao.topArtists(period.since(time.now()), limit).map { list -> list.map { TopArtist(ArtistCredit.primary(it.artist), it.plays) } }

    /** Álbuns mais ouvidos no período (FR-234). */
    fun topAlbums(period: ListenPeriod, limit: Int = TOP_LIMIT): Flow<List<TopAlbum>> =
        dao.topAlbums(period.since(time.now()), limit).map { list ->
            list.map { TopAlbum(it.album, ArtistCredit.primary(it.artist), it.plays, art.file(it.artist, it.album, "")) }
        }.flowOn(Dispatchers.IO)

    /**
     * Escutas gravadas antes de só o primeiro artista contar (FR-230a) passam a agrupar pelo
     * primeiro nome. Sem nada a mudar, não escreve nada.
     */
    suspend fun regroupArtists() {
        dao.artists().forEach { dao.setArtistKey(it, artistKey(it)) }
    }

    /** Quantos scrobbles no período (FR-234). */
    fun scrobbles(period: ListenPeriod): Flow<Int> = dao.countSince(period.since(time.now()))

    /** Guarda a capa que o player informou para esta música, se ainda não houver (FR-235). */
    suspend fun saveArt(track: PlayingTrack, bitmap: android.graphics.Bitmap): File? =
        art.save(track.artist, track.album, track.title, bitmap)

    /** A miniatura do player para este álbum, se alguma música dele já tocou (FR-235). */
    fun albumArt(artist: String, album: String): File? = art.file(artist, album, "")

    /** A miniatura já guardada para esta música, se houver. */
    fun artFor(track: PlayingTrack): File? = art.file(track.artist, track.album, track.title)

    suspend fun count(): Int = dao.count()

    /** "Apagar histórico de músicas": apaga tudo, depois de a pessoa confirmar. */
    suspend fun clear(): Int = dao.deleteAll().also { art.clear() }

    private fun artistKey(artist: String) = TextNormalizer.normalize(ArtistCredit.primary(artist))

    companion object {
        const val RECENT_LIMIT = 300
        const val TOP_LIMIT = 10
    }
}
