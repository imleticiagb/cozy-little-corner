# Data Model: Busca online de obras e aba de Música

**Feature**: 003-busca-online-musica | **Date**: 2026-12-09

Banco `diario_jaque.db` passa da versão 2 para a 3 (`MIGRATION_2_3`, research.md §R7) e da 3
para a 4 (`MIGRATION_3_4`, tabela `listen`, research.md §R13). Nada é removido nem reescrito.

## 1. MediaItemEntity (`media_item`, alterada)

Campos novos, ambos opcionais e nulos nas obras existentes:

| Campo | Coluna | Tipo | Regras |
|---|---|---|---|
| synopsis | `synopsis` | TEXT? | até 2000 caracteres; mais que isso é cortado em 1999 + "…" (`OnlineText.synopsis`, FR-213); vazio vira `null` |
| tmdbRef | `tmdb_ref` | TEXT? | `"movie:<id>"` ou `"tv:<id>"`; só para avisar repetidos (FR-225 aplicado às obras, borda do spec); nunca exibido |

Os demais campos e regras ficam como na spec 001 (título ≤ 120, notas ≤ 2000, capa por arquivo
ou link http/https).

## 2. AlbumEntity (`album`, nova)

| Campo | Coluna | Tipo | Regras |
|---|---|---|---|
| id | `id` | INTEGER PK autoincremento | |
| title | `title` | TEXT | obrigatório, aparado, 1..120 caracteres (FR-222) |
| titleNormalized | `title_normalized` | TEXT | `TextNormalizer.normalize(title)`; índice |
| artist | `artist` | TEXT | obrigatório, aparado, 1..120 caracteres (FR-222) |
| artistNormalized | `artist_normalized` | TEXT | `TextNormalizer.normalize(artist)`; índice |
| status | `status` | TEXT (`ListenStatus`) | `WANT_TO_LISTEN` (padrão) / `LISTENING` / `LISTENED` (FR-223) |
| coverLocalPath | `cover_local_path` | TEXT? | relativo a `filesDir`, em `covers/` (como as obras) |
| coverUrl | `cover_url` | TEXT? | só http/https (`MediaFilter.isValidCoverUrl`, FR-241) |
| notes | `notes` | TEXT? | até 2000 caracteres (FR-222) |
| rating | `rating` | INTEGER? | 1..5 ou `null` (FR-223) |
| favorite | `favorite` | INTEGER (bool) | padrão `false` |
| musicBrainzRef | `lastfm_ref` | TEXT? | id do grupo de lançamento no MusicBrainz; só para avisar repetidos (a coluna manteve o nome da versão 3 para evitar outra migração) |
| createdAt / updatedAt | `created_at` / `updated_at` | INTEGER (Instant) | |
| deletedAt | `deleted_at` | INTEGER? (Instant) | exclusão com desfazer; purgado após 10 s pelo `DeletionPurger`, que também apaga a capa copiada |

Índices: `title_normalized`, `artist_normalized`. Capa: no máximo uma das duas (arquivo ou link).

**Repetidos (FR-225)**: um álbum conta como repetido quando `DuplicateKey.album(title, artist)`
coincide com o de um álbum não excluído, ou quando o `lastfm_ref` (id do MusicBrainz) não nulo coincide. O aviso não
impede guardar.

**Estados**: `WANT_TO_LISTEN ⇄ LISTENING ⇄ LISTENED` livres, como `WatchStatus`. "Guardar álbum" do
histórico cria com `LISTENING` (FR-233); a busca e o cadastro manual criam com `WANT_TO_LISTEN`
(US2 cenário 2).

## 2b. ListenEntity (`listen`, nova na versão 4)

| Campo | Coluna | Tipo | Regras |
|---|---|---|---|
| id | `id` | INTEGER PK autoincremento | |
| track | `track` | TEXT | título informado pelo player, aparado |
| artist | `artist` | TEXT | artista (ou artista do álbum), aparado |
| artistNormalized | `artist_normalized` | TEXT | `TextNormalizer.normalize(artist)`; índice; agrupa os artistas nos rankings (FR-234); antes "Artistas deste mês" |
| album | `album` | TEXT? | vazio vira `null` (sem "Guardar álbum") |
| durationMs | `duration_ms` | INTEGER? | duração informada pelo player, se houver |
| listenedAt | `listened_at` | INTEGER (Instant) | momento em que a regra foi alcançada; índice |

Nenhum dado do app de origem nem da notificação é guardado. "Apagar histórico de músicas" apaga
todas as linhas depois da confirmação (FR-232).

## 3. DataStore (`settings`, chaves novas)

| Chave | Tipo | Padrão | Regras |
|---|---|---|---|
| `online_tmdb` | Boolean | ausente = desligado | ligado só por ação explícita (FR-200) |
| `online_musicbrainz` | Boolean | ausente = desligado | idem |
| `listening_on` | Boolean | ausente = ligado | pausa a contagem sem tirar o acesso do Android; sem o acesso nada é contado |

`AppSettings` ganha `onlineTmdb`, `onlineMusicBrainz` e `listeningOn`. Atualizações da versão
anterior não têm as chaves, logo começam com os serviços online desligados.

## 4. Modelos em memória (nunca gravados)

- **WorkSearchResult**: `ref` (`"movie:123"`), `title`, `year: Int?`, `posterUrl: String?`,
  `thumbUrl: String?`, `overview: String?`, `category: MediaCategory` (já inferida por
  `CategoryInference`). Descartado ao sair do cadastro.
- **AlbumSearchResult**: `title`, `artist`, `coverUrl: String?`, `mbid: String?`.
- **NowPlaying**: `track: PlayingTrack`, `playing` — o que o player informa agora, mantido pelo
  `ListeningRecorder`; nunca gravado.
- **SearchState**: `Idle | Loading | Results | Empty | Unavailable | NeedsConsent | Offline |
  RateLimited | Error` (research.md §R8), cada um com a frase curta de FR-203.

## 5. Regras de validação compartilhadas (`:domain`)

- `OnlineText.title(raw)`: apara, corta em 120 (`MediaFilter.MAX_TITLE_LENGTH`).
- `OnlineText.synopsis(raw)`: apara; vazio → `null`; acima de 2000 → 1999 caracteres + "…".
- `OnlineText.query(raw)`: apara; menos de 2 caracteres → não busca.
- `DuplicateKey.album(title, artist)`: `normalize(title) + "|" + normalize(artist)`.
- `AlbumFilter.matches(AlbumQuery, title, artist, status, favorite)`: texto contido no título ou
  no artista normalizados; status em "ou"; favoritos em "e" (FR-224), como `MediaFilter`.

## 2c. Miniaturas das capas do histórico (arquivos, sem tabela)

- Pasta `filesDir/listen_art/`, um WebP de no máximo 192 px por álbum (FR-235).
- Nome: SHA-1 de `normalize(artista) | normalize(álbum)`; sem álbum, `| #normalize(música)`.
  Não há coluna nova nem migração: a miniatura é achada pelo nome a partir da escuta.
- Só é gravada com a contagem ligada; "Apagar histórico de músicas" apaga a pasta inteira.

