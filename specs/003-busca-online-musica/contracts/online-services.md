# Contrato: serviços online (`app/.../core/online`)

Tudo que fala com a rede (fora o carregamento de capas pelo Coil) passa por aqui. Nenhuma tela
chama OkHttp diretamente.

## Resultado comum

```kotlin
sealed interface OnlineResult<out T> {
    data class Ok<T>(val value: T) : OnlineResult<T>
    data class Unavailable(val reason: Reason) : OnlineResult<Nothing>   // DISABLED, NO_KEY, KEY_REJECTED
    data object Offline : OnlineResult<Nothing>                         // IOException / tempo limite
    data object RateLimited : OnlineResult<Nothing>                     // HTTP 429; MusicBrainz 503
    data object Error : OnlineResult<Nothing>                           // demais (5xx, JSON inválido)
}
```

Frases mostradas (FR-203), uma por estado:

| Estado | Frase |
|---|---|
| `Unavailable(DISABLED)` | "A busca online está desligada. Você pode ligar em Configurações ou cadastrar à mão." |
| `Unavailable(NO_KEY / KEY_REJECTED)` | "Busca online indisponível. O cadastro à mão continua aqui." |
| `Offline` | "Sem internet agora. O cadastro à mão continua aqui." |
| `RateLimited` | "Muitas buscas seguidas. Tente de novo em alguns minutos." |
| `Error` | "A busca não respondeu. Tente de novo daqui a pouco." |
| resultado vazio | "Nada encontrado com esse nome." |

As frases nunca incluem URL, chave ou mensagem crua do serviço.

## `OnlineServices` (portão) — FR-200..FR-204, SC-204

```kotlin
enum class OnlineService { TMDB, MUSICBRAINZ }

class OnlineServices(
    settings: SettingsRepository,
    http: OkHttpClient,          // tempo limite 10 s; nos testes, com interceptor falso
    tmdbToken: String,           // BuildConfig.TMDB_TOKEN; o MusicBrainz não usa chave
) {
    suspend fun searchWorks(query: String): OnlineResult<List<WorkSearchResult>>
    suspend fun searchAlbums(query: String): OnlineResult<List<AlbumSearchResult>>
    fun hasKey(service: OnlineService): Boolean
}
```

Ordem de checagem em cada chamada, **antes** de montar o pedido:

1. `OnlineText.query` nulo → `Ok(emptyList())` sem rede;
2. preferência do serviço desligada → `Unavailable(DISABLED)`;
3. chave vazia → `Unavailable(NO_KEY)`;
4. só então o pedido HTTP.

Garantias testadas com um interceptor que conta pedidos:

- instalação nova (DataStore vazio): `searchWorks` e `searchAlbums` → 0 pedidos;
- ligar → pedidos acontecem; desligar → 0 pedidos novos;

## `TmdbClient` — FR-210..FR-212

- `GET https://api.themoviedb.org/3/search/multi`
  - query: `query`, `language=pt-BR`, `include_adult=false`, `page=1`
  - cabeçalho: `Authorization: Bearer <tmdbToken>`, `Accept: application/json`
- Resposta: `results[]`; ignora `media_type` diferente de `movie`/`tv`; no máximo 20.
- Mapeamento → `WorkSearchResult`:
  - `title` ← `OnlineText.title(title ?: name ?: original_title ?: original_name)`
  - `year` ← `OnlineText.year(release_date ?: first_air_date)`
  - `posterUrl` ← `https://image.tmdb.org/t/p/w342` + `poster_path` (nulo sem `poster_path`)
  - `thumbUrl` ← `https://image.tmdb.org/t/p/w154` + `poster_path`
  - `overview` ← `OnlineText.synopsis(overview)`
  - `category` ← `CategoryInference.infer(...)` com `genre_ids`, `original_language`, `origin_country`
  - `ref` ← `"$media_type:$id"`
- HTTP 401 → `Unavailable(KEY_REJECTED)`; 429 → `RateLimited`; outros não-2xx → `Error`.

## `MusicBrainzClient` — FR-221 (ADR 0013)

- `GET https://musicbrainz.org/ws/2/release-group?query=<Lucene>&limit=20&fmt=json`
  - `query` = `releasegroup:(<texto com caracteres especiais escapados>) AND (primarytype:album OR primarytype:ep)`
  - cabeçalhos: `User-Agent: cozy-little-corner/1.0 ( personal Android app, not distributed )`, `Accept: application/json`
- Resposta: `release-groups[]` → `AlbumSearchResult(title, artist, coverUrl, mbid = id)`; artista =
  `artist-credit[].name` (ou `.artist.name`) + `joinphrase`; capa =
  `https://coverartarchive.org/release-group/{id}/front-500`.
- 503 ou 429 → `RateLimited`; outros não-2xx ou JSON inválido → `Error`; sem conexão → `Offline`.

## Histórico local (sem rede)

O histórico de músicas não passa por `OnlineServices`: `MusicListenerService` →
`ListeningRecorder` (`ListenTracker`) → `ListeningRepository` (tabela `listen`). Nenhum pedido
de rede é feito para ele.

## Fixtures de teste (`app/src/test/resources/online/`)

`tmdb_multi_mushishi.json`, `tmdb_multi_sc202.json` (as 10 obras), `tmdb_401.json`,
`musicbrainz_release_groups_blonde.json` (inclui artista com `joinphrase`). Montadas a partir da
documentação pública, sem chaves nem dados pessoais.
