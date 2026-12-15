package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.AlbumEntity
import com.diariojaque.core.media.CoverStorage
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.media.MediaFilter
import com.diariojaque.domain.media.TextNormalizer
import com.diariojaque.domain.music.AlbumFilter
import com.diariojaque.domain.music.AlbumQuery
import com.diariojaque.domain.music.ListenStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AlbumInput(
    val id: Long? = null,
    val title: String,
    val artist: String,
    val status: ListenStatus = ListenStatus.WANT_TO_LISTEN,
    val notes: String? = null,
    val rating: Int? = null,
    val favorite: Boolean = false,
    val cover: CoverChange = CoverChange.Keep,
    /** Id do grupo de lançamento no MusicBrainz; `null` mantém o que o álbum já tinha. */
    val musicBrainzRef: String? = null,
)

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val status: ListenStatus,
    /** Arquivo local, link ou `null` (ilustração substituta). */
    val coverModel: Any?,
    val coverUrl: String?,
    val notes: String?,
    val rating: Int?,
    val favorite: Boolean,
    val musicBrainzRef: String?,
)

/** Coleção de álbuns (spec 003 FR-221..FR-225; data-model.md §2 AlbumEntity). */
class AlbumRepository(
    private val db: AppDatabase,
    private val covers: CoverStorage,
    private val time: TodayProvider,
) {
    private val dao = db.albumDao()

    /** Busca e filtros feitos com [AlbumFilter] sobre os álbuns visíveis (FR-224). */
    fun albums(query: AlbumQuery): Flow<List<Album>> = dao.observeVisible().map { list ->
        list.filter { AlbumFilter.matches(query, it.title, it.artist, it.status, it.favorite) }.map { it.toAlbum() }
    }

    suspend fun album(id: Long): Album? = dao.album(id)?.toAlbum()

    /** Álbum já guardado com o mesmo nome e artista, ou o mesmo `mbid` (FR-225). */
    suspend fun findDuplicate(title: String, artist: String, musicBrainzRef: String?, exceptId: Long? = null): Album? =
        dao.findDuplicate(TextNormalizer.normalize(title.trim()), TextNormalizer.normalize(artist.trim()), musicBrainzRef?.takeIf { it.isNotBlank() })
            ?.takeIf { it.id != exceptId }?.toAlbum()

    suspend fun save(input: AlbumInput): Result<Long> {
        val title = input.title.trim()
        val artist = input.artist.trim()
        val error = when {
            title.isEmpty() -> "Informe o nome do álbum."
            artist.isEmpty() -> "Informe o artista."
            title.length > MediaFilter.MAX_TITLE_LENGTH || artist.length > MediaFilter.MAX_TITLE_LENGTH ->
                "Use até ${MediaFilter.MAX_TITLE_LENGTH} caracteres."
            (input.notes?.length ?: 0) > MediaFilter.MAX_NOTES_LENGTH -> "Notas com até ${MediaFilter.MAX_NOTES_LENGTH} caracteres."
            input.rating != null && input.rating !in 1..5 -> "Avaliação de 1 a 5."
            input.cover is CoverChange.Link && !MediaFilter.isValidCoverUrl(input.cover.url) -> "Use um link que comece com http:// ou https://."
            else -> null
        }
        if (error != null) return Result.failure(IllegalArgumentException(error))

        val newLocal = (input.cover as? CoverChange.Gallery)?.let {
            runCatching { covers.importFromGallery(it.uri) }.getOrElse { e -> return Result.failure(e) }
        }
        val now = time.now()
        var oldLocal: String? = null
        val id = runCatching {
            db.withTransaction {
                val existing = input.id?.let { dao.album(it) }
                val (local, url) = when (val c = input.cover) {
                    CoverChange.Keep -> existing?.coverLocalPath to existing?.coverUrl
                    CoverChange.Remove -> null to null
                    is CoverChange.Gallery -> newLocal to null
                    is CoverChange.Link -> null to c.url.trim()
                }
                if (existing?.coverLocalPath != null && existing.coverLocalPath != local) oldLocal = existing.coverLocalPath
                val entity = AlbumEntity(
                    id = existing?.id ?: 0,
                    title = title,
                    titleNormalized = TextNormalizer.normalize(title),
                    artist = artist,
                    artistNormalized = TextNormalizer.normalize(artist),
                    status = input.status,
                    coverLocalPath = local,
                    coverUrl = url,
                    notes = input.notes?.trim()?.ifEmpty { null },
                    rating = input.rating,
                    favorite = input.favorite,
                    musicBrainzRef = input.musicBrainzRef?.takeIf { it.isNotBlank() } ?: existing?.musicBrainzRef,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                )
                if (existing == null) dao.insert(entity) else entity.id.also { dao.update(entity) }
            }
        }.getOrElse { e ->
            covers.delete(newLocal)
            return Result.failure(e)
        }
        covers.delete(oldLocal)
        return Result.success(id)
    }

    suspend fun setRating(id: Long, rating: Int?) {
        val album = dao.album(id) ?: return
        dao.update(album.copy(rating = rating?.coerceIn(1, 5), updatedAt = time.now()))
    }

    suspend fun toggleFavorite(id: Long): Boolean {
        val album = dao.album(id) ?: return false
        val updated = album.copy(favorite = !album.favorite, updatedAt = time.now())
        dao.update(updated)
        return updated.favorite
    }

    /** Exclusão adiada com desfazer; a capa copiada só sai na limpeza (DeletionPurger). */
    suspend fun delete(id: Long): UndoToken {
        dao.markDeleted(id, time.now())
        return UndoToken(id)
    }

    suspend fun undo(token: UndoToken) = dao.restore(token.id)

    private fun AlbumEntity.toAlbum() = Album(
        id = id, title = title, artist = artist, status = status,
        coverModel = coverLocalPath?.let(covers::fileFor) ?: coverUrl, coverUrl = coverUrl,
        notes = notes, rating = rating, favorite = favorite, musicBrainzRef = musicBrainzRef,
    )
}
