---

description: "Lista de tarefas da feature 004 (conta Google, amizades, partes compartilhadas e sincronização opcional)"
---

# Tasks: Conta Google, sincronização e amizades

**Input**: Design documents from `specs/004-conta-amizades/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: obrigatórios pelo Princípio IX da constituição. Cada fase traz os testes do código que
ela cria; uma tarefa só está pronta com seus testes verdes. O Firebase fica atrás de interfaces e
os testes do app usam fakes, sem rede.

**Organization**: Fase 1 prepara documentação, build e a pasta `firebase/`; Fase 2 cria as regras
puras, o banco v5 com `sync_ref`, as preferências, as interfaces com fakes e os testes de
arquitetura; Fases 3 a 6 seguem as histórias (US1 e US2, ambas P1, depois US3 e US4); Fase 7 fecha
a verificação e a entrega.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência pendente)
- **[Story]**: história da spec 004 (US1…US4)
- Restrições de campos são citadas como `data-model.md` + `Entidade.campo`, sem repetir a regra

## Path Conventions

- `A/` = `app/src/main/java/com/diariojaque/`
- `AT/` = `app/src/test/java/com/diariojaque/` (Robolectric/JVM)
- `D/` = `domain/src/main/kotlin/com/diariojaque/domain/`
- `DT/` = `domain/src/test/kotlin/com/diariojaque/domain/`
- `FB/` = `firebase/`

---

## Phase 1: Setup (documentação, build e regras)

**Purpose**: registrar as decisões, fazer o build aceitar o Firebase sem depender do arquivo
privado e criar a pasta das regras.

- [X] T001 [P] Escrever `docs/adr/0014-conta-e-amizades-sem-servidor.md` (research.md §R1, §R2, §R6–R9, §R11, §R12: Credential Manager + Firebase Auth, Firestore só com regras, sem Cloud Functions, chave de depuração mantida, plano gratuito)
- [X] T002 [P] Escrever `docs/adr/0015-banco-v5-sync-ref.md` (research.md §R3–R5: Room como fonte da verdade, `sync_ref`, tombstones, junção por última alteração)
- [X] T003 [P] Revisar FR-000f em `specs/001-diario-jaque-app/spec.md`: backup automático do sistema continua proibido; sincronização opcional da spec 004 permitida, sem diário e medicamentos (FR-344)
- [X] T004 [P] Atualizar `art/README.md`: os quatro desenhos de referência gerados por IA (declaração da autora de 2026-12-09), mantendo a nota da busca reversa; decisão da autora sobre as licenças não comerciais (shubibubi, Kelano) e a ressalva da ToffeeCraft para o envio particular à amiga (FR-345)
- [X] T005 Declarar em `gradle/libs.versions.toml` o Firebase BoM (`firebase-auth`, `firebase-firestore`), `androidx.credentials`, `credentials-play-services-auth`, `googleid` e o plugin `com.google.gms.google-services`, nas versões estáveis mais recentes; adicionar em `app/build.gradle.kts`
- [X] T006 Em `app/build.gradle.kts`, aplicar o plugin do Google Services só se `app/google-services.json` existir e criar `BuildConfig.HAS_ACCOUNT` (research.md §R2); conferir que `./gradlew :app:assembleDebug` compila sem o arquivo e que `.gitignore` continua cobrindo `google-services.json` (FR-343)
- [X] T007 [P] Criar `FB/firebase.json` (só Firestore, regras em `firestore.rules`) e `FB/firestore.rules` negando tudo por padrão, para as histórias preencherem

---

## Phase 2: Foundational (regras puras, banco v5, preferências, interfaces)

**Purpose**: tudo de que as histórias dependem.

**⚠️ CRITICAL**: nenhuma história começa antes desta fase terminar.

### Regras puras (`:domain`)

- [X] T008 [P] Criar `D/social/FriendCode.kt` com `generate`, `normalize` e `display` (contracts/domain-rules.md, seção FriendCode; data-model.md §2 `account_friend_code`)
- [X] T009 [P] Criar `D/social/Nickname.kt` com `validate` e `suggestFrom` (contracts/domain-rules.md, seção Nickname; data-model.md §3 `profiles.nickname`)
- [X] T010 [P] Criar `D/social/ContactQuery.kt` (código ou e-mail com SHA-256) e `D/social/PairId.kt` (contracts/domain-rules.md, seções ContactQuery e PairId)
- [X] T011 [P] Criar `D/social/FriendshipState.kt` com o cálculo a partir das relações (contracts/domain-rules.md, seção FriendshipState)
- [X] T012 [P] Criar `D/sync/MergeRule.kt` com a tabela de contracts/domain-rules.md, seção MergeRule
- [X] T013 [P] Testar em `DT/social/FriendCodeTest.kt`, `NicknameTest.kt`, `ContactQueryTest.kt`, `PairIdTest.kt`, `FriendshipStateTest.kt` e `DT/sync/MergeRuleTest.kt` todos os exemplos e linhas das tabelas de contracts/domain-rules.md (inclusive `"OIL0-1234"` → `01101234`, apelido de 31 caracteres, e-mail com maiúsculas, empate de `updatedAt`)

### Banco v5 (`sync_ref`)

- [X] T014 Criar `A/core/database/entity/SyncRefEntity.kt` e `A/core/database/dao/SyncRefDao.kt` com os campos e restrições de data-model.md §1 `SyncRefEntity.kind`, `SyncRefEntity.local_id`, `SyncRefEntity.sync_id`, `SyncRefEntity.updated_at` e `SyncRefEntity.deleted`
- [X] T015 Em `A/core/database/Migrations.kt` e `AppDatabase.kt`, criar `MIGRATION_4_5` (data-model.md §1: cria `sync_ref` e preenche uma linha por registro existente de água, refeições, obras, álbuns, músicas, XP, bichinhos e itens do quarto); exportar `app/schemas/.../5.json`
- [X] T016 Testar em `AT/core/database/Migration4To5Test.kt` com `MigrationTestHelper`: dados da v4 intactos, uma linha `sync_ref` por registro sincronizável, nenhuma para diário e medicamentos
- [X] T017 Manter `sync_ref` com triggers do SQLite em `A/core/database/SyncTriggers.kt` (instalados na `MIGRATION_4_5` e no `onCreate`/`onOpen` do banco) para água, refeições, obras, álbuns, músicas, XP, bichinhos e itens do quarto; nenhum trigger em diário ou medicamentos (FR-331). Pega também escritas fora dos repositórios (decaimento, limpeza). Preferências de aparência entram na US4 (`PREFS`)
- [X] T018 Testar em `AT/core/cloud/SyncTriggersTest.kt`: salvar e excluir atualiza `sync_ref` (`updated_at` maior, `deleted` na exclusão, mesma identidade); salvar diário ou medicamento não cria linha além do XP

### Preferências

- [X] T019 Em `A/core/datastore/SettingsRepository.kt`, acrescentar as chaves de data-model.md §2 (`account_*`, `sync_on`, `sync_merged_once`, `share_music`, `share_media`, `share_pet`, `pending_requests_seen`), com `clearAccount()` que apaga só elas
- [X] T020 Testar em `AT/core/datastore/AccountSettingsTest.kt`: instalação nova e DataStore da versão anterior começam sem conta, com sincronização e os três interruptores desligados (FR-320, FR-330, SC-304); `clearAccount()` não mexe nas outras preferências

### Interfaces, fakes e guardas

- [X] T021 Criar `A/core/cloud/AccountGateway.kt` e `A/core/cloud/CloudStore.kt` com os tipos de contracts/cloud.md §1 (`Session`, `SignInResult`, `DeleteResult`, `RequestOutcome`, `CloudResult`, `Relations`, `SharedPart`, `PartKind`, `FriendView`, `CloudRecord`); acrescentar as frases novas em `A/core/online/OnlineMessages.kt` (contracts/ui-and-navigation.md, Amizades)
- [X] T022 [P] Criar `AT/testing/FakeAccountGateway.kt` e `AT/testing/FakeCloudStore.kt`, em memória, que seguem as mesmas regras de acesso de contracts/cloud.md §2 (pedido negado por bloqueio vira `NotFound`, `shares` só com amizade), com contagem de chamadas
- [X] T023 Registrar no `A/di/AppContainer.kt` um `AccountGateway` e um `CloudStore` "indisponíveis" quando `BuildConfig.HAS_ACCOUNT` for falso (sem tocar no SDK); `TestEnv` passa a aceitar os fakes
- [X] T024 [P] Testar em `AT/feature/CloudArchitectureTest.kt`: só arquivos em `core/cloud/` importam `com.google.firebase` ou `androidx.credentials`; nenhum `kind` de diário ou medicamento existe (contracts/cloud.md §3.5); nenhuma dependência de analytics, Crashlytics, mensagens ou anúncios no classpath de release (FR-341)
- [X] T025 Criar as rotas `Friends`, `Sharing`, `CloudBackup`, `Friend(uid)` (a conta fica como seção de Configurações, sem rota própria) em `A/navigation/Routes.kt` e os destinos vazios em `A/navigation/AppNavHost.kt` (contracts/ui-and-navigation.md, Rotas novas)

**Checkpoint**: domínio, banco v5, preferências e fakes prontos; app idêntico para quem não entra.

---

## Phase 3: User Story 1 — Entrar com a conta Google (Priority: P1) 🎯 MVP

**Goal**: entrar e sair com Google, escolher apelido, ver o código; nada muda para quem não entra.

**Independent Test**: quickstart.md §4 passos 1 e 2; testes com `FakeAccountGateway`.

- [X] T026 [US1] Criar `A/core/cloud/FirebaseAccountGateway.kt` (research.md §R1: Credential Manager com "Sign in with Google", token → `GoogleAuthProvider`, `Cancelled` sem mensagem, `Offline` com a frase de rede)
- [X] T027 [US1] Criar `A/core/cloud/FirestoreCloudStore.kt` com `ensureProfile` (transação que reserva `lookup/code:{C}` e cria `users/{uid}`, `profiles/{uid}`, `lookup/email:{h}`) e `setNickname` (contracts/cloud.md §2; data-model.md §3 `profiles.nickname`, `lookup`)
- [X] T028 [US1] Escrever em `FB/firestore.rules` as regras de `users`, `profiles` (leitura da dona por enquanto) e `lookup` (só `get`, cria só com o próprio `uid`)
- [X] T029 [US1] Criar `A/feature/account/AccountViewModel.kt` (estado sem conta / indisponível / conectada; entrar, salvar apelido, sair com `clearAccount()` sem apagar dados do aparelho)
- [X] T030 [P] [US1] Criar `A/feature/account/NicknameSheet.kt` (`SketchSheet` com campo preenchido por `Nickname.suggestFrom`) e `A/feature/account/AccountSection.kt` (contracts/ui-and-navigation.md, Configurações e Primeiro login)
- [X] T031 [US1] Inserir a seção "Conta e amizades" em `A/feature/settings/SettingsScreen.kt` (FR-301–FR-304); código com "Copiar" e "Compartilhar"
- [X] T032 [P] [US1] Testar em `AT/feature/account/AccountScreensTest.kt`: sem conta nada pede login (FR-300); entrar → apelido → código à mostra; cancelar volta sem mensagem; offline mostra a frase; sair mantém registros do aparelho; `HAS_ACCOUNT` falso mostra "Indisponível nesta versão do app."
- [X] T033 [P] [US1] Snapshots claro/escuro e fonte 200% da seção de conta e do `NicknameSheet` em `AT/feature/ScreensScreenshotTest.kt` e `AT/testing/ScreenCatalog.kt`

**Checkpoint**: US1 sozinha entrega login opcional sem efeito em quem não entra.

---

## Phase 4: User Story 2 — Pedido de amizade com a amiga (Priority: P1)

**Goal**: pedir, aceitar, recusar, desfazer, bloquear e desbloquear; cartão da amiga no Início.

**Independent Test**: quickstart.md §4 passos 3–5 e 14; testes com `FakeCloudStore`.

- [X] T034 [US2] Implementar em `A/core/cloud/FirestoreCloudStore.kt` `sendRequest`, `relations`, `accept`, `decline`, `unfriend`, `block`, `unblock` (contracts/cloud.md §2; pedidos cruzados viram amizade; recusa das regras vira `NotFound`)
- [X] T035 [US2] Escrever em `FB/firestore.rules` as regras de `requests`, `friendships`, `blocks` e a leitura de `profiles` por amigas e por quem tem pedido (contracts/cloud.md §2)
- [X] T036 [P] [US2] Criar `FB/test/rules.test.mjs` com os casos de pedidos, amizades e bloqueios (estranha não lê perfil, bloqueada não cria pedido, só membros apagam amizade, `lookup` sem `list`)
- [X] T037 [US2] Criar `A/feature/friends/FriendsViewModel.kt` usando `ContactQuery`, `FriendshipState` e as respostas de `RequestOutcome` (FR-310–FR-316)
- [X] T038 [US2] Criar `A/feature/friends/FriendsScreen.kt` (campo + enviar, pedidos recebidos e enviados, amizades com menu "Desfazer amizade"/"Bloquear" com confirmação, bloqueadas recolhidas) conforme contracts/ui-and-navigation.md, Amizades
- [X] T039 [US2] Marquinha "N pedidos" em `A/feature/account/AccountSection.kt` e cartão de amiga em `A/feature/home/HomeScreen.kt` via `A/feature/friends/FriendCard.kt` (FR-312, FR-317), só com apelido nesta fase
- [X] T040 [P] [US2] Testar em `AT/feature/friends/FriendsScreensTest.kt` os cenários da US2 e os edge cases: próprio código, pedido repetido, pedidos cruzados, código inexistente e bloqueio com a mesma frase (FR-311), desfazer, desbloquear sem voltar a amizade, cartão no Início só com amizade
- [X] T041 [P] [US2] Snapshots de `FriendsScreen` (vazia, com pedido, com amigas) e do Início com cartão de amiga

**Checkpoint**: US1 + US2 = MVP social.

---

## Phase 5: User Story 3 — O que a amiga vê (Priority: P2)

**Goal**: três interruptores desligados por padrão; tela da amiga com só o liberado; offline com
"Atualizado em".

**Independent Test**: quickstart.md §4 passos 6–10.

- [ ] T042 [P] [US3] Criar `D/social/SharedParts.kt` com `SharedMusic`, `SharedMedia`, `SharedPet` (contracts/domain-rules.md, seção SharedParts; data-model.md §3 `shares/{uid}/parts/music`, `media`, `pet`) e testar em `DT/social/SharedPartsTest.kt`: 50 recentes, top 10 por período, artista pelo primeiro nome, nunca observações nem capa da galeria, `nowPlaying` nulo depois de 5 min
- [ ] T043 [US3] Implementar `writePart`, `deletePart` e `friendParts` (cache quando offline, com `updatedAt`) em `A/core/cloud/FirestoreCloudStore.kt` e as regras de `shares` em `FB/firestore.rules` (leitura só com amizade, FR-336), com casos em `FB/test/rules.test.mjs`
- [ ] T044 [US3] Criar `A/core/cloud/ShareEngine.kt` (contracts/cloud.md §4: escreve ao ligar e quando os dados mudam, com os intervalos mínimos e "tocando agora" em até 1 min (FR-326); apaga ao desligar; espera internet sem perder o interruptor) e ligar em `A/di/AppContainer.kt`
- [ ] T045 [US3] Criar `A/feature/sharing/SharingScreen.kt` com os três `SketchCheckbox` e o texto fixo (FR-320; contracts/ui-and-navigation.md, O que minhas amizades veem)
- [ ] T046 [US3] Criar `A/feature/friends/FriendScreen.kt` (bichinho parado, música com menu e período só leitura, obras só leitura, vazio com a lua, "Atualizado em" offline; FR-321–FR-327) e completar `FriendCard.kt` com bichinho e "ouvindo …" quando liberados
- [ ] T047 [P] [US3] Testar em `AT/core/cloud/ShareEngineTest.kt`: conta nova não escreve parte nenhuma (SC-304); ligar música escreve `nowPlaying` ao trocar de faixa e limpa depois de 5 min; desligar apaga a parte (FR-324); observações nunca saem
- [ ] T048 [P] [US3] Testar em `AT/feature/friends/FriendScreenTest.kt` os cenários da US3 (só o liberado, nada sobre o desligado, "{apelido} ainda não compartilhou nada.", "Atualizado em" com o fake offline) e snapshots claro/escuro e fonte 200% de `SharingScreen` e `FriendScreen`

**Checkpoint**: amizade com conteúdo.

---

## Phase 6: User Story 4 — Guardar os dados na conta (Priority: P3)

**Goal**: sincronização opcional sem diário e medicamentos; apagar nuvem; excluir conta.

**Independent Test**: quickstart.md §4 passos 11–13, 15 e 16.

- [ ] T049 [US4] Criar `A/core/cloud/CloudRecords.kt` (entidade ↔ mapa por `kind`, data-model.md §3 "`data` de cada `kind`"; capa da galeria vira nula, miniaturas não sobem, FR-335; XP de fontes `DIARY*` e `MEDICATION*` sobe com a chave em SHA-256, sem o id do registro, FR-331) e testar ida e volta de cada `kind` em `AT/core/cloud/CloudRecordsTest.kt`
- [ ] T050 [US4] Implementar `putRecord`, `records`, `deleteAllData` e `deleteEverything` em `A/core/cloud/FirestoreCloudStore.kt`; regras de `users/{uid}/records` com lista fechada de `kind` (só a dona, FR-336) em `FB/firestore.rules` e casos em `FB/test/rules.test.mjs`
- [ ] T051 [US4] Criar `A/core/cloud/SyncEngine.kt` (contracts/cloud.md §3: primeira junção com `MergeRule` (FR-333), envio a cada mudança em `sync_ref` com fila offline (FR-332), ouvinte que aplica no Room, desligar, apagar) e ligar em `A/di/AppContainer.kt`
- [ ] T052 [US4] Criar `A/feature/sharing/CloudBackupScreen.kt` (`ConsentCard` com o que vai e o que nunca vai; ligado: estado, "Desligar", "Apagar meus dados da nuvem" com confirmação; FR-330–FR-334)
- [ ] T053 [US4] Implementar "Excluir minha conta" (FR-305; research.md §R9: `deleteEverything`, depois excluir o usuário do Auth, pedindo a conta de novo se necessário) e o aviso de mudanças pendentes ao sair (edge case) em `A/feature/account/AccountViewModel.kt` e `AccountSection.kt`
- [ ] T054 [P] [US4] Testar em `AT/core/cloud/SyncEngineTest.kt` com `FakeCloudStore`: primeira junção sem apagar nada, última alteração vence, exclusão propaga e não ressuscita, fila offline enviada ao voltar (SC-307), restauração de 5.000 registros em menos de 2 min no JVM (SC-306), nenhum registro de diário ou medicamento chega ao fake (SC-303)
- [ ] T055 [P] [US4] Testar em `AT/feature/sharing/CloudBackupScreenTest.kt` e `AT/feature/account/AccountScreensTest.kt`: ligar só depois de "Ligar"; apagar nuvem mantém conta, amizades e dados do aparelho (SC-308); excluir conta volta ao estado sem conta e mantém o aparelho; snapshots da tela

**Checkpoint**: as quatro histórias funcionando.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [ ] T056 Atualizar `YOUR_DATA_TEXT` em `A/feature/settings/SettingsScreen.kt` (FR-340) e o teste de Configurações
- [ ] T057 [P] Rodar a auditoria de acessibilidade e fonte 200% nas telas novas (FR-346) e corrigir o que aparecer
- [ ] T058 [P] Revisar `specs/004-conta-amizades/quickstart.md` com o que mudou na implementação
- [ ] T059 Rodar `./gradlew :domain:test :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug` e o build sem `google-services.json` (quickstart.md §2 e §3)
- [ ] T060 Com a autora: preparação do Firebase (quickstart.md §1), regras publicadas, testes das regras no emulador e roteiro de dois aparelhos (quickstart.md §4), com o APK enviado pelo App Distribution (FR-342)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Fase 1)**: sem dependências.
- **Foundational (Fase 2)**: depende da Fase 1 (T005/T006 para as interfaces e o container);
  bloqueia todas as histórias.
- **US1 (Fase 3)**: depende da Fase 2.
- **US2 (Fase 4)**: depende da US1 (precisa de perfil e código).
- **US3 (Fase 5)**: depende da US2 (só amigas leem as partes).
- **US4 (Fase 6)**: depende da US1 (conta) e da Fase 2 (`sync_ref`); independe de US2/US3, exceto
  T053, que apaga também pedidos, amizades e partes.
- **Polish (Fase 7)**: depois das histórias desejadas.

### Within Each User Story

- Regras do Firestore antes dos testes no emulador; `CloudStore` antes do ViewModel; ViewModel antes
  da tela; testes e snapshots fecham a história.

### Parallel Opportunities

- Fase 1: T001–T004 e T007 juntos.
- Fase 2: T008–T013 (domínio) em paralelo com T014–T016 (banco) e T019–T020 (preferências); T022 e
  T024 depois de T021.
- US4 pode andar em paralelo com US2/US3 depois da US1 (arquivos diferentes, exceto
  `FirestoreCloudStore.kt` e `firestore.rules`, que pedem uma pessoa de cada vez).

---

## Parallel Example: Phase 2

```text
T008 FriendCode   T009 Nickname   T010 ContactQuery + PairId   T011 FriendshipState   T012 MergeRule
T014 SyncRefEntity/Dao → T015 MIGRATION_4_5 → T016 Migration4To5Test
T019 chaves de conta → T020 AccountSettingsTest
```

## Parallel Example: User Story 3

```text
T042 SharedParts (domínio) ─┐
T045 SharingScreen          ├→ T044 ShareEngine → T046 FriendScreen → T047/T048 testes
T043 partes + regras ───────┘
```

---

## Implementation Strategy

### MVP First (US1 + US2)

1. Fases 1 e 2.
2. US1: login, apelido, código.
3. US2: pedido, aceite, bloqueio, cartão no Início.
4. **Parar e validar** com os dois aparelhos (quickstart.md §4, passos 1–5 e 14) e enviar pelo App
   Distribution.

### Incremental Delivery

1. MVP social → US3 (o que a amiga vê) → US4 (guardar dados) → Polish.
2. Cada fase termina com os testes verdes e um APK com versão nova em Downloads.

### Notes

- Contas, chaves, `google-services.json`, publicação das regras e uploads são feitos pela autora.
- Nunca commitar `google-services.json`, `local.properties`, `.claude/` ou o scaffolding de
  `.specify/` (exceto a constituição).
- A emenda da constituição para as cores por tela e a névoa de fundo é separada desta spec e deve
  vir antes do commit dessas mudanças.
