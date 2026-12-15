# Implementation Plan: Conta Google, sincronização e amizades

**Branch**: `004-conta-amizades` (trabalho no `master`, como nas specs anteriores) | **Date**: 2026-12-10 |
**Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/004-conta-amizades/spec.md`

## Summary

Conta opcional com Google (Credential Manager + Firebase Auth) para duas pessoas: amizade por
código ou e-mail exato com pedido e aceite, bloqueio e desfazer; três partes que a dona libera para
as amizades (música, séries e filmes, bichinho), montadas no aparelho e publicadas como documentos
no Firestore; e sincronização opcional dos dados (menos diário e medicamentos) para trocar de
celular. O Room continua sendo a fonte da verdade; uma tabela nova `sync_ref` (banco 4 → 5) dá
identidade estável aos registros e guarda exclusões. Todo o acesso à nuvem passa por duas
interfaces (`AccountGateway`, `CloudStore`), com fakes nos testes; as regras do Firestore são a
única barreira de acesso (sem Cloud Functions). Sem `google-services.json` o app compila e a conta
fica "Indisponível".

## Technical Context

**Language/Version**: Kotlin 2.5.0, JDK toolchain 17 (sem mudança)

**Primary Dependencies**: as da 003 + Firebase BoM (`firebase-auth`, `firebase-firestore`),
`androidx.credentials` + `credentials-play-services-auth`, `com.google.android.libraries.identity.googleid`,
plugin `com.google.gms.google-services` aplicado só com o arquivo presente. Versões fixadas na
tarefa de setup (estáveis mais recentes). Nenhum analytics, Crashlytics ou mensagens (FR-341).

**Storage**: Room `diario_jaque.db` 4 → 5 (`MIGRATION_4_5`, tabela `sync_ref`, esquema `5.json`);
DataStore ganha as chaves de conta, `sync_on`, `sync_merged_once`, `share_*`; Firestore
`southamerica-east1` (layout em [contracts/cloud.md](contracts/cloud.md))

**Testing**: JUnit 5 em `:domain`; JUnit 4 + Robolectric + Compose UI Test + Roborazzi em `:app`
com `FakeAccountGateway` e `FakeCloudStore`; `MigrationTestHelper` para 4 → 5; regras do Firestore
com o emulador em `firebase/test/` (manual, [quickstart](quickstart.md) §2)

**Target Platform**: Android 8.0+ (`minSdk 26`, `targetSdk 35`), retrato; login precisa do Google
Play Services

**Project Type**: mobile-app (`:app`, `:domain`, `:lint-rules`) + pasta `firebase/` só com regras e
testes delas

**Performance Goals**: login ≤ 30 s (SC-301); "tocando agora" na amiga ≤ 1 min (SC-305);
restaurar 5.000 registros ≤ 2 min (SC-306); fila offline enviada ≤ 1 min depois da internet
voltar (SC-307)

**Constraints**: zero tráfego sem conta; diário e medicamentos nunca na nuvem (SC-303); tudo
escondido até a dona liberar (SC-304); sem servidor próprio nem Cloud Functions; plano gratuito;
arquivo de configuração e chaves fora do repositório

**Scale/Scope**: 2 pessoas; 4 histórias, 36 requisitos (FR-300..346), 9 critérios (SC-300..308);
telas novas: Conta (seção), Amizades, O que minhas amizades veem, Guardar meus dados, Tela da
amiga, cartão no Início; alteradas: Configurações, Início, todos os repositórios sincronizáveis
(sem mudança: `sync_ref` é mantida por triggers do SQLite)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constituição v1.7.0 (2026-12-09).

| Princípio | Como o plano atende | Pré | Pós |
|---|---|---|---|
| I. Requisitos | Contratos e tarefas citam FR-300..346 e SC-300..308 | ✅ | ✅ |
| II. Modular | Regras puras em `:domain` (`FriendCode`, `Nickname`, `ContactQuery`, `PairId`, `MergeRule`, partes compartilhadas); Firebase só em `core/cloud` atrás de interfaces; UI não chama SDK | ✅ | ✅ |
| III. Offline | Conta nunca exigida (FR-300); Room segue fonte da verdade; fila offline do SDK; tela da amiga com cache e "Atualizado em" | ✅ | ✅ |
| IV. Integridade | `MIGRATION_4_5` só aditiva e testada; junção por última alteração sem apagar nada; exclusões viram tombstone; sair nunca apaga dados do aparelho | ✅ | ✅ |
| V. Privacidade | Login opcional; sincronização e cada parte compartilhada só depois de ligar, com explicação do que vai; diário e medicamentos sem `kind` (impossível sair) e teste de arquitetura; e-mail só como hash na busca; regras só da dona; apagar nuvem e excluir conta | ✅ | ✅ |
| VI. Acessibilidade | Telas novas com 48 dp, rótulos, estados em texto; fonte 200% e auditoria | ✅ | ✅ |
| VII. Identidade | Telas no sistema de design; tela da amiga com o desenho da lua no vazio; bichinho como no Início | ✅ | ✅ |
| VIII. Tokens | Reaproveita `SketchScreen`, `ConsentCard`, `SketchCheckbox`, `SketchSheet`, `ListenRow`, `RankRow`; componentes novos (cartão de amiga, linha de pedido) entram em `core/theme/components` | ✅ | ✅ |
| IX. Testes | Domínio, migração, `SyncEngine`/`ShareEngine` com fakes, ViewModels, telas, snapshots, regras no emulador | ✅ | ✅ |
| X. Medicamentos | Medicamentos nunca saem do aparelho (FR-331); nada mais muda | ✅ | ✅ |
| XI. Gamificação | Amizade não dá XP nem cria comparação ou ranking entre amigas | ✅ | ✅ |
| XII. Incremental | US1 → US2 → US3 → US4; cada uma testável sozinha; nenhum dado fictício no APK | ✅ | ✅ |
| XIII. Documentação | ADR 0014 (conta e amizades sem servidor) e 0015 (banco 5, `sync_ref`); FR-000f da 001 revisado; `art/README.md` atualizado (FR-344, FR-345) | ✅ | ✅ |
| XIV. APK | Envio particular só às duas pelo App Distribution (exceção da v1.7.0); build compila sem o arquivo; chave de depuração mantida (research §R11) | ✅ | ✅ |
| XV. Anti-genérico | Sem avatares redondos coloridos, badges ou feed social; marquinha de pedidos em texto ("N pedidos") | ✅ | ✅ |
| XVI. Tamagotchi | Bichinho da amiga só leitura, parado, sem cuidar | ✅ | ✅ |

**Pontos de atenção** (não são violações):

1. **"Rede"** na constituição permite Firebase Auth e Firestore para conta, sincronização e
   amizades; o Credential Manager usa o Google Play Services só para escolher a conta. App
   Distribution é canal de entrega, não roda dentro do app.
2. **Cores por tela e névoa de fundo** (revisões de 2026-12-09/10) ainda não estão na constituição
   (15 tokens fixos e coral só em detalhes). Não fazem parte desta spec, mas a emenda pendente deve
   ser feita antes do commit dessas mudanças.
3. **Lista de partes compartilhadas**: a constituição cita "álbuns"; desde a revisão da spec 003 os
   álbuns não têm tela, então ficam fora dos interruptores (subconjunto permitido).

## Project Structure

### Documentation (this feature)

```text
specs/004-conta-amizades/
├── plan.md              # este arquivo
├── research.md          # Fase 0
├── data-model.md        # Fase 1
├── quickstart.md        # Fase 1
├── contracts/
│   ├── cloud.md         # interfaces, layout do Firestore, regras, sincronização
│   ├── ui-and-navigation.md
│   └── domain-rules.md
├── checklists/requirements.md
└── tasks.md             # Fase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
domain/src/main/kotlin/com/diariojaque/domain/social/
├── FriendCode.kt  Nickname.kt  ContactQuery.kt  PairId.kt  FriendshipState.kt
└── SharedParts.kt                      # SharedMusic, SharedMedia, SharedPet
domain/src/main/kotlin/com/diariojaque/domain/sync/MergeRule.kt

