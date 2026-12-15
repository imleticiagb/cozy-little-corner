package com.diariojaque.core.data

import android.net.Uri
import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.MediaItemEntity
import com.diariojaque.core.media.CoverStorage
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaFilter
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.domain.media.TextNormalizer
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.domain.online.OnlineText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Como a capa deve mudar ao salvar. */
sealed interface CoverChange {
    data object Keep : CoverChange
    data object Remove : CoverChange
    data class Gallery(val uri: Uri) : CoverChange
    data class Link(val url: String) : CoverChange
}

data class MediaInput(
    val id: Long? = null,
    val title: String,
    val category: MediaCategory,
    val status: WatchStatus = WatchStatus.WANT_TO_WATCH,
    val season: Int? = null,
    val episode: Int? = null,
    val notes: String? = null,
    val rating: Int? = null,
    val favorite: Boolean = false,
    val cover: CoverChange = CoverChange.Keep,
    /** Sinopse (spec 003 FR-213). */
    val synopsis: String? = null,
    /** Referência do TMDB; `null` mantém a que a obra já tinha. */
    val tmdbRef: String? = null,
)

data class MediaItem(
    val id: Long,
    val title: String,
    val category: MediaCategory,
    val status: WatchStatus,
    /** Arquivo local, link ou `null` (ilustração substituta). */
    val coverModel: Any?,
    val coverUrl: String?,
    val season: Int?,
    val episode: Int?,
    val notes: String?,
    val rating: Int?,
    val favorite: Boolean,
    val synopsis: String? = null,
    val tmdbRef: String? = null,
)

/** Catálogo de obras (FR-033 a FR-041; data-model.md MediaItemEntity). */
class MediaRepository(
    private val db: AppDatabase,
    private val covers: CoverStorage,
    private val time: TodayProvider,
) {
    private val dao = db.mediaDao()

    fun items(query: MediaQuery): Flow<List<MediaItem>> {
        val categories = query.categories.toList()
        val statuses = query.statuses.toList()
        return dao.observe(query.normalizedText, categories.isEmpty(), categories, statuses.isEmpty(), statuses, query.onlyFavorites)
            .map { list -> list.map { it.toItem() } }
    }

    suspend fun item(id: Long): MediaItem? = dao.item(id)?.toItem()

    suspend fun save(input: MediaInput): Result<Long> {
        val title = input.title.trim()
        val error = when {
            title.isEmpty() -> "Informe o título."
            title.length > MediaFilter.MAX_TITLE_LENGTH -> "Use até ${MediaFilter.MAX_TITLE_LENGTH} caracteres."
            (input.notes?.length ?: 0) > MediaFilter.MAX_NOTES_LENGTH -> "Observações com até ${MediaFilter.MAX_NOTES_LENGTH} caracteres."
            (input.synopsis?.trim()?.length ?: 0) > OnlineText.MAX_SYNOPSIS -> "Sinopse com até ${OnlineText.MAX_SYNOPSIS} caracteres."
            input.rating != null && input.rating !in 1..5 -> "Avaliação de 1 a 5."
            (input.season ?: 1) < 1 || (input.episode ?: 1) < 1 -> "Temporada e episódio começam em 1."
            input.cover is CoverChange.Link && !MediaFilter.isValidCoverUrl(input.cover.url) -> "Use um link que comece com http:// ou https://."
            else -> null
        }
        if (error != null) return Result.failure(IllegalArgumentException(error))

        // A cópia da galeria é feita antes da transação (I/O de arquivo); se a gravação falhar, é apagada.
        val newLocal = (input.cover as? CoverChange.Gallery)?.let {
            runCatching { covers.importFromGallery(it.uri) }.getOrElse { e -> return Result.failure(e) }
        }
        val now = time.now()
        val isMovie = input.category == MediaCategory.MOVIE
        var oldLocal: String? = null
        val id = runCatching {
            db.withTransaction {
                val existing = input.id?.let { dao.item(it) }
                val (local, url) = when (val c = input.cover) {
                    CoverChange.Keep -> existing?.coverLocalPath to existing?.coverUrl
                    CoverChange.Remove -> null to null
                    is CoverChange.Gallery -> newLocal to null
                    is CoverChange.Link -> null to c.url.trim()
                }
                if (existing?.coverLocalPath != null && existing.coverLocalPath != local) oldLocal = existing.coverLocalPath
                val entity = MediaItemEntity(
                    id = existing?.id ?: 0,
                    title = title,
                    titleNormalized = TextNormalizer.normalize(title),
                    category = input.category,
                    status = input.status,
                    coverLocalPath = local,
                    coverUrl = url,
                    season = if (isMovie) null else input.season,
                    episode = if (isMovie) null else input.episode,
                    notes = input.notes?.trim()?.ifEmpty { null },
                    rating = input.rating,
                    favorite = input.favorite,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                    synopsis = input.synopsis?.trim()?.ifEmpty { null },
                    tmdbRef = input.tmdbRef ?: existing?.tmdbRef,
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
        val item = dao.item(id) ?: return
        dao.update(item.copy(rating = rating?.coerceIn(1, 5), updatedAt = time.now()))
    }

    /** Alterna o favorito e devolve o novo estado. */
    suspend fun toggleFavorite(id: Long): Boolean {
        val item = dao.item(id) ?: return false
        val updated = item.copy(favorite = !item.favorite, updatedAt = time.now())
        dao.update(updated)
        return updated.favorite
    }

    /** Exclusão adiada; a capa local só é apagada na limpeza (DeletionPurger). */
    suspend fun delete(id: Long): UndoToken {
        dao.markDeleted(id, time.now())
        return UndoToken(id)
    }

    suspend fun undo(token: UndoToken) = dao.restore(token.id)

    private fun MediaItemEntity.toItem() = MediaItem(
        id = id,
        title = title,
        category = category,
        status = status,
        coverModel = coverLocalPath?.let(covers::fileFor) ?: coverUrl,
        coverUrl = coverUrl,
        season = season,
        episode = episode,
        notes = notes,
        rating = rating,
        favorite = favorite,
        synopsis = synopsis,
        tmdbRef = tmdbRef,
    )

    /** Obra já guardada a partir do mesmo resultado do TMDB (aviso de repetido). */
    suspend fun findByTmdbRef(ref: String): MediaItem? = dao.findByTmdbRef(ref)?.toItem()
}
