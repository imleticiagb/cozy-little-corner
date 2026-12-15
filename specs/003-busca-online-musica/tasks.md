---

description: "Lista de tarefas da feature 003 (busca online de obras no TMDB e aba de Música com MusicBrainz e histórico local)"
---

# Tasks: Busca online de obras e aba de Música

**Input**: Design documents from `specs/003-busca-online-musica/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: obrigatórios pelo Princípio IX da constituição. Cada fase traz os testes do código
que ela cria; uma tarefa só está pronta com seus testes verdes.

**Organization**: Fase 1 prepara constituição, ADRs, build e fixtures; Fase 2 cria regras puras,
preferências, o portão `OnlineServices`, o banco v3 e os componentes novos; Fases 3 a 6 seguem
as histórias por prioridade (US4 e US1, ambas P1, depois US2 e US3); Fase 7 fecha a verificação.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência pendente)
- **[Story]**: história da spec 003 (US1…US4)
- Restrições de campos são citadas como `data-model.md` + `Entidade.campo`, sem repetir a regra

## Path Conventions

- `A/` = `app/src/main/java/com/diariojaque/`
- `AR/` = `app/src/main/res/`
- `AT/` = `app/src/test/java/com/diariojaque/` (Robolectric/JVM)
- `ATR/` = `app/src/test/resources/online/`
- `AIT/` = `app/src/androidTest/java/com/diariojaque/` (instrumentado)
- `D/` = `domain/src/main/kotlin/com/diariojaque/domain/`
- `DT/` = `domain/src/test/kotlin/com/diariojaque/domain/`

---

## Phase 1: Setup (governança, build e fixtures)

**Purpose**: registrar as decisões, preparar o build para receber as chaves sem gravá-las no
repositório e salvar as respostas reais dos serviços para os testes.

- [X] T001 Aplicar a emenda v1.5.0 em `.specify/memory/constitution.md` via `/speckit-constitution` (research.md §R11): módulo "música (álbuns)" na lista de módulos; serviços online opcionais (TMDB, Last.fm) permitidos desligados por padrão com consentimento por serviço; capas por link são conteúdo da pessoa, não arte da interface
- [X] T002 [P] Atualizar FR-000a em `specs/001-diario-jaque-app/spec.md` com as três exceções de FR-205 (capas por link, buscas online, histórico do Last.fm)
- [X] T003 [P] Escrever `docs/adr/0011-servicos-online.md` (research.md §R1, §R4, §R5, §R6: OkHttp + kotlinx.serialization, endpoints, chaves por `local.properties`/variáveis de ambiente, portão único de consentimento)
- [X] T004 [P] Escrever `docs/adr/0012-banco-v3-albuns.md` (research.md §R7: colunas novas em `media_item`, tabela `album`, migração à mão)
- [X] T005 Declarar `okhttp` em `gradle/libs.versions.toml` na mesma versão que o Coil 3.6.3 já traz e adicioná-lo como `implementation` em `app/build.gradle.kts`
- [X] T006 Em `app/build.gradle.kts`, ligar `buildFeatures.buildConfig` e criar `BuildConfig.TMDB_TOKEN` e `BuildConfig.LASTFM_API_KEY` lidos de `local.properties` (`tmdb.token`, `lastfm.apiKey`) ou das variáveis `TMDB_TOKEN`/`LASTFM_API_KEY`, vazios quando ausentes (research.md §R5); confirmar que `./gradlew :app:assembleDebug` compila sem as chaves
- [X] T007 [P] Salvar em `ATR/` as fixtures listadas em contracts/online-services.md "Fixtures de teste" (`tmdb_multi_mushishi.json`, `tmdb_multi_sc202.json`, `tmdb_401.json`, `lastfm_album_search_blonde.json`, `lastfm_recent_nowplaying.json`, `lastfm_top_artists.json`, `lastfm_error_6.json`, `lastfm_error_17.json`, `lastfm_error_29.json`, `lastfm_album_default_image.json`), montadas a partir da documentação pública dos serviços, sem chaves e sem dados pessoais

---

## Phase 2: Foundational (regras puras, preferências, portão, banco v3, componentes)

**Purpose**: tudo de que as histórias dependem.

**⚠️ CRITICAL**: nenhuma história começa antes desta fase terminar (o banco v3 muda a entidade de
obras usada por US1 e cria a de álbuns usada por US2 e US3; o portão é usado por todas).

### Regras puras (`:domain`)

- [X] T008 [P] Criar `D/online/OnlineText.kt` com `query`, `title`, `synopsis`, `year` e `isValidLastFmUsername` (contracts/domain-rules.md, seções OnlineText e LastFmUsername; data-model.md §1 `MediaItemEntity.synopsis` e §3 `lastfm_username`)
- [X] T009 [P] Criar `D/online/DuplicateKey.kt` com `album(title, artist)` (contracts/domain-rules.md, seção DuplicateKey)
- [X] T010 [P] Testar `OnlineText` em `DT/online/OnlineTextTest.kt`: consulta com 0, 1 e 2 caracteres, título de 121 caracteres, sinopse vazia, com 2000 e com 2001 caracteres (1999 + "…"), anos válidos e inválidos, nomes do Last.fm válidos e inválidos
- [X] T011 [P] Testar `DuplicateKey` em `DT/online/DuplicateKeyTest.kt`: maiúsculas e acentos diferentes geram a mesma chave; artistas diferentes, chaves diferentes

### Preferências dos serviços

- [X] T012 Em `A/core/datastore/SettingsRepository.kt`, acrescentar as chaves `online_tmdb`, `online_lastfm_search`, `online_lastfm_history` e `lastfm_username` e os campos de `AppSettings` (data-model.md §3), com `setOnline(service, enabled)` e `setLastFmUsername(name)`; desligar o histórico apaga `lastfm_username` na mesma edição
- [X] T013 Testar em `AT/core/datastore/OnlineSettingsTest.kt`: DataStore vazio (instalação nova) e DataStore da versão anterior começam com os três desligados (FR-200); desligar o histórico apaga o nome (FR-201)

### Portão e clientes (`core/online`)

- [X] T014 Criar `A/core/online/OnlineResult.kt` e `A/core/online/OnlineModels.kt` com `OnlineResult`, `OnlineService`, `WorkSearchResult`, `AlbumSearchResult`, `Listen`, `TopArtist`, `HistorySnapshot` (contracts/online-services.md "Resultado comum"; data-model.md §4)
- [X] T015 Criar `A/core/online/OnlineServices.kt` com a ordem de checagem de contracts/online-services.md "OnlineServices (portão)", `OkHttpClient` com tempo limite de 10 s e sem log de URL; métodos `searchWorks`, `searchAlbums` e `history` ainda delegando a clientes vazios
- [X] T016 Testar o portão em `AT/core/online/OnlineServicesGateTest.kt` com um `Interceptor` que conta pedidos: instalação nova → 0 pedidos nos três métodos; chave vazia → `Unavailable(NO_KEY)` e 0 pedidos; ligar → pedido sai; desligar → 0 pedidos novos (SC-204)
- [X] T017 Instanciar `OnlineServices` em `A/di/AppContainer.kt` com `BuildConfig.TMDB_TOKEN` e `BuildConfig.LASTFM_API_KEY`

### Banco v3

- [X] T018 Em `A/core/database/entity/MediaItemEntity.kt`, acrescentar as colunas de data-model.md §1 `MediaItemEntity.synopsis` e `MediaItemEntity.tmdbRef`
- [X] T019 [P] Criar `A/core/database/entity/AlbumEntity.kt` com os campos e índices de data-model.md §2 (`AlbumEntity.title`, `AlbumEntity.titleNormalized`, `AlbumEntity.artist`, `AlbumEntity.artistNormalized`, `AlbumEntity.status`, `AlbumEntity.coverLocalPath`, `AlbumEntity.coverUrl`, `AlbumEntity.notes`, `AlbumEntity.rating`, `AlbumEntity.favorite`, `AlbumEntity.lastFmRef`, `AlbumEntity.createdAt`, `AlbumEntity.updatedAt`, `AlbumEntity.deletedAt`) e o conversor de `ListenStatus` em `A/core/database/Converters.kt`
- [X] T020 [P] Criar `D/music/AlbumFilter.kt` com `ListenStatus`, `AlbumQuery` e `AlbumFilter` (contracts/domain-rules.md, seção AlbumFilter) e testes em `DT/music/AlbumFilterTest.kt` (texto no título ou no artista, sem acento, status em "ou", favoritos, critérios combinados)
- [X] T021 Criar `A/core/database/dao/AlbumDao.kt` (observar não excluídos, inserir, atualizar, marcar/desmarcar exclusão, `deletedBefore`, `purgeDeleted`, buscar por `title_normalized` + `artist_normalized` e por `lastfm_ref`)
- [X] T022 Em `A/core/database/AppDatabase.kt` e `A/core/database/Migrations.kt`, subir para a versão 3 com `MIGRATION_2_3` à mão (research.md §R7) e exportar `app/schemas/.../3.json`
- [X] T023 Testar a migração em `AT/core/database/Migration2To3Test.kt` (Robolectric) e `AIT/core/database/Migration2To3Test.kt`: banco v2 com obras → v3 com as mesmas obras, `MediaItemEntity.synopsis` e `MediaItemEntity.tmdbRef` nulos, tabela `album` vazia com seus índices
- [X] T024 Estender `A/core/data/DeletionPurger.kt` para purgar álbuns excluídos e apagar a capa copiada (data-model.md §2 `AlbumEntity.deletedAt`, `AlbumEntity.coverLocalPath`) e testar em `AT/core/database/AlbumDaoTest.kt`

### Componentes novos do design system

- [X] T025 [P] Criar `A/core/theme/components/OnlineSearch.kt` com `OnlineSearchField` e `SearchResultRow` (contracts/ui-and-navigation.md "Componentes novos do design system"), só com tokens
- [X] T026 [P] Criar `A/core/theme/components/ConsentCard.kt` com `ConsentCard` (contracts/ui-and-navigation.md), sem coral
- [X] T027 [P] Criar `A/core/theme/components/ListenRow.kt` com `ListenRow` (contracts/ui-and-navigation.md)
- [X] T028 Acrescentar os quatro componentes a `AT/core/theme/ComponentGallery.kt`, às capturas de `AT/core/theme/ComponentScreenshotTest.kt` (claro e escuro) e aos testes de alvo de toque em `AT/core/theme/TouchTargetTest.kt`; gravar as capturas com `-Proborazzi.test.record=true`

**Checkpoint**: `./gradlew :domain:test :app:testDebugUnitTest` verde; o app abre igual ao de antes.

---

## Phase 3: User Story 4 - Consentimento e transparência (Priority: P1) 🎯 MVP

**Goal**: a pessoa sabe o que sai do aparelho e liga ou desliga cada serviço em Configurações.

**Independent Test**: instalação nova sem ligar nada → nenhum pedido ao TMDB nem ao Last.fm;
ligar e desligar cada serviço em Configurações e conferir texto e efeito.

- [X] T029 [US4] Em `A/feature/settings/SettingsScreen.kt` e `A/feature/settings/SettingsViewModel.kt`, criar a seção "Serviços online" antes de "Seus dados" com as três caixas, as frases e o estado "Indisponível nesta versão do app" quando faltar a chave (contracts/ui-and-navigation.md "Configurações"); o campo do nome do Last.fm aparece com o histórico ligado e valida com `isValidLastFmUsername` (data-model.md §3 `lastfm_username`)
- [X] T030 [US4] Trocar o texto de "Seus dados" em `A/feature/settings/SettingsScreen.kt` pelo de contracts/ui-and-navigation.md (FR-202)
- [X] T031 [US4] Testar em `AT/feature/settings/OnlineSettingsScreenTest.kt`: três caixas desmarcadas numa instalação nova; marcar e desmarcar grava a preferência; desmarcar o histórico apaga o nome; sem chave a caixa fica desativada com a frase; texto novo de "Seus dados" presente
- [X] T032 [US4] Acrescentar Configurações com a seção nova às capturas em `AT/feature/ScreensScreenshotTest.kt` e à fonte 200% em `AT/accessibility/FontScaleScreenshotTest.kt`

**Checkpoint**: US4 funciona sozinha; nenhum serviço faz pedido sem a caixa marcada.

---

## Phase 4: User Story 1 - Buscar a obra no TMDB ao cadastrar (Priority: P1)

**Goal**: buscar a obra pelo nome no cadastro e ter título, categoria, capa e sinopse preenchidos.

**Independent Test**: com internet, buscar "Mushishi", escolher e salvar; sem internet, a obra
aparece com categoria Anime, sinopse e capa do cache.

- [X] T033 [P] [US1] Criar `D/media/CategoryInference.kt` (contracts/domain-rules.md, seção CategoryInference)
- [X] T034 [P] [US1] Testar em `DT/media/CategoryInferenceTest.kt` as 10 obras de SC-202 (10/10) e as bordas da tabela do contrato (animação não japonesa, série sem país, maiúsculas)
- [X] T035 [US1] Criar `A/core/online/TmdbDto.kt` e `A/core/online/TmdbClient.kt` (contracts/online-services.md "TmdbClient") e ligar `OnlineServices.searchWorks` a ele
- [X] T036 [US1] Testar em `AT/core/online/TmdbClientTest.kt` com as fixtures: filtra `person`, no máximo 20, título/ano/capa/sinopse mapeados, categoria inferida, `tmdbRef` = `"tv:<id>"`, cabeçalho `Bearer` presente, 401 → `KEY_REJECTED`, 429 → `RateLimited`, `IOException` → `Offline`
- [X] T037 [US1] Em `A/core/data/MediaRepository.kt`, levar `synopsis` e `tmdbRef` em `MediaInput` e `MediaItem` (data-model.md §1 `MediaItemEntity.synopsis`, `MediaItemEntity.tmdbRef`) e criar `findByTmdbRef(ref)` para o aviso de repetido; testar em `AT/core/data/MediaAndDiaryRepositoriesTest.kt`
- [X] T038 [US1] Em `A/feature/media/MediaViewModel.kt` (ou um `MediaEditViewModel` novo no mesmo pacote), criar o estado da busca com `debounce(350 ms)`, mínimo de 2 letras e `mapLatest` (research.md §R8); escolher um resultado substitui título, categoria, capa e sinopse e mantém status, temporada, episódio, luas, favorito e notas
- [X] T039 [US1] Testar o ViewModel em `AT/feature/media/MediaSearchViewModelTest.kt` com `kotlinx-coroutines-test`: digitação rápida gera um só pedido; resposta antiga descartada; trocar de resultado preserva os campos da pessoa; consentimento negado mostra a frase de desligado
- [X] T040 [US1] Em `A/feature/media/MediaEditScreen.kt`, pôr `OnlineSearchField` "Buscar no TMDB" acima do título, `ConsentCard` no primeiro foco sem consentimento, lista de até 20 `SearchResultRow`, campo "Sinopse" com contador até 2000 e o diálogo de repetido (contracts/ui-and-navigation.md "Editar obra")
- [X] T041 [US1] Testar a tela em `AT/feature/MediaAndDiaryScreensTest.kt`: buscar com cliente falso, tocar no resultado e salvar → obra com categoria Anime e sinopse; sem internet → frase de `Offline` e campos manuais editáveis; repetido → diálogo com as duas saídas
- [X] T042 [US1] Acrescentar Editar obra com resultados e com o cartão de consentimento às capturas de `AT/feature/ScreensScreenshotTest.kt` e à fonte 200%

**Checkpoint**: US1 + US4 entregáveis juntas (MVP).

---

## Phase 5: User Story 2 - Catálogo de álbuns na aba Música (Priority: P2)

**Goal**: aba Música com coleção de álbuns buscáveis no Last.fm ou cadastrados à mão.

**Independent Test**: buscar "Blonde", guardar como Ouvindo com 4 luas; sem internet, álbum
visível e busca/filtros funcionando.

- [X] T043 [P] [US2] Criar `A/core/online/LastFmDto.kt` e `A/core/online/LastFmClient.kt` com `searchAlbums` (contracts/online-services.md "LastFmClient") e ligar `OnlineServices.searchAlbums`
- [X] T044 [P] [US2] Testar em `AT/core/online/LastFmAlbumSearchTest.kt`: até 20 álbuns, capa `extralarge`, imagem-padrão → sem capa, erro 10/26 → `KEY_REJECTED`, 29 → `RateLimited`
- [X] T045 [US2] Criar `A/core/data/AlbumRepository.kt` com observar com `AlbumQuery`, salvar (cadastro manual e a partir da busca), excluir com desfazer, capa por galeria ou link (reusa `CoverStorage` e `CoverChange`) e `findDuplicate` (data-model.md §2 `AlbumEntity.title`, `AlbumEntity.artist`, `AlbumEntity.status`, `AlbumEntity.coverUrl`, `AlbumEntity.notes`, `AlbumEntity.rating`, `AlbumEntity.lastFmRef`); registrar em `A/di/AppContainer.kt`
- [X] T046 [US2] Testar `AlbumRepository` em `AT/core/data/AlbumRepositoryTest.kt`: padrão `WANT_TO_LISTEN`, limites de título/artista/notas, link inválido recusado, desfazer, repetido por chave e por `mbid`
- [X] T047 [P] [US2] Criar `AR/drawable/ic_music.xml` no traço dos ícones da barra
- [X] T048 [US2] Em `A/navigation/Routes.kt` e `A/navigation/AppNavHost.kt`, criar `Music(section)` e `AlbumEdit(id)` e a quinta aba na ordem Início, Séries, Música, Diário, Casinha (contracts/ui-and-navigation.md "Barra inferior e rotas")
- [X] T049 [US2] Criar `A/feature/music/MusicScreen.kt` (cabeçalho Elfo, `FilterTag` Álbuns/Histórico com crossfade) e `A/feature/music/AlbumsSection.kt` + `A/feature/music/AlbumsViewModel.kt` (busca a cada letra, filtros, "Limpar filtros", estado vazio com a Lua, exclusão com desfazer)
- [X] T050 [US2] Criar `A/feature/music/AlbumEditScreen.kt` + `A/feature/music/AlbumEditViewModel.kt` com busca no Last.fm (mesmo debounce de T038 extraído para um helper comum em `A/feature/common/`), campos manuais e aviso de repetido (contracts/ui-and-navigation.md "Editar álbum")
- [X] T051 [US2] Testar telas em `AT/feature/MusicScreensTest.kt`: guardar da busca, cadastro manual, filtros combinados, desfazer, repetido, sem internet mostra a frase e o cadastro manual; navegação pela quinta aba em `AT/navigation/`
- [X] T052 [US2] Testar desempenho em `AT/performance/AlbumSearchPerformanceTest.kt`: 500 álbuns, atualização ≤ 500 ms por letra (SC-205), no molde do teste de SC-005
- [X] T053 [US2] Acrescentar Música (Álbuns cheia e vazia) e Editar álbum às capturas claro/escuro e à fonte 200%; atualizar a captura da barra inferior com 5 abas

**Checkpoint**: US2 funciona sem US3; tudo guardado funciona offline.

---

## Phase 6: User Story 3 - Histórico do Last.fm (Priority: P3)

**Goal**: ver as últimas músicas e os artistas do mês pelo nome público do Last.fm.

**Independent Test**: ligar o histórico com um usuário público e conferir as duas listas.

- [X] T054 [US3] Em `A/core/online/LastFmClient.kt`, acrescentar `recentTracks` e `topArtists` e ligar `OnlineServices.history` com as duas chamadas em paralelo (contracts/online-services.md "LastFmClient")
- [X] T055 [US3] Testar em `AT/core/online/LastFmHistoryTest.kt`: "ouvindo agora" primeiro com `playedAt` nulo, até 50 datadas, álbum vazio → nulo, 10 artistas com contagem, erros 6 e 17 → `NotFound`
- [X] T056 [US3] Criar `A/feature/music/HistorySection.kt` + `A/feature/music/HistoryViewModel.kt`: cartão de consentimento com o campo do nome, carregar ao abrir e ao puxar, "Artistas do mês", "Últimas músicas" com `ListenRow`, `NotFound` com campo para corrigir, nada guardado ao sair (FR-231)
- [X] T057 [US3] Ligar "Guardar álbum" ao `AlbumRepository` com `ListenStatus.LISTENING` e aviso de repetido (FR-233; data-model.md §2 `AlbumEntity.status`)
- [X] T058 [US3] Testar em `AT/feature/MusicScreensTest.kt`: histórico desligado não faz pedido; permitir mostra as listas; perfil não encontrado; trocar de usuário descarta a lista anterior; "Guardar álbum" cria com Ouvindo
- [X] T059 [US3] Acrescentar Histórico (desligado, carregado, não encontrado) às capturas claro/escuro e à fonte 200%

**Checkpoint**: as quatro histórias funcionam juntas.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [X] T060 [P] Acrescentar a seção "Dados e capas" em `A/feature/settings/CreditsScreen.kt` (contracts/ui-and-navigation.md "Créditos") e atualizar `AT/feature/settings/CreditsScreenTest.kt`
- [X] T061 Incluir as telas novas em `AT/accessibility/AccessibilityAuditTest.kt` e em `AT/feature/AppearanceAuditTest.kt` (um coral por tela, sem itálico serifado, sem literais) (SC-206)
- [X] T062 Conferir com `git grep` (quickstart.md §1) que nenhuma chave entrou no repositório e que `local.properties` continua ignorado
- [X] T063 Rodar `./gradlew :domain:test :app:testDebugUnitTest`, depois `:app:verifyRoborazziDebug lintDebug :lint-rules:test` separado, e `:app:assembleSmoke`; corrigir o que falhar
- [X] T064 Atualizar `specs/003-busca-online-musica/` (plan, contracts, data-model) onde a implementação divergir (Princípio XIII)
- [X] T065 Validação manual da autora no celular com as chaves reais, pela tabela de quickstart.md §3 (inclui SC-200 e SC-201): TMDB, álbuns, histórico, capas e rankings conferidos em 2026-12-09 num Xiaomi com Android 16

---

## Phase 8: Revisão 2026-12-09 — música sem Last.fm (ADR 0013)

**Purpose**: o Last.fm passou a exigir conta Pro para chaves novas. A busca de álbuns vai para o
MusicBrainz e o histórico passa a ser contado no aparelho. As tarefas T043, T044, T054, T055,
T056 e T058 acima foram refeitas por estas.

- [X] T066 Emenda v1.6.0 em `.specify/memory/constitution.md` (MusicBrainz; histórico local com "Acesso a notificações"), FR-000a da 001 e `docs/adr/0013-musica-sem-lastfm.md`
- [X] T067 [P] Criar `A/core/online/MusicBrainzClient.kt` e `A/core/online/JsonReading.kt` (contracts/online-services.md "MusicBrainzClient"); remover o cliente do Last.fm e `BuildConfig.LASTFM_API_KEY`; testar em `AT/core/online/MusicBrainzClientTest.kt`
- [X] T068 [P] Criar `D/music/ListenTracker.kt` com `ListenRule`, `PlayingTrack` e `ListenTracker` (contracts/domain-rules.md) e testes em `DT/music/ListenTrackerTest.kt`
- [X] T069 Criar `A/core/database/entity/ListenEntity.kt` e `A/core/database/dao/ListenDao.kt` (data-model.md §2b `ListenEntity.track`, `ListenEntity.artist`, `ListenEntity.artistNormalized`, `ListenEntity.album`, `ListenEntity.durationMs`, `ListenEntity.listenedAt`), banco v4 com `MIGRATION_3_4` e testes `Migration3To4Test` (Robolectric e instrumentado)
- [X] T070 Criar `A/core/listening/` (`ListeningRepository`, `ListeningRecorder`, `MusicListenerService`, `ListeningAccess`), registrar o serviço no manifesto e no `AppContainer`; testar em `AT/core/listening/ListeningTest.kt`
- [X] T071 Trocar em `A/core/datastore/SettingsRepository.kt` as preferências do Last.fm por `online_musicbrainz` e `listening_on` (data-model.md §3) e ajustar `AT/core/datastore/OnlineSettingsTest.kt`
- [X] T072 Reescrever `A/feature/music/HistoryViewModel.kt` e a seção Histórico de `A/feature/music/MusicScreen.kt` (contracts/ui-and-navigation.md "Histórico"); testes em `AT/feature/MusicScreensTest.kt`
- [X] T073 Seção "Histórico de músicas" em `A/feature/settings/SettingsScreen.kt` e `SettingsViewModel.kt` (pausar, dar/tirar acesso, apagar com confirmação) e novo texto de "Seus dados"; testes em `AT/feature/settings/OnlineSettingsScreenTest.kt`
- [X] T074 Créditos com MusicBrainz e Cover Art Archive; capturas, auditoria de acessibilidade e fonte 200% atualizadas
- [X] T075 Atualizar spec, plan, research, data-model, contracts e quickstart desta feature
- [X] T076 Capa automática ao guardar do histórico (FR-233a): `D/music/AlbumMatch.kt` com testes em `DT/music/AlbumMatchTest.kt`; `HistoryViewModel.saveAlbum` busca no MusicBrainz; testes em `AT/feature/MusicScreensTest.kt`
- [X] T077 Emenda v1.6.1 da constituição (capa entre o que o app lê do player) e FR-234/FR-235 em spec, data-model e contracts
- [X] T078 [P] Criar `D/music/ListenPeriod.kt` com testes em `DT/music/ListenPeriodTest.kt`; `ListenDao.topTracks`/`countSince` e `ListeningRepository.topTracks`/`topArtists`/`scrobbles` por período
- [X] T079 [P] Criar `A/core/listening/ListeningArt.kt` (data-model.md §2c), passar a capa do player pelo `MusicListenerService` e `ListeningRecorder`; testes em `AT/core/listening/ListeningTest.kt`
- [X] T080 `ListenRow` com capa e novo `RankRow`; seção Histórico com período, scrobbles, Top músicas e Top artistas; testes em `AT/feature/MusicScreensTest.kt` e capturas
- [X] T081 Capa do player em Álbuns (ao guardar e como substituta), pausa sem trocar de player no `MusicListenerService` e log de diagnóstico sem títulos
- [X] T082 Regra de contagem passa a 30 s tocando (`ListenRule.REQUIRED_MS`), com testes, spec, contrato, research e ADR 0013 atualizados

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Fase 1)**: T001 antes de qualquer código; T005–T006 antes da Fase 2; T007 antes dos testes de cliente.
- **Foundational (Fase 2)**: depende da Fase 1; bloqueia todas as histórias.
- **US4 (Fase 3)**: depende da Fase 2.
- **US1 (Fase 4)**: depende da Fase 2; pode correr junto com US4, mas a entrega do MVP pede as duas.
- **US2 (Fase 5)**: depende da Fase 2; T050 reusa o helper de debounce extraído de T038.
- **US3 (Fase 6)**: depende de US2 (aba Música, `AlbumRepository`, `LastFmClient`).
- **Polish (Fase 7)**: depois das histórias desejadas.

### Within Each User Story

- Regras puras e clientes com testes → repositório → ViewModel com testes → tela com testes → capturas.

### Parallel Opportunities

- Fase 1: T002, T003, T004 e T007 juntas.
- Fase 2: T008–T011 juntas; T019 e T020 juntas; T025–T027 juntas.
- US1: T033 e T034 juntas, em paralelo a T035.
- US2: T043, T044 e T047 juntas.
- US4 e US1 podem ser feitas em paralelo por pessoas diferentes depois da Fase 2.

---

## Parallel Example: User Story 1

```text
Task: "T033 [US1] Criar D/media/CategoryInference.kt"
Task: "T034 [US1] Testar DT/media/CategoryInferenceTest.kt"
Task: "T035 [US1] Criar A/core/online/TmdbClient.kt"
```

## Parallel Example: User Story 2

```text
Task: "T043 [US2] Criar A/core/online/LastFmClient.kt (searchAlbums)"
Task: "T044 [US2] Testar AT/core/online/LastFmAlbumSearchTest.kt"
Task: "T047 [US2] Criar AR/drawable/ic_music.xml"
```

---

## Implementation Strategy

### MVP First (US4 + US1)

1. Fases 1 e 2.
2. Fase 3 (US4): Configurações com os três serviços desligados e o texto novo.
3. Fase 4 (US1): busca no TMDB no cadastro de obras.
4. **Parar e validar**: testes verdes + validação manual da busca de obras com a chave real.

### Incremental Delivery

1. MVP (US4 + US1) → APK de teste.
2. US2 (aba Música com álbuns) → APK de teste.
3. US3 (histórico) → APK de teste.
4. Polimento e validação final.

### Notes

- Nenhum dado fictício no APK; fixtures ficam só em `app/src/test/resources/`.
- Chaves nunca no git; testes recebem chaves falsas pelo construtor.
- Commit só quando a autora pedir.
