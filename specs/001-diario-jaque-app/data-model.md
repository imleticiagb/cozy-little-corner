# Data Model: Diário Jaque (Fase 1)

Banco Room `diario_jaque.db`, versão de esquema **1**. Convenções:

- `LocalDate` → `TEXT` ISO `YYYY-MM-DD`; `LocalTime` → `TEXT` `HH:MM`; `Instant` → `INTEGER`
  epoch ms.
- Enums persistidos pelo **nome** (`TEXT`), nunca pelo ordinal.
- `deleted_at` (quando existe) implementa a exclusão adiada: linhas com valor são ocultadas das
  consultas e removidas pela limpeza 10 s após a exclusão (ou na próxima abertura), salvo
  indicação contrária.

## 1. Medicamentos (US2 — RF04–RF06)

### `medication` — MedicationEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK autoinc | |
| name | TEXT | obrigatório, 1–60 caracteres após `trim` |
| created_at | INTEGER | |
| deleted_at | INTEGER? | **exclusão permanente lógica**: oculta de hoje/futuro, mantém histórico (FR-015); não é purgada |

### `medication_schedule` — MedicationScheduleEntity (versões da agenda)

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| medication_id | INTEGER FK → medication(id) | índice |
| valid_from | TEXT (date) | data a partir da qual esta versão vale |
| valid_to | TEXT? (date) | `NULL` = vigente; preenchida com "ontem" quando a pessoa edita |
| days_mask | INTEGER | bits seg=1 … dom=64; 127 = todo dia (padrão); ≠ 0 |
| times | TEXT | horários `HH:MM` separados por vírgula, ordenados, sem repetição, ≥ 1 |
| start_date | TEXT (date) | início do tratamento (padrão: hoje) |
| end_date | TEXT? (date) | término opcional; ≥ start_date |

Regra (`:domain` `MedicationSchedule.dosesOn(date)`): uma dose existe em `date` se há versão com
`valid_from ≤ date ≤ (valid_to ?: ∞)`, `start_date ≤ date ≤ (end_date ?: ∞)`,
`days_mask` contém o dia da semana, e o medicamento não estava excluído naquela data. Editar
nome não cria versão; editar horários, dias ou datas fecha a versão atual (`valid_to = ontem`) e
abre outra (`valid_from = hoje`) — FR-010a/b, edge case "Mudança de frequência".

### `medication_log` — MedicationLogEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| medication_id | INTEGER FK | |
| date | TEXT | ≤ hoje (FR-012) |
| time | TEXT | horário da dose naquele dia |
| taken_at | INTEGER | momento da marcação |

`UNIQUE(medication_id, date, time)`. Existência da linha = dose tomada; desmarcar apaga a linha
(XP não é retirado — FR-064). Estado "pendente" é derivado da agenda.

## 2. Água (US3 — RF07–RF10)

### `water_day` — WaterLogEntity

| Campo | Tipo | Regras |
|---|---|---|
| date | TEXT PK | |
| total_ml | INTEGER | 0 ≤ total ≤ 10 000 (FR-023) |
| goal_ml | INTEGER | meta vigente no dia; copiada da preferência ao criar a linha (FR-021) |

Transições: `+200`, `+400` → `min(total + x, 10000)`; `−200` → `max(total − 200, 0)`. Alterar a
meta atualiza a preferência e o `goal_ml` da linha de **hoje** (se existir); dias passados não
mudam. Percentual = ⌊total × 100 / goal⌋.

## 3. Refeições (US6 — RF11–RF13)

### `meal` — MealEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| description | TEXT | 1–280 caracteres |
| type | TEXT enum `MealType` | `BREAKFAST`, `LUNCH`, `SNACK`, `DINNER`, `SUPPER` (café da manhã, almoço, lanche, jantar, ceia) |
| date | TEXT | índice |
| time | TEXT | |
| created_at | INTEGER | |
| deleted_at | INTEGER? | exclusão adiada |

## 4. Catálogo (US7 — RF14–RF18)

