# Implementation Plan: Busca online de obras e aba de Música

**Branch**: `003-busca-online-musica` (trabalho no `master`, como na 001 e na 002) | **Date**: 2026-12-09 |
**Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/003-busca-online-musica/spec.md`

## Summary

Três serviços online opcionais, todos desligados até a pessoa permitir: busca de obras no TMDB
dentro do cadastro de Séries (preenche título, categoria inferida, capa e sinopse), e uma aba
nova Música com catálogo de álbuns (busca no MusicBrainz ou cadastro manual, status, luas, favorito,
notas) e histórico de músicas contado no próprio aparelho (tocando agora, 50 últimas, 10 artistas
do mês; revisão de 2026-12-09, ADR 0013). As
chamadas passam por um único portão (`OnlineServices`) que checa consentimento e chave antes de
tocar a rede; OkHttp + kotlinx.serialization, sem biblioteca nova de verdade. Banco 2 → 3 ganha
`synopsis` e `tmdb_ref` nas obras e a tabela `album`. Tudo que é guardado funciona offline.

## Technical Context

**Language/Version**: Kotlin 2.5.0, JDK toolchain 17 (sem mudança)

**Primary Dependencies**: as da 002; OkHttp passa a ser declarado no catálogo (já vinha pelo
Coil), e `kotlinx-coroutines-test` já existe para os ViewModels. Nenhuma outra dependência.

**Storage**: Room `diario_jaque.db` 2 → 3 (`MIGRATION_2_3`, esquema `3.json`); DataStore ganha
`online_tmdb`, `online_musicbrainz`, `listening_on`; banco 3 → 4 com a tabela `listen`; capas de
álbuns em `filesDir/covers/` (galeria) ou link + cache do Coil (como as obras)

**Testing**: JUnit 5 em `:domain`; JUnit 4 + Robolectric + Compose UI Test + Roborazzi em `:app`;
JSON reais dos serviços em `src/test/resources/online/` com interceptor falso; `MigrationTestHelper`

**Target Platform**: Android 8.0+ (`minSdk 26`, `targetSdk 35`), retrato

**Project Type**: mobile-app (`:app`, `:domain`, `:lint-rules`)

**Performance Goals**: resultados em ≤ 2 s após parar de digitar (SC-201, debounce 350 ms +
tempo limite 10 s); busca local em 500 álbuns ≤ 500 ms por letra (SC-205)

**Constraints**: nenhum pedido sem consentimento (SC-204); chaves só no build (FR-204); offline
para tudo que é guardado (SC-203); Sistema de Design, sem pixel art nas telas novas; APK pessoal

**Scale/Scope**: 4 histórias, 30 requisitos (FR-200..242), 2 serviços externos, 5 endpoints;
telas novas: Música (Álbuns e Histórico), Editar álbum; telas alteradas: Editar obra,
Configurações, Créditos, barra inferior

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constituição v1.4.1 (revisão de 2026-12-09 conferida com a v1.6.0).

| Princípio | Como o plano atende | Pré | Pós |
|---|---|---|---|
| I. Requisitos | Contratos e tarefas citam FR-200..242 e SC-200..206 | ✅ | ✅ |
| II. Modular | Regras puras em `:domain` (`CategoryInference`, `AlbumFilter`, `OnlineText`, `DuplicateKey`); rede só em `core/online`; UI não chama HTTP nem DAO | ✅ | ✅ |
| III. Offline | Serviços opcionais, desligados por padrão, com frase de motivo e cadastro manual no mesmo lugar; o que é guardado não depende de rede | ✅ | ✅ |
| IV. Integridade | `MIGRATION_2_3` aditiva, testada; exclusão de álbum com desfazer e purga | ✅ | ✅ |
| V. Privacidade | Consentimento por serviço, explicado antes do primeiro envio, revogável; só sai o texto buscado; histórico de músicas só no aparelho, com "Acesso a notificações" pedido na hora de usar, explicado, pausável e apagável; nada de analytics | ✅ | ✅ |
| VI. Acessibilidade | Componentes novos com 48 dp, rótulos, estados em texto; fonte 200% e auditoria (SC-206) | ✅ | ✅ |
| VII. Identidade | Cabeçalho Elfo na Música; estado vazio com a Lua; capas com vinheta; sem pixel art | ✅ | ✅ |
| VIII. Tokens | `OnlineSearchField`, `SearchResultRow`, `ConsentCard`, `ListenRow` entram no design system antes das telas | ✅ | ✅ |
| IX. Testes | Domínio, parsers, portão (SC-204), ViewModels, migração, DAO, telas, desempenho, acessibilidade | ✅ | ✅ |
| X. Medicamentos | Não tocado | ✅ | ✅ |
| XI. Gamificação | Música não dá XP nesta versão; nenhuma mensagem de pressão | ✅ | ✅ |
| XII. Incremental | US4 (portão) → US1 → US2 → US3; nenhum dado fictício no APK | ✅ | ✅ |
| XIII. Documentação | ADR 0011 (serviços online) e 0012 (banco 3); créditos; FR-000a da 001 atualizado | ✅ | ✅ |
| XIV. APK | Build sem chaves continua compilando (serviços indisponíveis); chaves por `local.properties` documentadas | ✅ | ✅ |
| XV. Anti-genérico | Sem logos coloridos, sem badges, sem FAB "+"; lista de resultados em linhas, não grade de cartões-foto | ✅ | ✅ |
| XVI. Tamagotchi | Não tocado | ✅ | ✅ |

**Ajustes de interpretação** (não são violações; viram a emenda v1.5.0 de research.md §R11):

1. **Capas carregadas por link** são conteúdo escolhido pela pessoa, como já valia na 001
   (FR-035a); a proibição de "recursos visuais carregados da rede" do Princípio III vale para a
   arte da interface.
2. **Módulo novo "música"** não está na lista de módulos de produto da constituição; a emenda o
   inclui. Ele segue II, IV, IX e XI como os outros.
3. **"Rede: nenhuma funcionalidade principal pode depender de internet"**: só a busca e o
   histórico dependem; catálogo de obras e de álbuns funcionam sem rede (cadastro manual).

Gate: **PASS** (sem violações; Complexity Tracking vazio). A emenda v1.5.0 é a primeira tarefa.

## Project Structure

### Documentation (this feature)

```text
specs/003-busca-online-musica/
├── plan.md                    # este arquivo
├── research.md                # Fase 0 (R1–R12, ADRs 0011 e 0012)
├── data-model.md              # Fase 1: banco v3, DataStore, modelos em memória
├── quickstart.md              # Fase 1: chaves, validação automática e manual
├── contracts/
│   ├── domain-rules.md        # CategoryInference, AlbumFilter, OnlineText, DuplicateKey
│   ├── online-services.md     # OnlineServices, TmdbClient, MusicBrainzClient, erros, endpoints
│   └── ui-and-navigation.md   # aba Música, rotas, componentes novos, Configurações, Créditos
├── checklists/requirements.md
└── tasks.md                   # Fase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
domain/src/main/kotlin/com/diariojaque/domain/
├── media/CategoryInference.kt          # novo
├── music/AlbumFilter.kt                # novo: ListenStatus, AlbumQuery, matches
└── online/OnlineText.kt  DuplicateKey.kt  # novos
domain/src/test/kotlin/...              # testes de cada arquivo acima

