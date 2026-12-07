# Implementation Plan: Diário Jaque — aplicativo completo (RF01 a RF30)

**Branch**: `001-diario-jaque-app` | **Date**: 2026-12-06 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-diario-jaque-app/spec.md`

## Summary

Construir o Diário Jaque como um APK Android nativo, 100% offline (exceto o carregamento opcional
de capas por link), cobrindo RF01–RF30: tela inicial com resumo do dia, medicamentos, água,
refeições, catálogo audiovisual, diário com calendário, e a Casinha com bichinho virtual, XP,
coleção, guarda-roupa e decoração.

Abordagem: Kotlin + Jetpack Compose usando apenas `foundation`/`ui`/`animation` (sem
componentes visuais do Material), com um design system próprio (`SketchbookTheme`) que
reproduz exatamente os tokens da constituição; Room + Flow para dados; DataStore para
preferências; regras de gamificação, agenda de medicamentos e filtros em um módulo Kotlin puro
(`:domain`), testável sem Android; Coil 3 apenas para capas; AlarmManager para lembretes.
Detalhes e alternativas em [research.md](research.md).

## Technical Context

**Language/Version**: Kotlin 2.x (≥ 2.0, com o plugin Compose Compiler), JDK toolchain 17
(o ambiente local tem JDK 21, compatível)

**Primary Dependencies**: Jetpack Compose (BOM estável: `ui`, `foundation`, `animation`,
`ui-tooling-preview`; sem `material`/`material3`), Navigation Compose (rotas tipadas com
kotlinx.serialization), Lifecycle/ViewModel Compose, Room (KSP) + Kotlin Coroutines/Flow,
DataStore Preferences, Coil 3 (`coil-compose` + `coil-network-okhttp`), AndroidX Core/Activity

**Storage**: Room/SQLite (`diario_jaque.db`, esquema exportado em `app/schemas/`); DataStore
Preferences (`settings`); arquivos privados em `filesDir/covers/`; cache de disco do Coil em
`cacheDir/image_cache/`

**Testing**: JUnit 5 em `:domain`; JUnit 4 + Robolectric + Compose UI Test + Roborazzi
(capturas de tela) em testes locais de `:app`; AndroidX Test/Room `MigrationTestHelper` em
testes instrumentados; `lint-tests` para as regras de lint próprias

**Target Platform**: Android 8.0+ — `minSdk 26`, `compileSdk 37.2`, `targetSdk 35`; smartphones
em retrato. O `compileSdk` subiu de 35 para 37.2 porque as versões estáveis atuais de Core,
Activity, Lifecycle e Compose exigem; o comportamento continua definido pelo `targetSdk 35`
(ADR 0001)

**Project Type**: mobile-app (Android nativo, multi-módulo Gradle: `:app`, `:domain`,
`:lint-rules`)

**Performance Goals**: 60 fps em listas e animações; abertura a frio < 1,5 s em aparelho
intermediário; busca no catálogo reflete cada caractere em < 0,5 s com 500 obras (SC-005);
calendário e filtro por dia em < 1 s com 2 anos de registros (SC-006)

**Constraints**: offline-first (única rede: capa por link, FR-035a); zero `#000`/`#FFF`;
contraste de texto ≥ 4,5:1 nos dois temas; alvos ≥ 48 × 48 dp; redução de movimento;
sem backup na nuvem (FR-000f); dados nunca saem do aparelho; release minificado com R8;
`targetSdk 35` obriga layout edge-to-edge

**Scale/Scope**: 1 pessoa por aparelho; 8 histórias de usuário, ~75 requisitos funcionais;
~14 telas/folhas; 10 bichinhos, 12 roupas, 12 itens de decoração; volume esperado: milhares de
registros por ano

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constituição v1.1.0. Situação pré-pesquisa e pós-design (Fase 1):