### `media_item` — MediaItemEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| title | TEXT | 1–120 caracteres |
| title_normalized | TEXT | índice; `TextNormalizer.normalize(title)` |
| category | TEXT enum `MediaCategory` | `MOVIE`, `SERIES`, `DORAMA`, `ANIME` |
| status | TEXT enum `WatchStatus` | `WANT_TO_WATCH` (padrão), `WATCHING`, `FINISHED` |
| cover_local_path | TEXT? | relativo a `filesDir`, ex.: `covers/3f2a….webp` |
| cover_url | TEXT? | só `http://`/`https://`; exclusivo com `cover_local_path` |
| season | INTEGER? | ≥ 1; ignorado para `MOVIE` |
| episode | INTEGER? | ≥ 1; ignorado para `MOVIE` |
| notes | TEXT? | ≤ 2000 |
| rating | INTEGER? | 1–5 (luas) ou `NULL` |
| favorite | INTEGER (bool) | |
| created_at / updated_at | INTEGER | |
| deleted_at | INTEGER? | exclusão adiada; a limpeza apaga também o arquivo da capa |

## 5. Diário (US4 — RF19–RF24)

### `diary_entry` — DiaryEntryEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| type | TEXT enum `DiaryEntryType` | `NOTE`, `REMINDER`, `LIST` |
| title | TEXT | 1–120 caracteres (nome da lista para `LIST`) |
| body | TEXT? | notas e lembretes |
| notebook | TEXT? | texto livre `trim`; sugestões = `SELECT DISTINCT notebook` |
| date | TEXT? | data associada opcional |
| time | TEXT? | só `REMINDER`; exige `date` |
| created_date | TEXT | data local da criação |
| effective_date | TEXT | `date ?: created_date`; índice (calendário/filtro, FR-054) |
| completed | INTEGER (bool) | só `REMINDER` |
| created_at / updated_at | INTEGER | |
| deleted_at | INTEGER? | exclusão adiada; cancela o alarme |

### `diary_checklist_item` — DiaryChecklistItemEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| entry_id | INTEGER FK → diary_entry(id) ON DELETE CASCADE | índice |
| text | TEXT | 1–200 caracteres |
| position | INTEGER | ordem na lista |
| done | INTEGER (bool) | |

Derivados: lista concluída ⇔ `COUNT(items) > 0 AND COUNT(items WHERE done = 0) = 0`; filtro
"Concluídos" = lembretes `completed = 1` ∪ listas concluídas (FR-055). Dias com ponto no
calendário = `SELECT DISTINCT effective_date WHERE effective_date BETWEEN :mesInicio AND
:mesFim AND deleted_at IS NULL`.

Transições de lembrete com notificação: salvar com `date+time` futuros e não concluído →
agenda; editar `date/time` → reagenda; `completed = 1`, exclusão ou data passada → cancela
(FR-051b).

## 6. Progresso e gamificação (US5/US8 — RF25–RF30)

### `xp_grant` — XpGrantEntity

| Campo | Tipo | Regras |
|---|---|---|
| id | INTEGER PK | |
| source | TEXT enum `XpSource` | `DOSE`, `MEAL`, `DIARY`, `WATER`, `CARE_FEED`, `CARE_PET`, `CARE_SLEEP`, `CARE_PLAY` |
| source_key | TEXT | ver research.md §R6 |
| local_date | TEXT | dia local da concessão (limites diários) |
| amount | INTEGER | 15 ou 10 |
| granted_at | INTEGER | cooldown de 30 min por tipo de cuidado |

`UNIQUE(source, source_key)`; índice `(local_date, source)`. Nunca é apagada nem alterada
(FR-064). XP total = `SUM(amount)`; nível = 1 + ⌊XP/100⌋.

### `pet_state` — PetStateEntity