app/src/main/java/com/diariojaque/
├── core/cloud/
│   ├── AccountGateway.kt  FirebaseAccountGateway.kt     # Credential Manager + Auth
│   ├── CloudStore.kt      FirestoreCloudStore.kt        # perfis, amizades, partes, registros
│   ├── SyncEngine.kt                                    # junção + ouvintes (core/database/SyncTriggers.kt mantém sync_ref)
│   ├── ShareEngine.kt                                   # monta e publica as partes
│   └── CloudRecords.kt                                  # entidade ↔ mapa por kind
├── core/database/entity/SyncRefEntity.kt, dao/SyncRefDao.kt, Migrations.kt (4→5)
├── core/datastore/SettingsRepository.kt                 # chaves novas
├── feature/account/   AccountSection.kt  NicknameSheet.kt  AccountViewModel.kt
├── feature/friends/   FriendsScreen.kt  FriendScreen.kt  FriendCard.kt  FriendsViewModel.kt
├── feature/sharing/   SharingScreen.kt  CloudBackupScreen.kt
├── feature/home/HomeScreen.kt, feature/settings/SettingsScreen.kt   # alterados
└── navigation/Routes.kt, AppNavHost.kt                  # rotas novas

app/src/test/java/com/diariojaque/testing/FakeAccountGateway.kt, FakeCloudStore.kt
app/schemas/com.diariojaque.core.database.AppDatabase/5.json

firebase/
├── firestore.rules
├── firebase.json
└── test/rules.test.mjs
```

**Structure Decision**: mesma organização das specs anteriores (`:domain` puro, `:app` com
`core/` e `feature/`). O Firebase fica isolado em `core/cloud`, o único pacote que importa o SDK
(conferido por teste de arquitetura, como o `AppearanceAuditTest`). A pasta `firebase/` guarda só
regras e os testes delas, sem segredos.

## Complexity Tracking

Sem violações da constituição a justificar.