| Princípio | Como o plano atende | Pré | Pós |
|---|---|---|---|
| I. Requisitos | Todo pacote/tarefa referencia FR/RF; tabela de rastreabilidade da spec é a base das tarefas | ✅ | ✅ |
| II. Arquitetura modular | UI (`feature/*`), dados (`core/database`, `core/data`), regras puras (`:domain`) e design system (`core/theme`) separados; ViewModels não acessam DAOs; gamificação em `:domain` sem Android | ✅ | ✅ |
| III. Offline-first | Room/DataStore locais; fontes em `res/font`; ilustrações como VectorDrawable; única rede = capa por link com fallback | ✅ | ✅ |
| IV. Integridade | Transações Room para "ação + XP"; esquema exportado e `MigrationTestHelper`; sem `fallbackToDestructiveMigration`; exclusão com desfazer (exclusão adiada) | ✅ | ✅ |
| V. Privacidade | Sem analytics; `dataExtractionRules` bloqueia backup na nuvem; permissões só `INTERNET`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`; Photo Picker sem permissão de armazenamento | ✅ | ✅ |
| VI. Acessibilidade | Tokens com pares de contraste testados; `Modifier.minimumTouchTarget(48.dp)`; semântica TalkBack; `LocalReducedMotion`; estados com forma + texto | ✅ | ✅ |
| VII. Identidade visual | `SketchbookTheme` com 5 princípios; grão de papel em todo fundo; vinheta em capas | ✅ | ✅ |
| VIII. Tokens | Tokens só em `core/theme`; lint próprio falha com cores/fontes/dp literais fora dele e com imports de Material | ✅ | ✅ |
| IX. Testes | Testes de domínio, DAO, repositório, migração, UI, captura de tela, contraste e lint (ver quickstart) | ✅ | ✅ |
| X. Medicamentos | Aviso fixo (FR-016); nenhum cálculo/sugestão; XP só para doses de hoje cadastradas | ✅ | ✅ |
| XI. Gamificação responsável | Decaimento com piso 50; XP nunca removido; sem confete/bounce; mensagens revisadas | ✅ | ✅ |
| XII. Incremental com dados reais | Fatias por história (US1→US8); sem dados fictícios fora de testes e `@Preview`; seed apenas do catálogo real (bichinhos/itens) | ✅ | ✅ |
| XIII. Documentação | ADRs em `docs/adr/` (ver research.md §ADRs) | ✅ | ✅ |
| XIV. APK | `./gradlew assembleRelease` gera APK assinado e instalável (quickstart) | ✅ | ✅ |
| XV. Anti-genérico | Sem Roboto/Material; avaliação com luas (não estrelas); sem gradientes roxos | ✅ | ✅ |

**Ajustes ao pedido do plano para manter conformidade** (não são violações, mas mudam o que foi
pedido):

1. **Avaliação "1 a 5 estrelas em lápis"** → usa **luas crescentes**, conforme FR-037 e o
   Princípio XV (decisão registrada na spec em 2026-12-05).
2. **`SelfCareRepository` único** → mantido apenas como **coordenador de progresso** (XP e
   desbloqueios); cada módulo tem seu próprio repositório, e as regras ficam em `:domain`. Um
   repositório único para todos os dados violaria o Princípio II (classes grandes demais).
3. **Fontes**: os arquivos estáticos pedidos (`*_medium.ttf` etc.) não são distribuídos
   prontos pelo Google Fonts (só variáveis); serão gerados a partir das fontes variáveis OFL
   (research.md §R3). Nomes de arquivo mantidos.
4. **Onboarding**: a spec não tem telas de onboarding; o sinal no DataStore serve só para
   marcar que o catálogo inicial foi semeado (Princípio I).

Gate: **PASS** (exceções justificadas em Complexity Tracking).

## Project Structure

### Documentation (this feature)

```text
specs/001-diario-jaque-app/
├── plan.md              # Este arquivo
├── research.md          # Fase 0: decisões técnicas e ADRs
├── data-model.md        # Fase 1: entidades Room, DataStore, catálogo estático
├── quickstart.md        # Fase 1: como compilar, testar e validar
├── contracts/
│   ├── navigation.md    # Rotas, argumentos, deep link da notificação
│   ├── domain-rules.md  # Funções puras de XP, níveis, decaimento, agenda, filtros
│   ├── repositories.md  # Interfaces de repositório e garantias transacionais
│   └── design-system.md # Tokens e API pública dos componentes do SketchbookTheme
├── checklists/
│   └── requirements.md
└── tasks.md             # Fase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts
gradle/libs.versions.toml           # catálogo de versões (versões estáveis fixadas)
gradle/wrapper/
keystore.properties.example         # modelo; keystore.properties real fica fora do git

domain/                             # :domain — Kotlin/JVM puro, sem Android
└── src/
    ├── main/kotlin/com/diariojaque/domain/
    │   ├── gamification/           # XpPolicy, XpSource, LevelCalculator, UnlockCatalog,
    │   │                           # PetDecay, CareAction, RewardDecision
    │   ├── medication/             # MedicationSchedule (frequência, vigência, doses do dia)
    │   ├── water/                  # WaterRules (clamp 0..10000, meta 250..10000, %)
    │   ├── diary/                  # DiaryFilter, effectiveDate, completion
    │   ├── media/                  # MediaFilter, TextNormalizer (sem acentos/caixa)
    │   └── time/                   # DateFormats pt-BR, DayBoundary
    └── test/kotlin/...             # JUnit 5