| Campo | Tipo | Regras |
|---|---|---|
| pet_id | INTEGER PK | 1–10 (catálogo estático) |
| name | TEXT | 1–24 caracteres; padrão = nome do catálogo |
| unlocked_at | INTEGER? | `NULL` = bloqueado; bichinho 1 desbloqueado no seed |
| unlock_announced | INTEGER (bool) | mensagem de desbloqueio exibida uma vez (FR-067) |
| mood, hunger, affection, rest | INTEGER | 0–100, iniciam em 75 (FR-061) |
| decay_anchor_at | INTEGER | ver research.md §R7 |
| equipped_head, equipped_neck, equipped_body | TEXT? | ids de itens de guarda-roupa liberados |

### `unlocked_item` — UnlockedItemEntity

| Campo | Tipo | Regras |
|---|---|---|
| item_id | TEXT PK | id do catálogo estático |
| kind | TEXT enum `ItemKind` | `WARDROBE`, `DECOR` |
| unlocked_at | INTEGER | |
| placed_x, placed_y | REAL? | só `DECOR`; posição normalizada 0..1 no cenário; `NULL` = guardado |

Linhas são criadas pelo `SelfCareRepository` sempre que o nível ou o XP cruza um limiar
(dentro da mesma transação da concessão), e pelo seed para os itens iniciais.

## 7. DataStore Preferences (`settings`)

| Chave | Tipo | Padrão |
|---|---|---|
| `water_goal_ml` | Int | 2000 (FR-020) |
| `theme_mode` | String `LIGHT`/`DARK`/`SYSTEM` | `LIGHT` (FR-009) |
| `active_pet_id` | Int | 1 |
| `catalog_seeded` | Boolean | false → seed na primeira abertura |
| `exact_alarm_hint_shown` | Boolean | false |

## 8. Catálogo estático (código em `:domain`, não no banco)

### Bichinhos (`UnlockCatalog.pets`)

| # | Nome padrão | Criatura | XP |
|---|---|---|---|
| 1 | Musgo | raposinha de orelhas pontudas | 0 |
| 2 | Lume | cervinho com galhadas | 150 |
| 3 | Nanquim | coelho com coroa de flores | 300 |
| 4 | Orvalho | coruja de olhos fechados | 450 |
| 5 | Bruma | gato da névoa, de perfil | 600 |
| 6 | Cardo | ouriço de capa de folhas | 750 |
| 7 | Lírio | lebre de orelhas longas | 900 |
| 8 | Sereno | pequeno dragão de musgo | 1050 |
| 9 | Ninho | passarinho de penas eriçadas | 1200 |
| 10 | Aurora | cervo-lunar adormecido | 1350 |

### Guarda-roupa (`UnlockCatalog.wardrobe`) — FR-069

| Nível | Item | Posição |
|---|---|---|
| 1 | Coroa de flores | cabeça |
| 1 | Cachecol de tricô | pescoço |
| 2 | Suéter de musgo | corpo |
| 3 | Gorro de lã | cabeça |
| 4 | Laço de fita blush | pescoço |
| 5 | Capa de névoa | corpo |
| 6 | Raminho de folhas | cabeça |
| 7 | Lenço de bolinhas | pescoço |
| 8 | Colete de retalhos | corpo |
| 9 | Coroa de lua | cabeça |
| 10 | Sininho de prata | pescoço |
| 11 | Manto de penas | corpo |

### Decoração (`UnlockCatalog.decor`) — FR-071

| XP | Item |
|---|---|
| 0 | Luminária de lua |
| 0 | Pilha de cadernos |
| 0 | Vaso de plantas |
| 0 | Tapete tecido |
| 200 | Almofada de retalhos |
| 400 | Estante de potes |
| 600 | Varal de desenhos |
| 800 | Xícara fumegante |
| 1000 | Móbile de folhas |
| 1200 | Janela com chuva |
| 1400 | Cesto de lã |
| 1600 | Lanterna de papel |

Nomes e criaturas são o conteúdo inicial; podem mudar por emenda da spec sem alterar o esquema
(ids estáveis `pet_1…pet_10`, `wardrobe_flower_crown`, `decor_moon_lamp` etc.).

## 9. Migrações

Versão 1 é a primeira entrega. Toda mudança de esquema posterior exige `Migration(n, n+1)`
escrita à mão, JSON de esquema exportado e teste com `MigrationTestHelper` (Princípio IV).
