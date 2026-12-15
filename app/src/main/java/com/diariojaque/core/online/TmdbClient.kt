package com.diariojaque.core.online

import com.diariojaque.domain.media.CategoryInference
import com.diariojaque.domain.media.TmdbMediaType
import com.diariojaque.domain.online.OnlineText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
internal data class TmdbSearchResponse(val results: List<TmdbResult> = emptyList())

@Serializable
internal data class TmdbResult(
    val id: Long = 0,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    val overview: String? = null,
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList(),
    @SerialName("original_language") val originalLanguage: String? = null,
    @SerialName("origin_country") val originCountry: List<String> = emptyList(),
)

/** Busca de obras no TMDB (contracts/online-services.md "TmdbClient"; research.md §R2). */
internal class TmdbClient(
    private val http: OkHttpClient,
    private val token: String,
    private val json: Json,
    private val baseUrl: String = BASE_URL,
) {
    suspend fun search(query: String): OnlineResult<List<WorkSearchResult>> {
        val url = "$baseUrl/search/multi".toHttpUrl().newBuilder()
            .addQueryParameter("query", query)
            .addQueryParameter("language", "pt-BR")
            .addQueryParameter("include_adult", "false")
            .addQueryParameter("page", "1")
            .build()
        val request = Request.Builder().url(url)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .build()
        val reply = http.fetch(request) ?: return OnlineResult.Offline
        return when {
            reply.code == 401 -> OnlineResult.Unavailable(OnlineResult.Reason.KEY_REJECTED)
            reply.code == 429 -> OnlineResult.RateLimited
            reply.code !in 200..299 -> OnlineResult.Error
            else -> runCatching { json.decodeFromString<TmdbSearchResponse>(reply.body) }
                .map { OnlineResult.Ok(it.results.mapNotNull(::toResult).take(MAX_RESULTS)) }
                .getOrDefault(OnlineResult.Error)
        }
    }

    private fun toResult(r: TmdbResult): WorkSearchResult? {
        val type = when (r.mediaType) {
            "movie" -> TmdbMediaType.MOVIE
            "tv" -> TmdbMediaType.TV
            else -> return null
        }
        val rawTitle = listOf(r.title, r.name, r.originalTitle, r.originalName).firstOrNull { !it.isNullOrBlank() } ?: return null
        val poster = r.posterPath?.takeIf { it.isNotBlank() }
        return WorkSearchResult(
            ref = "${r.mediaType}:${r.id}",
            title = OnlineText.title(rawTitle),
            year = OnlineText.year(r.releaseDate ?: r.firstAirDate),
            posterUrl = poster?.let { "$IMAGE_BASE/w342$it" },
            thumbUrl = poster?.let { "$IMAGE_BASE/w154$it" },
            overview = OnlineText.synopsis(r.overview),
            category = CategoryInference.infer(type, r.genreIds.toSet(), r.originalLanguage, r.originCountry.toSet()),
        )
    }

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3"
        const val IMAGE_BASE = "https://image.tmdb.org/t/p"
        const val MAX_RESULTS = 20
    }
}
