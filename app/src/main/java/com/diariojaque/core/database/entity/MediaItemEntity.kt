package com.diariojaque.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import java.time.Instant

/** data-model.md §4 MediaItemEntity. */
@Entity(tableName = "media_item", indices = [Index("title_normalized")])
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "title_normalized") val titleNormalized: String,
    val category: MediaCategory,
    val status: WatchStatus = WatchStatus.WANT_TO_WATCH,
    @ColumnInfo(name = "cover_local_path") val coverLocalPath: String? = null,
    @ColumnInfo(name = "cover_url") val coverUrl: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val notes: String? = null,
    val rating: Int? = null,
    val favorite: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant? = null,
    /** Sinopse (spec 003 FR-213), até 2000 caracteres; nula nas obras antigas. */
    val synopsis: String? = null,
    /** `"movie:<id>"`/`"tv:<id>"` do TMDB, só para avisar repetidos; nunca exibido. */
    @ColumnInfo(name = "tmdb_ref") val tmdbRef: String? = null,
)
