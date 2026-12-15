package com.diariojaque.core.online

import com.diariojaque.domain.online.OnlineText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Busca de álbuns no MusicBrainz (spec 003 FR-221; ADR 0013): grupos de lançamento do tipo álbum
 * ou EP, com capa do Cover Art Archive. Não precisa de chave; o MusicBrainz aceita cerca de 1
 * pedido por segundo e responde 503 acima disso.
 */
internal class MusicBrainzClient(
    private val http: OkHttpClient,
    private val json: Json,
    private val baseUrl: String = BASE_URL,
) {
    suspend fun searchAlbums(query: String): OnlineResult<List<AlbumSearchResult>> {
        val url = "$baseUrl/release-group".toHttpUrl().newBuilder()
            .addQueryParameter("query", luceneQuery(query))
            .addQueryParameter("limit", MAX_RESULTS.toString())
            .addQueryParameter("fmt", "json")
            .build()
        val request = Request.Builder().url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .build()
        val reply = http.fetch(request) ?: return OnlineResult.Offline
        return when {
            reply.code == 503 || reply.code == 429 -> OnlineResult.RateLimited
            reply.code !in 200..299 -> OnlineResult.Error
            else -> runCatching {
                val root = json.parseToJsonElement(reply.body).jsonObject
                OnlineResult.Ok(root.list("release-groups").mapNotNull(::toResult).take(MAX_RESULTS))
            }.getOrDefault(OnlineResult.Error)
        }
    }

    private fun toResult(group: kotlinx.serialization.json.JsonObject): AlbumSearchResult? {
        val id = group.str("id")?.takeIf { it.isNotBlank() } ?: return null
        val title = group.str("title")?.takeIf { it.isNotBlank() } ?: return null
        val artist = group.list("artist-credit").joinToString("") { credit ->
            (credit.str("name") ?: credit.obj("artist")?.str("name").orEmpty()) + credit.str("joinphrase").orEmpty()
        }.trim()
        if (artist.isEmpty()) return null
        return AlbumSearchResult(
            title = OnlineText.title(title),
            artist = OnlineText.title(artist),
            coverUrl = "$COVER_BASE/release-group/$id/front-500",
            mbid = id,
        )
    }

    companion object {
        const val BASE_URL = "https://musicbrainz.org/ws/2"
        const val COVER_BASE = "https://coverartarchive.org"
        const val MAX_RESULTS = 20
        private val special = Regex("""([+\-!(){}\[\]^"~*?:\\/]|&&|\|\|)""")

        /** Texto da pessoa com os caracteres especiais do Lucene escapados, só álbuns e EPs. */
        fun luceneQuery(text: String): String {
            val escaped = special.replace(text.trim()) { "\\" + it.value }
            return "releasegroup:($escaped) AND (primarytype:album OR primarytype:ep)"
        }
    }
}