app/                                # :app — Android
├── schemas/                        # esquemas Room exportados (versionados no git)
├── proguard-rules.pro
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── res/font/               # cormorant_garamond_medium(.ttf|_italic), nunito_sans_*,
    │   │                           # caveat_regular
    │   ├── res/drawable/           # ilustrações VectorDrawable (bichinhos, roupas, decoração,
    │   │                           # cenas vazias, ícones 1,5 dp), grão de papel (tile)
    │   ├── res/xml/                # data_extraction_rules, backup_rules,
    │   │                           # network_security_config
    │   └── java/com/diariojaque/
    │       ├── DiarioJaqueApp.kt   # Application + AppContainer (DI manual)
    │       ├── MainActivity.kt
    │       ├── navigation/         # AppNavHost, rotas, barra inferior
    │       ├── core/
    │       │   ├── theme/          # SketchbookTheme, PaperPalette, tipografia, formas,
    │       │   │                   # movimento, grão, PencilPath, componentes
    │       │   ├── database/       # AppDatabase, entities, daos, converters
    │       │   ├── datastore/      # SettingsRepository
    │       │   ├── data/           # repositórios por módulo + SelfCareRepository
    │       │   ├── notifications/  # ReminderScheduler, receivers, canal
    │       │   ├── media/          # CoverStorage, ImageLoaderFactory
    │       │   └── time/           # TodayProvider (Flow de data, virada da meia-noite)
    │       └── feature/
    │           ├── home/
    │           ├── wellness/medication/ wellness/water/ wellness/meals/
    │           ├── media/
    │           ├── diary/
    │           ├── house/
    │           └── settings/
    ├── test/                       # Robolectric: DAO, repositórios, UI, Roborazzi, contraste
    └── androidTest/                # migrações, alarmes, reabertura do app, ponta a ponta

lint-rules/                         # :lint-rules — regras de lint do design system
└── src/{main,test}/

docs/adr/                           # ADRs (Princípio XIII)
```

**Structure Decision**: três módulos Gradle. `:app` concentra UI e dados com os pacotes pedidos
(`core/theme`, `core/database`, `feature/*`); `:domain` isola as regras puras (XP, desbloqueios,
decaimento, agenda de medicamentos, filtros), garantindo pelo compilador que não dependem de
Android nem de UI (Princípio II) e permitindo testes rápidos (Princípio IX); `:lint-rules`
implementa a verificação estática exigida pelo Princípio IX.

## Fases de implementação (fatias incrementais — Princípio XII)

| Fatia | Conteúdo | Histórias | Pronto quando |
|---|---|---|---|
| 0. Fundação | Gradle, catálogo de versões, `SketchbookTheme` + tokens + testes de contraste, lint, fontes, navegação com 4 áreas, Configurações (tema), DB v1 vazio, backup rules | US1 (estrutura) | APK abre offline, troca de tema e áreas, lint e testes verdes |
| 1. Água | WaterRules, WaterRepository, tela de água, atalho +200 ml | US3 | Cenários US3 passam; dados sobrevivem a reabrir |
| 2. Medicamentos | Agenda, doses, histórico, aviso fixo | US2 | Cenários US2 passam |
| 3. Progresso | `:domain` gamification, XpGrant, SelfCareRepository, Casinha (indicadores, ações, coleção), cartão do bichinho na Início, ligação XP de água e doses | US5 | Cenários US5 passam |
| 4. Diário | Notas, lembretes, listas, cadernos, filtros, calendário, notificações | US4 | Cenários US4 passam, inclusive notificação offline |
| 5. Refeições | Registro, tipos, histórico, XP | US6 | Cenários US6 passam |
| 6. Catálogo | Obras, capas (galeria/link), luas, favorito, busca e filtros | US7 | Cenários US7 passam |
| 7. Guarda-roupa e decoração | Itens, vestir, posicionar | US8 | Cenários US8 passam |
| 8. Acabamento | Resumo completo da Início, revisão de acessibilidade, R8, APK release | todas | Todos os portões da constituição |

## Divergências registradas na implementação

| Item | Plano original | Implementado | Registro |
|---|---|---|---|
| `compileSdk` | 35 | 37.2 (bibliotecas estáveis atuais exigem) | ADR 0001 |
| Teste de fumaça do R8 | APK de release | tipo de build `smoke` = release + chave de debug + sufixo `.smoke`, só local | research.md §R17 |
| Testes instrumentados | AndroidX Test | + Test Orchestrator com `clearPackageData` | research.md §R16 |
| Favorito | coral fixo no estado ativo | coral só durante o traço de 600 ms; estado pela forma | docs/design-review.md |
| Casinha inicial | itens guardados | 4 itens iniciais já posicionados na primeira abertura | `CatalogSeeder` |
| SC-009 | contagem manual | `SketchScreen` expõe itens visíveis; auditoria automática | `AccessibilityAuditTest` |

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Permissão `INTERNET` e Coil com rede (Princípios III e V) | FR-035a exige capas por link HTTP/HTTPS | Remover links contraria RF15; a rede é usada só para baixar a imagem que a pessoa informou, sem enviar dados pessoais |
| Tráfego HTTP sem TLS permitido (`cleartextTrafficPermitted`) | FR-035a aceita links `http://` | Restringir a HTTPS quebraria links válidos informados pela pessoa; o tráfego é só leitura de imagem pública, sem dados pessoais |
| Terceiro módulo Gradle (`:lint-rules`) | Princípio IX exige verificação estática de tokens | Regras genéricas do detekt não distinguem o pacote do design system nem chamadas `Color(0x…)` |
| Exclusão adiada (`deletedAt` + limpeza) em vez de `DELETE` imediato | FR-000c exige desfazer por ≥ 5 s, inclusive para capas em arquivo | Guardar a linha só na memória perde o desfazer se o app for fechado durante a janela |
