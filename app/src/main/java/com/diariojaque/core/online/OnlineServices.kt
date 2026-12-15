package com.diariojaque.core.online

import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.domain.online.OnlineText
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

/**
 * Único portão para os serviços online (contracts/online-services.md; SC-204): antes de montar
 * qualquer pedido, confere se a pessoa ligou o serviço e se o build tem a chave. Sem isso, nada
 * sai do aparelho.
 */
class OnlineServices(
    private val settings: SettingsRepository,
    http: OkHttpClient,
    private val tmdbToken: String,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }
    private val tmdb = TmdbClient(http, tmdbToken, json)
    private val musicBrainz = MusicBrainzClient(http, json)

    /** Só o TMDB precisa de chave; o MusicBrainz é aberto (ADR 0013). */
    fun hasKey(service: OnlineService): Boolean = when (service) {
        OnlineService.TMDB -> tmdbToken.isNotBlank()
        OnlineService.MUSICBRAINZ -> true
    }

    suspend fun isEnabled(service: OnlineService): Boolean = settings.current().isOnline(service)

    suspend fun searchWorks(query: String): OnlineResult<List<WorkSearchResult>> {
        val q = OnlineText.query(query) ?: return OnlineResult.Ok(emptyList())
        gate(OnlineService.TMDB)?.let { return it }
        return tmdb.search(q)
    }

    /** Busca de álbuns no MusicBrainz (spec 003 US2, FR-221). */
    suspend fun searchAlbums(query: String): OnlineResult<List<AlbumSearchResult>> {
        val q = OnlineText.query(query) ?: return OnlineResult.Ok(emptyList())
        gate(OnlineService.MUSICBRAINZ)?.let { return it }
        return musicBrainz.searchAlbums(q)
    }


    private suspend fun gate(service: OnlineService): OnlineResult.Unavailable? = when {
        !isEnabled(service) -> OnlineResult.Unavailable(OnlineResult.Reason.DISABLED)
        !hasKey(service) -> OnlineResult.Unavailable(OnlineResult.Reason.NO_KEY)
        else -> null
    }
}
