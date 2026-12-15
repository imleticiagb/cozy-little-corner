package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Uma música contada pelo próprio app a partir do player (spec 003 data-model.md §2b). Fica só no
 * aparelho; nada do app de origem nem da notificação é guardado.
 */
@Entity(tableName = "listen", indices = [Index("listened_at"), Index("artist_normalized")])
data class ListenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val track: String,
    val artist: String,
    @ColumnInfo(name = "artist_normalized") val artistNormalized: String,
    val album: String? = null,
    @ColumnInfo(name = "duration_ms") val durationMs: Long? = null,
    @ColumnInfo(name = "listened_at") val listenedAt: Instant,
)

/** Artista e quantas vezes foi ouvido num período. */
data class ArtistPlays(val artist: String, val plays: Int)

/** Música, artista, um álbum dela e quantas vezes foi ouvida num período. */
data class TrackPlays(val track: String, val artist: String, val album: String?, val plays: Int)

/** Álbum, um dos créditos de artista dele e quantas músicas dele tocaram num período. */
data class AlbumPlays(val album: String, val artist: String, val plays: Int)
