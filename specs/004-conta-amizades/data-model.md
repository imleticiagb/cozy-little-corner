# Data Model: Conta Google, sincronização e amizades

**Feature**: 004-conta-amizades · **Date**: 2026-12-10 · Decisões em [research.md](research.md)

Três lugares guardam dados: o banco do aparelho (Room), as preferências do aparelho (DataStore) e
a nuvem (Firestore). Diário e medicamentos aparecem só no primeiro (FR-331).

## 1. Banco do aparelho: versão 4 → 5

### `SyncRefEntity` (tabela `sync_ref`, nova)

| Campo | Tipo | Regras |
|---|---|---|
| `kind` | texto | um de `WATER`, `MEAL`, `MEDIA`, `ALBUM`, `LISTEN`, `XP`, `PET`, `ROOM_ITEM`, `PREFS`; nunca `DIARY*` nem `MEDICATION*` |
| `local_id` | texto | id do registro no aparelho (número como texto, ou a chave natural: `pet_id`, `item_id`, `source:key`) |
| `sync_id` | texto | UUID, único; para chaves naturais, `kind:local_id` |
| `updated_at` | instante | hora da última mudança local ou aplicada da nuvem |
| `deleted` | booleano | marca de apagado; a linha fica até a nuvem confirmar ou por 90 dias |

- Chave primária (`kind`, `local_id`); índice único em `sync_id`.
- `MIGRATION_4_5`: cria a tabela e preenche uma linha por registro existente das tabelas listadas,
  com `sync_id` novo e `updated_at` = agora. Nenhuma tabela antiga muda.
- Mantida sempre, com ou sem conta (research.md §R4).

## 2. Preferências do aparelho (DataStore)

| Chave | Tipo | Padrão | Para quê |
|---|---|---|---|
| `account_nickname` | texto? | nulo | apelido mostrado (cópia local do perfil) |
| `account_friend_code` | texto? | nulo | código de amizade |
| `account_email` | texto? | nulo | mostrado só para a dona em Configurações |
| `sync_on` | booleano | falso | "Guardar meus dados na conta" (FR-330) |
| `sync_merged_once` | booleano | falso | se a primeira junção aparelho + nuvem já rodou |
| `share_music` / `share_media` / `share_pet` | booleano | falso | interruptores (FR-320) |
| `pending_requests_seen` | inteiro | 0 | para a marquinha de pedidos (FR-312) |

O estado "conectada" vem do Firebase Auth; estas chaves são apagadas ao sair ou excluir a conta.

## 3. Nuvem (Firestore, região `southamerica-east1`)

Formato e regras completas em [contracts/cloud.md](contracts/cloud.md).

| Documento | Campos | Quem escreve | Quem lê |
|---|---|---|---|
| `users/{uid}` | `email`, `createdAt`, `syncOn` | a dona | a dona |
| `users/{uid}/records/{syncId}` | `kind`, `data` (mapa), `updatedAt`, `deleted` | a dona | a dona |
| `profiles/{uid}` | `nickname` (1–30), `code` | a dona | a dona, amigas e quem tem pedido com ela |
| `lookup/code:{CÓDIGO}` | `uid` | a dona (cria uma vez) | qualquer conta conectada, só por id |
| `lookup/email:{sha256}` | `uid` | a dona | qualquer conta conectada, só por id |
| `requests/{de}_{para}` | `from`, `to`, `fromNickname`, `createdAt` | `from` cria; as duas apagam | as duas |
| `friendships/{a}_{b}` | `members` [a, b], `since` | quem recebeu o pedido (ou qualquer uma com pedidos cruzados) | as duas |
| `blocks/{quem}_{quemFoi}` | `createdAt` | quem bloqueou | quem bloqueou |
| `shares/{uid}/parts/music` | `nowPlaying` {track, artist, since}?, `recent` [≤50], `tops` {período: {tracks, albums, artists} ≤10}, `updatedAt` | a dona | amigas |
| `shares/{uid}/parts/media` | `items` [{title, category, status, rating, favorite, coverUrl?}], `updatedAt` | a dona | amigas |
| `shares/{uid}/parts/pet` | `name`, `species`, `level`, `mood`, `petId`, `updatedAt` | a dona | amigas |

### `data` de cada `kind` em `records`

Os campos são os mesmos das entidades do Room, sem o id local:

- `WATER`: `amountMl`, `loggedAt`.
- `MEAL`: tipo, descrição, `eatenAt`.
- `MEDIA`: título, categoria, status, temporada, episódio, observações, luas, favorito, sinopse,
  `tmdbRef`, `coverUrl` (só link; capa da galeria vai como nula, FR-335), `createdAt`.
- `ALBUM`: título, artista, status, luas, favorito, notas, `coverUrl` (só link), `musicBrainzRef`.
- `LISTEN`: música, artista, álbum, duração, `listenedAt` (as miniaturas das capas não sobem).
- `XP`: `source`, `key`, `amount`, `eventDate`, `grantedAt`.
- `PET`: nome, desbloqueio, aviso visto, humor, fome, carinho, descanso, âncora do decaimento,
  ativo.
- `ROOM_ITEM`: `unlockedAt`, `placedX`, `placedY`.
- `PREFS`: tema, meta de água (um registro só, `sync_id` = `PREFS:app`).

## 4. Tipos de domínio (`:domain`, novos)

- `FriendCode`: gera, valida e normaliza (8 de 32 símbolos, mostra `XXXX-XXXX`).
- `Nickname`: valida 1–30 caracteres sem quebra de linha; sugestão a partir do primeiro nome.
- `PairId`: `of(a, b)` ordenado, para `friendships`.
- `MergeRule`: dado o local e o remoto (`updatedAt`, `deleted`), decide manter, aplicar ou subir.
- `SharedMusic`, `SharedMedia`, `SharedPet`: montagem e limites (50 recentes, top 10, sem
  observações) a partir dos dados locais.
- `FriendshipState`: `NONE`, `REQUEST_SENT`, `REQUEST_RECEIVED`, `FRIENDS`, `BLOCKED_BY_ME`.

## 5. Transições

- **Pedido**: nenhum → `REQUEST_SENT` (eu pedi) → `FRIENDS` (ela aceitou) ou nenhum (recusou, ou eu
  desisti). Pedidos cruzados → `FRIENDS` direto.
- **Amizade**: `FRIENDS` → nenhum (qualquer uma desfaz) ou `BLOCKED_BY_ME` (bloqueei; apaga amizade
  e pedidos). `BLOCKED_BY_ME` → nenhum (desbloqueei; amizade não volta).
- **Sincronização**: desligada → ligada (primeira vez: junção completa; depois: retoma a fila) →
  desligada (para de enviar; nuvem fica) ou apagada (nuvem limpa, `sync_on` falso).
- **Conta**: sem conta → conectada (apelido escolhido, código reservado) → sem conta (sair: dados do
  aparelho ficam) ou excluída (nuvem limpa, Auth excluído, dados do aparelho ficam).