app/build.gradle.kts                    # buildConfig + TMDB_TOKEN de local.properties
app/src/main/java/com/diariojaque/
├── core/online/                        # novo
│   ├── OnlineServices.kt               # portão: consentimento + chave → cliente
│   ├── OnlineResult.kt                 # Ok / Unavailable / Offline / RateLimited / NotFound / Error
│   ├── TmdbClient.kt  TmdbDto.kt
│   └── MusicBrainzClient.kt  JsonReading.kt
├── core/listening/                     # MusicListenerService, ListeningRecorder, ListeningRepository, ListeningAccess
├── core/database/                      # AppDatabase v3, MIGRATION_2_3, AlbumEntity, AlbumDao; MediaItemEntity + synopsis, tmdb_ref
├── core/data/                          # AlbumRepository (novo); MediaRepository + sinopse/tmdbRef; DeletionPurger + álbuns
├── core/datastore/SettingsRepository.kt  # preferências dos serviços
├── core/theme/components/              # OnlineSearchField, SearchResultRow, ConsentCard, ListenRow
├── res/drawable/ic_music.xml           # novo ícone da barra
├── navigation/                         # + Music, AlbumEdit; barra com 5 abas
└── feature/
    ├── media/                          # MediaEditScreen/ViewModel com busca TMDB e Sinopse
    ├── music/                          # novo: MusicScreen, AlbumsSection, HistorySection, AlbumEditScreen, ViewModels
    └── settings/                       # seção "Serviços online", texto de "Seus dados", créditos "Dados e capas"
app/schemas/.../3.json                  # gerado
app/src/test/resources/online/*.json    # respostas reais salvas dos serviços
app/src/test/... e app/src/androidTest/.../Migration2To3Test.kt
docs/adr/0011-servicos-online.md, 0012-banco-v3-albuns.md
```

**Structure Decision**: mesma estrutura de três módulos. Rede fica isolada em `core/online`, que
só os repositórios e ViewModels de busca usam; o domínio continua sem dependências de Android.

## Complexity Tracking

Sem violações a justificar.
