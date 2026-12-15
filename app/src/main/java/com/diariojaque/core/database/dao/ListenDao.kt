package com.diariojaque.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diariojaque.core.database.entity.AlbumPlays
import com.diariojaque.core.database.entity.ArtistPlays
import com.diariojaque.core.database.entity.ListenEntity
import com.diariojaque.core.database.entity.TrackPlays
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** Histórico local de músicas (spec 003 FR-230). */
@Dao
interface ListenDao {
    @Insert
    suspend fun insert(listen: ListenEntity): Long

    @Query("SELECT * FROM listen ORDER BY listened_at DESC, id DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<ListenEntity>>

    /** Artistas mais ouvidos desde [from]; empate desempata pela escuta mais recente. */
    @Query(
        """
        SELECT artist, COUNT(*) AS plays FROM listen
        WHERE listened_at >= :from
        GROUP BY artist_normalized
        ORDER BY plays DESC, MAX(listened_at) DESC
        LIMIT :limit
        """,
    )
    fun topArtists(from: Instant, limit: Int): Flow<List<ArtistPlays>>

    /** Músicas mais ouvidas desde [from]; a mesma música com outra caixa de letra conta junto. */
    @Query(
        """
        SELECT track, artist, MAX(album) AS album, COUNT(*) AS plays FROM listen
        WHERE listened_at >= :from
        GROUP BY LOWER(track), artist_normalized
        ORDER BY plays DESC, MAX(listened_at) DESC
        LIMIT :limit
        """,
    )
    fun topTracks(from: Instant, limit: Int): Flow<List<TrackPlays>>

    /** Álbuns mais ouvidos desde [from], pelo primeiro artista (FR-234). */
    @Query(
        """
        SELECT MAX(album) AS album, MAX(artist) AS artist, COUNT(*) AS plays FROM listen
        WHERE listened_at >= :from AND album IS NOT NULL
        GROUP BY LOWER(album), artist_normalized
        ORDER BY plays DESC, MAX(listened_at) DESC
        LIMIT :limit
        """,
    )
    fun topAlbums(from: Instant, limit: Int): Flow<List<AlbumPlays>>

    @Query("SELECT DISTINCT artist FROM listen")
    suspend fun artists(): List<String>

    /** Regrava a chave de agrupamento de um artista (só o primeiro nome conta, FR-230a). */
    @Query("UPDATE listen SET artist_normalized = :normalized WHERE artist = :artist AND artist_normalized != :normalized")
    suspend fun setArtistKey(artist: String, normalized: String): Int

    /** Scrobbles desde [from]. */
    @Query("SELECT COUNT(*) FROM listen WHERE listened_at >= :from")
    fun countSince(from: Instant): Flow<Int>

    @Query("SELECT COUNT(*) FROM listen")
    suspend fun count(): Int

    @Query("DELETE FROM listen")
    suspend fun deleteAll(): Int
}
