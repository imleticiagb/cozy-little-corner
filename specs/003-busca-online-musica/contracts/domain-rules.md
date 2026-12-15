# Contrato: regras puras de `:domain`

Todas em Kotlin puro, sem Android, testadas com JUnit 5.

## `CategoryInference` (`domain/media/CategoryInference.kt`) — FR-212, SC-202

```kotlin
enum class TmdbMediaType { MOVIE, TV }

object CategoryInference {
    const val ANIMATION_GENRE = 16
    val DORAMA_COUNTRIES = setOf("JP", "KR", "CN", "TW")

    fun infer(
        type: TmdbMediaType,
        genreIds: Set<Int>,
        originalLanguage: String?,
        originCountries: Set<String>,
    ): MediaCategory
}
```

| Entrada | Saída |
|---|---|
| `MOVIE`, qualquer outra coisa | `MOVIE` |
| `TV`, gênero 16, idioma `ja` | `ANIME` |
| `TV`, gênero 16, idioma ≠ `ja` | `SERIES` |
| `TV`, sem gênero 16, país de origem em {JP, KR, CN, TW} | `DORAMA` |
| `TV`, demais casos (inclusive países vazios) | `SERIES` |

Comparações de idioma e país ignoram maiúsculas. Teste fixo com as 10 obras de SC-202 (5 filmes,
2 séries, 2 animes, 1 dorama) a partir dos campos reais do TMDB; exige 10/10 (o critério aceita 9,
o teste é mais rígido).

## `ListenStatus`, `AlbumQuery`, `AlbumFilter` (`domain/music/AlbumFilter.kt`) — FR-223, FR-224

```kotlin
enum class ListenStatus(val label: String) {
    WANT_TO_LISTEN("Quero ouvir"), LISTENING("Ouvindo"), LISTENED("Ouvi")
}

data class AlbumQuery(
    val text: String = "",
    val statuses: Set<ListenStatus> = emptySet(),
    val onlyFavorites: Boolean = false,
) { val normalizedText: String; val isEmpty: Boolean }

object AlbumFilter {
    fun matches(query: AlbumQuery, title: String, artist: String, status: ListenStatus, favorite: Boolean): Boolean
}
```

- Texto: contido em `normalize(title)` **ou** `normalize(artist)`; sem diferenciar maiúsculas e
  acentos (reusa `TextNormalizer`).
- Status: conjunto vazio = todos; dentro do conjunto, "ou".
- Entre critérios, "e"; `onlyFavorites` exige `favorite`.

## `OnlineText` (`domain/online/OnlineText.kt`) — FR-211, FR-213, bordas do spec

```kotlin
object OnlineText {
    const val MIN_QUERY = 2
    const val MAX_SYNOPSIS = 2000
    fun query(raw: String): String?          // aparado; null se < 2 caracteres
    fun title(raw: String): String           // aparado, ≤ 120
    fun synopsis(raw: String?): String?      // null/vazio → null; > 2000 → 1999 + "…"
    fun year(date: String?): Int?            // "2003-10-23" → 2003; vazio/inválido → null
}
```

## `DuplicateKey` (`domain/online/DuplicateKey.kt`) — FR-225

```kotlin
object DuplicateKey {
    fun album(title: String, artist: String): String   // normalize(title) + "|" + normalize(artist)
}
```

Obras usam o próprio `tmdbRef` (`"movie:123"`); álbuns usam esta chave ou o `mbid`.

## `ListenRule`, `PlayingTrack`, `ListenTracker` (`domain/music/ListenTracker.kt`) — FR-230

```kotlin
object ListenRule {
    const val MIN_TRACK_MS = 30_000L
    const val REQUIRED_MS = 30_000L
    fun requiredMs(durationMs: Long?): Long?   // null/≤0 → 30 000; ≤ 30 000 → null (não conta); senão 30 000
}

data class PlayingTrack(val title: String, val artist: String, val album: String?, val durationMs: Long?) {
    val key: String                              // título|artista|álbum normalizados
}

class ListenTracker {
    fun onTrack(track: PlayingTrack?, playing: Boolean, nowMs: Long): PlayingTrack?  // faixa anterior se alcançou a regra
    fun onPlaying(playing: Boolean, nowMs: Long): PlayingTrack?
    fun tick(nowMs: Long): PlayingTrack?
    fun msUntilCount(nowMs: Long): Long?
}
```

- Tempo monotônico passado por quem chama (sem relógio próprio).
- Cada execução conta no máximo uma vez; pausas somam; mesma `key` = mesma execução.
