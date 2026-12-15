package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diariojaque.domain.music.ListenStatus
import java.time.Instant

/** spec 003 data-model.md §2 AlbumEntity. */
@Entity(tableName = "album", indices = [Index("title_normalized"), Index("artist_normalized")])
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "title_normalized") val titleNormalized: String,
    val artist: String,
    @ColumnInfo(name = "artist_normalized") val artistNormalized: String,
    val status: ListenStatus = ListenStatus.WANT_TO_LISTEN,
    @ColumnInfo(name = "cover_local_path") val coverLocalPath: String? = null,
    @ColumnInfo(name = "cover_url") val coverUrl: String? = null,
    val notes: String? = null,
    val rating: Int? = null,
    val favorite: Boolean = false,
    @ColumnInfo(name = "lastfm_ref") val musicBrainzRef: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant? = null,
)
