---

description: "Lista de tarefas do Diário Jaque (RF01–RF30)"
---

# Tasks: Diário Jaque — aplicativo completo (RF01 a RF30)

**Input**: Design documents from `/specs/001-diario-jaque-app/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: obrigatórios pelo Princípio IX da constituição. Cada fase traz os testes do código
que ela cria (uma funcionalidade só está pronta com seus testes verdes); a Fase 6 consolida a
verificação ponta a ponta, a auditoria de acessibilidade e o APK assinado.

**Organization**: as seis fases sequenciais pedidas. Nas Fases 3 a 5, as tarefas são agrupadas
por história de usuário da spec, para que cada uma seja testável de forma independente.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência pendente)
- **[Story]**: história da spec (US1…US8)
- Restrições de campos são citadas como `data-model.md` + `Entidade.campo`, sem repetir a regra

## Path Conventions

- `A/` = `app/src/main/java/com/diariojaque/`
- `AR/` = `app/src/main/res/`
- `AT/` = `app/src/test/java/com/diariojaque/` (Robolectric/JVM)
- `AIT/` = `app/src/androidTest/java/com/diariojaque/` (instrumentado)
- `D/` = `domain/src/main/kotlin/com/diariojaque/domain/`
- `DT/` = `domain/src/test/kotlin/com/diariojaque/domain/`

---

## Phase 1: Fundação e Design System

**Purpose**: projeto Gradle compilável, design system `SketchbookTheme` completo, verificação
estática de tokens, ícones e ilustrações-base em grafite.

### Projeto e build

- [X] T001 Create `settings.gradle.kts` including `:app`, `:domain`, `:lint-rules` and generate the Gradle Wrapper (`gradlew`, `gradle/wrapper/gradle-wrapper.properties`) with a fixed stable Gradle version
- [X] T002 Create `gradle/libs.versions.toml` with fixed stable versions for AGP, Kotlin 2.x, Compose BOM, Navigation Compose, Lifecycle, Room, KSP, DataStore, Coil 3 (`coil-compose`, `coil-network-okhttp`), kotlinx.serialization, Coroutines, JUnit 5, JUnit 4, Robolectric, Roborazzi, AndroidX Test, Lint API (research.md §R1); no `material`/`material3`/`material-icons` entries
- [X] T003 Create root `build.gradle.kts` declaring plugins with `apply false` and `.gitignore` entries for `build/`, `local.properties`, `keystore.properties`, `*.jks`
- [X] T004 [P] Create `domain/build.gradle.kts` (Kotlin/JVM, toolchain 17, JUnit 5) with no Android dependency
- [X] T005 Create `app/build.gradle.kts`: namespace/applicationId `com.diariojaque`, compileSdk 35, minSdk 26, targetSdk 35, Compose (ui/foundation/animation only), KSP + Room schema export to `app/schemas`, `implementation(project(":domain"))`, `lintChecks(project(":lint-rules"))`, `lint { warningsAsErrors = true; abortOnError = true }`, release `isMinifyEnabled = true`, `isShrinkResources = true`, signing from `keystore.properties` failing with a clear message when absent (research.md §R17)
- [X] T006 [P] Create `keystore.properties.example` and `app/proguard-rules.pro` keeping `@Serializable` navigation routes and enums persisted by name (research.md §R17)
- [X] T007 [P] Create `lint-rules/build.gradle.kts` (Kotlin/JVM, `lint-api`, `lint-checks`, `lint-tests`) and `lint-rules/src/main/kotlin/com/diariojaque/lint/DiarioJaqueIssueRegistry.kt`
- [X] T008 Create `app/src/main/AndroidManifest.xml` with `DiarioJaqueApp`, `MainActivity`, permissions `INTERNET`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `allowBackup="true"`, `dataExtractionRules`, `fullBackupContent`, `networkSecurityConfig`, deep link `diariojaque://diary/entry/{id}`
- [X] T009 [P] Create `AR/xml/data_extraction_rules.xml` (cloud-backup excludes all; device-transfer includes database, datastore, `files/covers`) and `AR/xml/backup_rules.xml` (`requireFlags="deviceToDeviceTransfer"`) per research.md §R10 (FR-000f)
- [X] T010 [P] Create `AR/xml/network_security_config.xml` permitting cleartext for cover images (plan.md Complexity Tracking, FR-035a)
- [X] T011 [P] Write ADRs `docs/adr/0001-toolchain.md`, `0002-ui-sem-material.md`, `0003-persistencia.md`, `0004-dominio-puro.md`, `0005-lembretes-alarmmanager.md`, `0006-capas.md`, `0007-backup.md`, `0008-release-r8-assinatura.md` from research.md (Princípio XIII)

### Fontes e tokens

- [X] T012 [P] Create `tools/fonts/make_static_fonts.sh` (fonttools `varLib.instancer`) and generate `AR/font/cormorant_garamond_medium.ttf`, `cormorant_garamond_medium_italic.ttf`, `nunito_sans_regular.ttf`, `nunito_sans_semibold.ttf`, `caveat_regular.ttf` plus `app/src/main/assets/licenses/OFL.txt` (research.md §R3)
- [X] T013 [P] Create `A/core/theme/ColorTokens.kt` with the 15 exact hex tokens of the constitution's Sistema de Design (no `#000000`/`#FFFFFF`)
- [X] T014 Create `A/core/theme/PaperPalette.kt` with `LightPaperPalette` and `DarkPaperPalette` (fundo charcoal, superfícies moss, texto moonlight; sem coral como texto no escuro) per contracts/design-system.md (FR-009a)
- [X] T015 [P] Create `A/core/theme/SketchFonts.kt` and `A/core/theme/SketchTypography.kt` with the 13/16/20/25/31/39 sp scale, weights and line heights of the constitution
- [X] T016 [P] Create `A/core/theme/SketchShapes.kt` (card 16 dp, field 12 dp, irregular button 10 dp) and `A/core/theme/SketchSpacing.kt` (grade 8 dp, margens 24 dp, seções 32–48 dp)
- [X] T017 [P] Create `A/core/theme/PencilPath.kt` generating deterministic jittered outlines from a stable seed, amplitude 0,6–1,0 dp (research.md §R12)
- [X] T018 [P] Create `A/core/theme/ReducedMotion.kt` exposing `LocalReducedMotion` from `Settings.Global.ANIMATOR_DURATION_SCALE` with a content observer (research.md §R11)
- [X] T019 Create `A/core/theme/SketchMotion.kt` (screenEnter 450 ms ease-out with fade + 8 dp + blur on API 31+, press 250 ms, reveal 600 ms, loadingCycle 1600 ms, tabCrossfade 300 ms; `snap()` when reduced motion) depending on T018
- [X] T020 [P] Add `AR/drawable-nodpi/paper_grain.webp` (256×256 grayscale noise) and `A/core/theme/PaperGrain.kt` with `Modifier.paperGrainTexture(alpha = 0.04f)` enforcing 0.03–0.05 (research.md §R13)
- [X] T021 Create `A/core/theme/SketchbookTheme.kt` providing palette, typography, shapes, spacing, motion and reduced-motion `CompositionLocal`s for `ThemeMode` LIGHT/DARK/SYSTEM
- [X] T022 Create `A/core/theme/MoonlightHaloIndication.kt` (`IndicationNodeFactory`, halo moonlight 250 ms ease-in-out) replacing ripple

### Componentes

- [X] T023 [P] Create `A/core/theme/components/PaperSurface.kt` and `A/core/theme/components/PencilStrokeCard.kt` (raio 16 dp, sombra 0/8/24 dp charcoal 10%, borda 1 dp, traço de lápis no destaque)
- [X] T024 [P] Create `A/core/theme/components/IrregularMossButton.kt` and `A/core/theme/components/QuietTextButton.kt` (alvo ≥ 48 dp, halo moonlight)
- [X] T025 [P] Create `A/core/theme/components/SketchTextField.kt`, `SketchTimeField.kt`, `SketchDateField.kt` (sem Material; limite moss-2 ≥ 3:1; erro com texto + ícone; valor anunciado ao TalkBack)
- [X] T026 [P] Create `A/core/theme/components/SketchCheckbox.kt` and `A/core/theme/components/FilterTag.kt` (estado por forma + texto, nunca pílula)
- [X] T027 [P] Create `A/core/theme/components/SketchBottomBar.kt` (4 destinos com ícone + rótulo, seleção por traço e peso)
- [X] T028 [P] Create `A/core/theme/components/SketchSheet.kt` (folha modal sobre `Dialog` + `AnchoredDraggable`), `A/core/theme/components/SketchCalendarSheet.kt` (grade mensal, navegação de mês, ponto blush + descrição acessível nos dias marcados, callback de toque no dia; recebe `markedDays` e não acessa dados) and `A/core/theme/components/UndoBar.kt` (desfazer ≥ 5 s) per contracts/design-system.md
- [X] T029 [P] Create `A/core/theme/components/SoftMeter.kt` (0–100 com número em texto) and `A/core/theme/components/WatercolorFill.kt` (preenchimento em aquarela suave, cheio acima de 100%)
- [X] T030 [P] Create `A/core/theme/components/VignetteImage.kt` (máscara radial `BlendMode.DstIn` em camada offscreen aplicada também ao fallback)
- [X] T031 [P] Create `A/core/theme/components/PencilCircleReveal.kt` (600 ms uma vez, traço circular e preenchimento coral com contorno coral-deep; sem animação com redução de movimento)
- [X] T032 [P] Create `A/core/theme/components/MoonRating.kt` (5 luas vazadas/preenchidas, tocar no valor atual limpa, semântica "avaliação N de 5") (FR-037)
- [X] T033 [P] Create `A/core/theme/components/NightEmptyState.kt` (fundo charcoal, ilustração moonlight, frase Caveat 20 sp)
- [X] T034 [P] Create stroke icons `AR/drawable/ic_home.xml`, `ic_series.xml`, `ic_diary.xml`, `ic_house.xml`, `ic_settings.xml`, `ic_calendar.xml`, `ic_plus.xml`, `ic_minus.xml`, `ic_water.xml`, `ic_pill.xml`, `ic_meal.xml`, `ic_moon.xml`, `ic_moon_filled.xml`, `ic_heart.xml`, `ic_heart_filled.xml`, `ic_edit.xml`, `ic_delete.xml`, `ic_back.xml`, `ic_check.xml` (traço 1,5 dp, terminais redondos, sem preenchimento exceto ativo) and `A/core/theme/components/SketchIcon.kt`

### Ilustrações-base em grafite

- [X] T035 [P] Create `art/README.md` (pipeline SVG → VectorDrawable, checklist de revisão contra o Sistema de Design, âncoras `head`/`neck`/`body`) per research.md §R14
- [X] T036 [P] Draw `art/pets/pet_1_musgo.svg` and convert to `AR/drawable/pet_1_musgo.xml` (grafite + no máximo uma mancha de cor) with anchors in `A/core/theme/illustration/PetAnchors.kt`
- [X] T037 [P] Draw empty-state night scenes `art/empty/*.svg` → `AR/drawable/empty_diary.xml`, `empty_media.xml`, `empty_meals.xml`, `empty_medications.xml`, `empty_water_history.xml`
- [X] T038 [P] Draw `art/covers/cover_fallback.svg` → `AR/drawable/cover_fallback.xml` (substituta em grafite, FR-035a)

### Verificação estática e testes do design system

- [X] T039 Implement `lint-rules/src/main/kotlin/com/diariojaque/lint/DesignTokenLiteralDetector.kt` (`Color(0x…)`, `Color.White/Black`, `FontFamily.Default`, literais `.dp`/`.sp` fora de `com.diariojaque.core.theme`)
- [X] T040 [P] Implement `lint-rules/src/main/kotlin/com/diariojaque/lint/MaterialImportDetector.kt` and `ForbiddenFontDetector.kt` (Roboto/Inter/Montserrat)
- [X] T041 Write `lint-rules/src/test/kotlin/com/diariojaque/lint/DetectorsTest.kt` covering allowed and forbidden cases of T039–T040
- [X] T042 [P] Write `AT/core/theme/ColorTokensTest.kt` (hex exatos; nenhum `#000000`/`#FFFFFF`) and `AT/core/theme/ContrastTest.kt` (todos os pares texto/fundo dos dois temas ≥ 4,5:1; ícones ≥ 3:1)
- [X] T043 [P] Write `AT/core/theme/PencilPathTest.kt` (mesmo seed → mesmo `Path`) and `AT/core/theme/ReducedMotionTest.kt` (specs viram `snap()`)
- [X] T044 Write `AT/core/theme/ComponentScreenshotTest.kt` (Roborazzi de cada componente em claro, escuro e fonte 2,0×) and `AT/core/theme/TouchTargetTest.kt` (componentes interativos ≥ 48 × 48 dp)

### Esqueleto do app

- [X] T045 Create `A/DiarioJaqueApp.kt` and `A/di/AppContainer.kt` (DI manual, research.md §R15)
- [X] T046 Create `A/MainActivity.kt` with `enableEdgeToEdge()`, `SketchbookTheme` and an empty `PaperSurface`; verify `./gradlew assembleDebug check` passes

**Checkpoint**: APK de debug abre offline com o tema; lint e testes do design system verdes.

---

## Phase 2: Camada de Dados e Motor de Gamificação

**Purpose**: regras puras em `:domain`, banco Room v1, DataStore, repositório de progresso.
**⚠️ CRITICAL**: nenhuma tela de história começa antes do checkpoint desta fase.

### Regras de domínio (`:domain`)

- [X] T047 [P] Create `D/time/DateFormats.kt` (`longPtBr`) and `D/time/DayBoundary.kt` per contracts/domain-rules.md (FR-001)
- [X] T048 [P] Create `D/gamification/XpModels.kt` (`XpSource`, `XpGrantRecord`, `RewardDecision`, `DenyReason`) matching data-model.md XpGrantEntity.source
- [X] T049 Implement `D/gamification/XpPolicy.kt` (15/10 XP, limites 5/5/4/6, cooldown 30 min, precedência de negações) per contracts/domain-rules.md (RF27, FR-063–FR-065)
- [X] T050 [P] Implement `D/gamification/LevelCalculator.kt` (1 + ⌊XP/100⌋, progresso no nível) (FR-066)
- [X] T051 [P] Implement `D/gamification/UnlockCatalog.kt` with the 10 pets (150 XP cada, RF28), 12 wardrobe items by level (RF29) and 12 decor items by XP (RF30) from data-model.md §8, including `newUnlocks(beforeXp, afterXp)`
- [X] T052 [P] Implement `D/gamification/CareRules.kt` and `D/gamification/PetDecay.kt` (efeitos, teto 100, −5/3 h, piso 50, relógio retroativo) per contracts/domain-rules.md (FR-061a, FR-062)
- [X] T053 [P] Implement `D/medication/MedicationSchedule.kt` (`dosesOn`, `canMark`) using data-model.md MedicationScheduleEntity.valid_from, MedicationScheduleEntity.valid_to, MedicationScheduleEntity.days_mask, MedicationScheduleEntity.times, MedicationScheduleEntity.start_date, MedicationScheduleEntity.end_date and MedicationEntity.deleted_at
- [X] T054 [P] Implement `D/water/WaterRules.kt` enforcing data-model.md WaterLogEntity.total_ml and goal range of data-model.md §7 `water_goal_ml` (FR-020, FR-023, FR-024)
- [X] T055 [P] Implement `D/diary/DiaryFilter.kt` (`QuickFilter`, `isCompleted`, effective date) per data-model.md DiaryEntryEntity.effective_date and DiaryEntryEntity.completed
- [X] T056 [P] Implement `D/media/TextNormalizer.kt` and `D/media/MediaFilter.kt` (normalização NFD, "ou" dentro do grupo, "e" entre grupos) for data-model.md MediaItemEntity.title_normalized

### Testes de domínio

- [X] T057 [P] Write `DT/gamification/XpPolicyTest.kt` with every row and precedence rule of contracts/domain-rules.md XpPolicy
- [X] T058 [P] Write `DT/gamification/LevelAndUnlockTest.kt` with the XP/level/unlock table of contracts/domain-rules.md
- [X] T059 [P] Write `DT/gamification/PetDecayTest.kt` and `DT/gamification/CareRulesTest.kt` with the decay table of contracts/domain-rules.md
- [X] T060 [P] Write `DT/medication/MedicationScheduleTest.kt` (seg/qui, término, versões, exclusão)
- [X] T061 [P] Write `DT/water/WaterRulesTest.kt`, `DT/diary/DiaryFilterTest.kt`, `DT/media/TextNormalizerTest.kt`, `DT/time/DateFormatsTest.kt`

### Banco Room

- [X] T062 Create `A/core/database/Converters.kt` (LocalDate ISO, LocalTime `HH:MM`, Instant epoch ms, enums por nome)
- [X] T063 [P] Create `A/core/database/entity/MedicationEntities.kt` with MedicationEntity, MedicationScheduleEntity and MedicationLogEntity per data-model.md MedicationEntity.name, MedicationEntity.deleted_at, MedicationScheduleEntity.medication_id, MedicationScheduleEntity.days_mask, MedicationScheduleEntity.times, MedicationScheduleEntity.end_date, MedicationLogEntity.date, MedicationLogEntity.time (unique with medication_id and date), MedicationLogEntity.taken_at
- [X] T064 [P] Create `A/core/database/entity/WaterLogEntity.kt` per data-model.md WaterLogEntity.date, WaterLogEntity.total_ml, WaterLogEntity.goal_ml
- [X] T065 [P] Create `A/core/database/entity/MealEntity.kt` per data-model.md MealEntity.description, MealEntity.type, MealEntity.date, MealEntity.deleted_at
- [X] T066 [P] Create `A/core/database/entity/MediaItemEntity.kt` per data-model.md MediaItemEntity.title, MediaItemEntity.title_normalized, MediaItemEntity.category, MediaItemEntity.status, MediaItemEntity.cover_local_path, MediaItemEntity.cover_url, MediaItemEntity.season, MediaItemEntity.episode, MediaItemEntity.notes, MediaItemEntity.rating, MediaItemEntity.deleted_at
- [X] T067 [P] Create `A/core/database/entity/DiaryEntities.kt` with DiaryEntryEntity and DiaryChecklistItemEntity per data-model.md DiaryEntryEntity.type, DiaryEntryEntity.title, DiaryEntryEntity.notebook, DiaryEntryEntity.time, DiaryEntryEntity.created_date, DiaryEntryEntity.effective_date, DiaryEntryEntity.deleted_at, DiaryChecklistItemEntity.entry_id, DiaryChecklistItemEntity.text, DiaryChecklistItemEntity.position
- [X] T068 [P] Create `A/core/database/entity/ProgressEntities.kt` with XpGrantEntity, PetStateEntity and UnlockedItemEntity per data-model.md XpGrantEntity.source_key (unique with source), XpGrantEntity.local_date, XpGrantEntity.amount, XpGrantEntity.granted_at, PetStateEntity.pet_id, PetStateEntity.name, PetStateEntity.unlocked_at, PetStateEntity.mood, PetStateEntity.hunger, PetStateEntity.affection, PetStateEntity.rest, PetStateEntity.decay_anchor_at, PetStateEntity.equipped_head, PetStateEntity.equipped_neck, PetStateEntity.equipped_body, UnlockedItemEntity.item_id, UnlockedItemEntity.kind, UnlockedItemEntity.placed_x, UnlockedItemEntity.placed_y
- [X] T069 [P] Create `A/core/database/dao/MedicationDao.kt` (agenda vigente por data, logs por data, upsert/delete de log)
- [X] T070 [P] Create `A/core/database/dao/WaterDao.kt` (dia por data, histórico desc)
- [X] T071 [P] Create `A/core/database/dao/MealDao.kt` (por dia, histórico agrupável, exclusão adiada)
- [X] T072 [P] Create `A/core/database/dao/MediaDao.kt` (consulta combinada `LIKE` + `IN` + favorito, research.md §R19)
- [X] T073 [P] Create `A/core/database/dao/DiaryDao.kt` (por `effective_date`, filtros rápidos, dias com registros por mês, cadernos distintos, lembretes futuros não concluídos, lembretes do dia)
- [X] T074 [P] Create `A/core/database/dao/ProgressDao.kt` (soma de XP, concessões do dia, última concessão por fonte, pets, itens)
- [X] T075 Create `A/core/database/AppDatabase.kt` (versão 1, `exportSchema = true`, sem `fallbackToDestructiveMigration`) and commit `app/schemas/com.diariojaque.core.database.AppDatabase/1.json`

### Preferências, tempo e progresso

- [X] T076 [P] Create `A/core/datastore/SettingsRepository.kt` with keys of data-model.md §7 (`water_goal_ml`, `theme_mode`, `active_pet_id`, `catalog_seeded`, `exact_alarm_hint_shown`) per contracts/repositories.md
- [X] T077 [P] Create `A/core/time/TodayProvider.kt` (`Flow<LocalDate>` com `Clock` injetável, reemissão em `ON_START`, `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`) (research.md §R18)
- [X] T078 Implement `A/core/data/SelfCareRepository.kt` (grant em transação, care, applyDecay, renamePet, equip, placeDecor, markUnlockAnnounced; escreve PetStateEntity.unlocked_at e UnlockedItemEntity ao cruzar limiares) per contracts/repositories.md
- [X] T079 Implement `A/core/data/CatalogSeeder.kt` (bichinho 1 desbloqueado com indicadores 75, 2 roupas e 4 decorações iniciais; marca `catalog_seeded`) per data-model.md PetStateEntity.unlock_announced
- [X] T080 Implement `A/core/data/DeletionPurger.kt` (remove linhas com `deleted_at` há > 10 s e arquivos de capa associados; medicamentos excluídos nunca são purgados)
- [X] T081 Wire `ProcessLifecycleOwner` `ON_START` in `A/DiarioJaqueApp.kt` to run seeding, `SelfCareRepository.applyDecay(now)` and `DeletionPurger`

### Testes de dados

- [X] T082 [P] Write `AT/core/database/MedicationDaoTest.kt`, `WaterDaoTest.kt`, `MealDaoTest.kt` (Robolectric, banco em memória, consultas por data)
- [X] T083 [P] Write `AT/core/database/MediaDaoTest.kt`, `DiaryDaoTest.kt`, `ProgressDaoTest.kt`
- [X] T084 Write `AT/core/data/SelfCareRepositoryTest.kt` (idempotência por chave, limites, cooldown, desbloqueio ao cruzar 150 XP, rollback quando a escrita falha, decaimento)
- [X] T085 [P] Write `AIT/core/database/SchemaTest.kt` validating schema v1 with `MigrationTestHelper` (base para migrações futuras)

**Checkpoint**: `./gradlew check` verde; motor de XP e banco prontos.

---

## Phase 3: Telas de Autocuidado e Início

### US1 — Abrir o app e ver o dia (P1) 🎯 MVP — parte A: navegação e tema

**Goal**: barra inferior com Início, Séries, Diário e Casinha; Configurações com tema.
**Independent Test**: instalar sem internet, alternar áreas e tema (US1 cenários 3, 5–8).

- [ ] T086 [US1] Create `A/navigation/Routes.kt` with all `@Serializable` routes of contracts/navigation.md
- [ ] T087 [US1] Create `A/navigation/AppNavHost.kt` with crossfade 300 ms, `launchSingleTop`, `saveState/restoreState`, back-to-Home rule and deep link `diariojaque://diary/entry/{id}` (FR-005, FR-008)
- [ ] T088 [P] [US1] Create placeholder-free area roots `A/feature/media/MediaScreen.kt`, `A/feature/diary/DiaryScreen.kt`, `A/feature/house/HouseScreen.kt` showing `NightEmptyState` until their stories land (estado vazio real, sem dados fictícios)
- [ ] T089 [P] [US1] Create `A/feature/settings/SettingsViewModel.kt` and `A/feature/settings/SettingsScreen.kt` (Claro/Escuro/Seguir o sistema; aviso sobre troca de celular sem transferência direta) using data-model.md §7 `theme_mode` (FR-009, FR-000f)
- [ ] T090 [US1] Apply `theme_mode` from `SettingsRepository` in `A/MainActivity.kt` (padrão LIGHT, troca imediata e ao mudar o tema do sistema)
- [ ] T091 [US1] Write `AT/navigation/NavigationTest.kt` (4 destinos, crossfade/snap com redução de movimento, voltar) and `AT/feature/settings/ThemeSettingsTest.kt` (US1 cenários 6–8)

### US3 — Registrar água (P1)

**Goal**: meta, +200/+400/−200 ml, aquarela, histórico.
**Independent Test**: US3 cenários 1–6.

- [ ] T092 [US3] Implement `A/core/data/WaterRepository.kt` (`day`, `history`, `add`, `remove`; meta copiada para WaterLogEntity.goal_ml; XP `WATER` só em hoje) per data-model.md WaterLogEntity.total_ml and contracts/repositories.md
- [ ] T093 [US3] Create `A/feature/wellness/water/WaterViewModel.kt` (dia selecionado, meta 250–10 000 ml de data-model.md §7 `water_goal_ml`)
- [ ] T094 [US3] Create `A/feature/wellness/water/WaterScreen.kt` (+200, +400, −200 com `IrregularMossButton`, `WatercolorFill`, "X ml de Y ml (Z%)", navegação entre dias, editar meta) (FR-020–FR-024)
- [ ] T095 [P] [US3] Create `A/feature/wellness/water/WaterHistoryScreen.kt` (por dia, desc, total/meta/percentual, `NightEmptyState`) (FR-025)
- [ ] T096 [US3] Write `AT/core/data/WaterRepositoryTest.kt` (clamp 0/10 000, meta por dia, XP 4/dia só em hoje) and `AT/feature/wellness/water/WaterScreenTest.kt` (US3 cenários 1–6)

### US2 — Acompanhar medicamentos (P1)

**Goal**: cadastro com frequência, doses do dia, histórico, aviso fixo.
**Independent Test**: US2 cenários 1–7.

- [ ] T097 [US2] Implement `A/core/data/MedicationRepository.kt` (`dosesFor`, `create`, `update` versionando MedicationScheduleEntity.valid_to/valid_from, `delete` via MedicationEntity.deleted_at, `setTaken` com XP `DOSE` em transação) per contracts/repositories.md
- [ ] T098 [US2] Create `A/feature/wellness/medication/MedicationsViewModel.kt` (data selecionada, `canMark`, voltar a hoje)
- [ ] T099 [US2] Create `A/feature/wellness/medication/MedicationsScreen.kt` with the fixed disclaimer of FR-016 always visible and readable by TalkBack, dose rows with state by icon + text, day navigation (FR-013, FR-014, FR-016)
- [ ] T100 [P] [US2] Create `A/feature/wellness/medication/MedicationEditScreen.kt` and `MedicationEditViewModel.kt` (nome, horários, todo dia/dias da semana, início, término opcional, exclusão com confirmação) validating data-model.md MedicationEntity.name, MedicationScheduleEntity.days_mask, MedicationScheduleEntity.times, MedicationScheduleEntity.start_date, MedicationScheduleEntity.end_date (FR-010, FR-010a)
- [ ] T101 [US2] Review all medication texts in `app/src/main/res/values/strings_medication.xml` so nothing suggests drugs, doses, times or treatment changes (FR-017, Princípio X)
- [ ] T102 [US2] Write `AT/core/data/MedicationRepositoryTest.kt` (versões, histórico após exclusão, XP só hoje e uma vez) and `AT/feature/wellness/medication/MedicationsScreenTest.kt` (US2 cenários 1–7, aviso sempre presente)

### US6 — Registrar refeições (P3)

**Goal**: registro com 5 tipos, histórico por dia.
**Independent Test**: US6 cenários 1–4.

- [ ] T103 [US6] Implement `A/core/data/MealRepository.kt` (history agrupado, save com XP `MEAL` em hoje, delete com `UndoToken` via MealEntity.deleted_at, undo) per contracts/repositories.md
- [ ] T104 [US6] Create `A/feature/wellness/meals/MealsViewModel.kt` and `A/feature/wellness/meals/MealsScreen.kt` (agrupado por dia, ordem de horário, filtro por dia, `UndoBar`, `NightEmptyState`) (FR-032)
- [ ] T105 [P] [US6] Create `A/feature/wellness/meals/MealEditScreen.kt` (descrição, seletor com exatamente café da manhã/almoço/lanche/jantar/ceia, data e hora atuais por padrão) validating data-model.md MealEntity.description and MealEntity.type (FR-030, FR-031)
- [ ] T106 [US6] Write `AT/core/data/MealRepositoryTest.kt` (limite 5/dia, undo) and `AT/feature/wellness/meals/MealsScreenTest.kt` (US6 cenários 1–4)

### US1 — parte B: tela inicial e resumo do dia

**Independent Test**: US1 cenários 1, 2 e 4.

- [ ] T107 [US1] Implement `A/core/data/HomeSummaryRepository.kt` combining doses de hoje, água de hoje, refeições de hoje, lembretes com `effective_date` de hoje (data-model.md DiaryEntryEntity.effective_date) and `SelfCareRepository.progress`
- [ ] T108 [US1] Create `A/feature/home/HomeViewModel.kt` (data por extenso via `DateFormats.longPtBr`, virada do dia via `TodayProvider`)
- [ ] T109 [US1] Create `A/feature/home/HomeScreen.kt` (cabeçalho assimétrico Cormorant, acesso a Configurações, resumo com no máximo 7 itens e "ver todos", itens que abrem Medicamentos/Água/Refeições) (FR-001–FR-003, FR-007)
- [ ] T110 [P] [US1] Create `A/feature/home/PetSummaryCard.kt` (ilustração do bichinho ativo com roupas, nome, nível, XP no nível) (FR-004, RF02)
- [ ] T111 [P] [US1] Create `A/feature/home/QuickActions.kt` (+200 ml sem sair da Início, escrever no diário, visitar a Casinha) (FR-006)
- [ ] T112 [US1] Write `AT/feature/home/HomeScreenTest.kt` (US1 cenários 1, 2, 4; ≤ 7 itens; virada do dia com `Clock` controlado; SC-003: +200 ml em 1 toque e dose pendente marcada em até 2 toques a partir da Início)

**Checkpoint**: MVP — Início, navegação, tema, água, medicamentos e refeições funcionando offline.

---

## Phase 4: Séries, Diário e Calendário

### US7 — Catálogo de filmes, séries, doramas e animes (P3)

**Goal**: obras com capa, status, luas, favorito, busca e filtros.
**Independent Test**: US7 cenários 1–7.

- [ ] T113 [P] [US7] Implement `A/core/media/CoverStorage.kt` (Photo Picker URI → `filesDir/covers/{uuid}.webp`, máx. 1080 px, apagar antiga) for data-model.md MediaItemEntity.cover_local_path (FR-035)
- [ ] T114 [P] [US7] Implement `A/core/media/ImageLoaderFactory.kt` (Coil 3, OkHttp, cache de disco 50 MB em `cacheDir/image_cache`, fallback/error = `cover_fallback`) for data-model.md MediaItemEntity.cover_url (FR-035a)
- [ ] T115 [US7] Implement `A/core/data/MediaRepository.kt` (`items(query)`, `save` atualizando MediaItemEntity.title_normalized, capas, `setRating`, `toggleFavorite`, delete/undo) per contracts/repositories.md
- [ ] T116 [US7] Create `A/feature/media/MediaViewModel.kt` (busca a cada caractere, categorias e status com múltipla seleção, apenas favoritos, limpar filtros) (FR-039–FR-041)
- [ ] T117 [US7] Replace the root of `A/feature/media/MediaScreen.kt` with the real list (`VignetteImage`, `MoonRating`, favorito com `PencilCircleReveal`, `FilterTag`s, `NightEmptyState` sem resultados)
- [ ] T118 [P] [US7] Create `A/feature/media/MediaEditScreen.kt` and `MediaEditViewModel.kt` (categoria, título, capa da galeria ou link http/https, temporada/episódio ocultos para Filme, observações, status) validating data-model.md MediaItemEntity.category, MediaItemEntity.status, MediaItemEntity.season, MediaItemEntity.episode, MediaItemEntity.notes, MediaItemEntity.rating (FR-033–FR-038)
- [ ] T119 [US7] Write `AT/core/data/MediaRepositoryTest.kt` (filtros combinados, acentos, capa sobrevive à remoção do original) and `AT/feature/media/MediaScreenTest.kt` (US7 cenários 1–7, busca < 0,5 s com 500 obras — SC-005)

### US4 — Escrever no diário (P2)

**Goal**: notas, lembretes com notificação, listas, cadernos, filtros, calendário.
**Independent Test**: US4 cenários 1–8.

- [ ] T120 [P] [US4] Implement `A/core/notifications/ReminderScheduler.kt` (exato se `canScheduleExactAlarms`, senão janela de 10 min; cancelar; requestCode = id) and `A/core/notifications/NotificationChannels.kt` (research.md §R8)
- [ ] T121 [P] [US4] Implement `A/core/notifications/ReminderReceiver.kt` (notificação com título neutro, toque abre o deep link) and `A/core/notifications/RescheduleReceiver.kt` (`BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`) registered in `app/src/main/AndroidManifest.xml` (FR-051a, FR-051d)
- [ ] T122 [US4] Implement `A/core/data/DiaryRepository.kt` (entries por consulta, daysWithEntries, notebooks, saveNote/Reminder/List com XP `DIARY`, setReminderCompleted, setItemDone, delete/undo com cancelamento e reagendamento) using data-model.md DiaryEntryEntity.date, DiaryEntryEntity.time, DiaryEntryEntity.completed, DiaryChecklistItemEntity.done per contracts/repositories.md (FR-050–FR-056, FR-051b)
- [ ] T123 [US4] Create `A/feature/diary/DiaryViewModel.kt` (filtros rápidos Todos/Notas/Lembretes/Listas/Concluídos combinados com dia, indicação e limpeza do dia filtrado)
- [ ] T124 [US4] Replace the root of `A/feature/diary/DiaryScreen.kt` with the real list, quick `FilterTag`s, calendar button in the header and `NightEmptyState`
- [ ] T125 [P] [US4] Create `A/feature/diary/DiaryCalendar.kt` wiring the design-system `SketchCalendarSheet` (T028) to `DiaryRepository.daysWithEntries(month)`, closing the sheet and applying the day filter on tap (FR-057, FR-058, RF24)
- [ ] T126 [P] [US4] Create `A/feature/diary/DiaryEntryEditScreen.kt` and `DiaryEntryEditViewModel.kt` for notes, reminders and lists (título, corpo, caderno com sugestões, data, hora só em lembrete, itens com adicionar/editar/reordenar/remover) validating data-model.md DiaryEntryEntity.title, DiaryEntryEntity.body, DiaryEntryEntity.notebook, DiaryChecklistItemEntity.text (FR-050–FR-053)
- [ ] T127 [US4] Implement notification permission flow in `A/feature/diary/NotificationPermission.kt` (pedido só no primeiro lembrete com hora, aviso discreto se negado, sugestão única do ajuste de alarmes exatos usando data-model.md §7 `exact_alarm_hint_shown`) (FR-051c)
- [ ] T128 [US4] Write `AT/core/data/DiaryRepositoryTest.kt` (Concluídos, dia efetivo, limite de XP, undo) and `AT/feature/diary/DiaryScreenTest.kt` (US4 cenários 1–6, calendário)
- [ ] T129 [US4] Write `AIT/core/notifications/ReminderSchedulerTest.kt` (agenda, reagenda ao editar, cancela ao concluir/excluir, reagenda após reboot simulado; US4 cenários 7–8, com alarme exato concedido e, sem ele, dentro da janela de 10 min de FR-051a)

**Checkpoint**: catálogo e diário completos e testados.

---

## Phase 5: Casinha Interativa e Polimento

### US5 — Cuidar do bichinho e ganhar XP (P2)

**Goal**: Casinha com indicadores e ações, coleção de 10 bichinhos.
**Independent Test**: US5 cenários 1–7.

- [ ] T130 [P] [US5] Draw pets 2–10 in `art/pets/pet_2_lume.svg` … `art/pets/pet_10_aurora.svg` and convert to `AR/drawable/pet_2_lume.xml` … `AR/drawable/pet_10_aurora.xml`, adding their anchors to `A/core/theme/illustration/PetAnchors.kt` (revisão visual obrigatória, research.md §R14)
- [ ] T131 [US5] Create `A/feature/house/HouseViewModel.kt` (progresso, bichinho ativo, ações com `RewardOutcome`, mensagem gentil de próxima recompensa e de desbloqueio única)
- [ ] T132 [US5] Replace the root of `A/feature/house/HouseScreen.kt` with the pet over the scene, `SoftMeter`s for Nível, Humor, Fome, Carinho, Descanso and buttons Alimentar, Fazer carinho, Colocar para dormir, Brincar with soft feedback (sem bounce/confete) (FR-060–FR-062, RF25, RF26)
- [ ] T133 [P] [US5] Create `A/feature/house/PetCollectionScreen.kt` (10 bichinhos, bloqueados com XP necessário em texto, escolher ativo, renomear) validating data-model.md PetStateEntity.name and §7 `active_pet_id` (FR-067, FR-068)
- [ ] T134 [US5] Write `AT/feature/house/HouseScreenTest.kt` (US5 cenários 1–7, incluindo 30 dias sem uso com `Clock` controlado — SC-010)

### US8 — Vestir o bichinho e decorar a Casinha (P3)

**Goal**: guarda-roupa por nível e decoração posicionável por XP.
**Independent Test**: US8 cenários 1–4.

- [ ] T135 [P] [US8] Draw the 12 wardrobe items `art/wardrobe/*.svg` → `AR/drawable/wardrobe_*.xml` aligned to the `head`/`neck`/`body` anchors
- [ ] T136 [P] [US8] Draw the 12 decor items `art/decor/*.svg` → `AR/drawable/decor_*.xml` and the house scene `AR/drawable/house_scene.xml`
- [ ] T137 [US8] Create `A/feature/house/WardrobeScreen.kt` (liberados e bloqueados com nível em texto, vestir/retirar, uma peça por posição) writing data-model.md PetStateEntity.equipped_head, PetStateEntity.equipped_neck, PetStateEntity.equipped_body (FR-069, FR-070)
- [ ] T138 [US8] Create `A/feature/house/DecorateScreen.kt` (arrastar/posicionar/guardar itens liberados; alternativa acessível por botões de posição) writing data-model.md UnlockedItemEntity.placed_x and UnlockedItemEntity.placed_y (FR-071, FR-072)
- [ ] T139 [US8] Render equipped items and placed decor in `A/feature/house/PetIllustration.kt` and reuse it in `A/feature/home/PetSummaryCard.kt`
- [ ] T140 [US8] Write `AT/feature/house/WardrobeAndDecorTest.kt` (US8 cenários 1–4, posições persistem)

### Polimento visual

- [ ] T141 [P] Review every `NightEmptyState` usage across `A/feature/**` for a short Caveat phrase in moonlight over charcoal and record captures in `AT/feature/EmptyStatesScreenshotTest.kt`
- [ ] T142 Review the dark lunar theme on every screen with `AT/feature/DarkThemeScreenshotTest.kt` (sem coral como texto, contraste ≥ 4,5:1, grão visível) and fix tokens only in `A/core/theme/PaperPalette.kt`
- [ ] T143 [P] Audit "uma cor de emoção" (no máximo um acento coral por tela) and 30–50% de área vazia, recording findings and fixes in `docs/design-review.md`

**Checkpoint**: todas as histórias funcionais; arte final completa.

---

## Phase 6: Testes Consolidados e Geração do APK

**Purpose**: verificação ponta a ponta, acessibilidade e entrega (Princípios VI, IX, XIV).

- [ ] T144 [P] Write `AIT/EndToEndTest.kt` (abrir, registrar água, marcar dose, criar nota, cuidar do bichinho, conferir XP total)
- [ ] T145 [P] Write `AIT/PersistenceTest.kt` (recriar a Activity e matar o processo preservam todos os módulos — SC-002)
- [ ] T146 [P] Write `AT/accessibility/AccessibilityAuditTest.kt` running Compose accessibility checks on every screen (alvos ≥ 48 × 48 dp, rótulos TalkBack, nada só por cor, no máximo 7 itens de conteúdo antes da rolagem no tamanho de fonte padrão — SC-009)
- [ ] T147 [P] Write `AT/accessibility/FontScaleScreenshotTest.kt` (todas as telas em fonte 2,0×, sem cortes)
- [ ] T148 [P] Write `AT/performance/LargeDataTest.kt` (500 obras e 2 anos de diário: SC-005 e SC-006)
- [ ] T149 Run `./gradlew check connectedDebugAndroidTest` on API 26 and API 35+ emulators and fix failures
- [ ] T150 Build `./gradlew assembleRelease` with a local keystore and run the R8 smoke test (abrir cada área, criar um registro por módulo) on the installed `app/build/outputs/apk/release/app-release.apk`
- [ ] T151 Execute the 18-step manual validation of `specs/001-diario-jaque-app/quickstart.md` §5 and record results in `docs/validation/2026-release-1.md`
- [ ] T152 Update `specs/001-diario-jaque-app/plan.md`, `research.md` and `docs/adr/` with any divergence found during implementation (Princípio XIII)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Fase 1** → sem dependências.
- **Fase 2** → depende da Fase 1; bloqueia todas as telas.
- **Fase 3** → depende da Fase 2. Ordem interna: US1-A → US3 → US2 → US6 → US1-B (o resumo da
  Início lê os módulos anteriores).
- **Fase 4** → depende da Fase 2 e de US1-A (navegação). US7 e US4 são independentes entre si.
- **Fase 5** → US5 depende da Fase 2 e de US1-A; US8 depende de US5 (Casinha e ilustração do
  bichinho). Polimento depende de todas as histórias.
- **Fase 6** → depende de todas as fases.

### User Story Dependencies

- **US1**: parte A após a Fase 2; parte B após US2, US3 e US6 (e lê lembretes de hoje do banco,
  sem depender da tela do Diário).
- **US2, US3, US6, US7, US4**: só dependem da Fase 2 e de US1-A.
- **US5**: Fase 2 + US1-A; o XP dos hábitos já é concedido desde a Fase 3.
- **US8**: US5.

### Within Each Story

Repositório → ViewModel → telas → testes da história verdes antes de seguir.

## Parallel Opportunities

- Fase 1: T004, T006, T007, T009–T013, T015–T018, T020, T023–T038, T040, T042, T043.
- Fase 2: T047, T048, T050–T061, T063–T074, T076, T077, T082, T083, T085.
- Fase 3: T088/T089 (US1-A), T095, T100, T105, T110/T111.
- Fase 4: US7 e US4 inteiras em paralelo; dentro delas T113/T114, T118, T120/T121, T125/T126.
- Fase 5: arte (T130, T135, T136) em paralelo ao código; T141 e T143.
- Fase 6: T144–T148.

## Parallel Example: Fase 2

```bash
Task: "Implement D/gamification/LevelCalculator.kt (T050)"
Task: "Implement D/gamification/UnlockCatalog.kt (T051)"
Task: "Implement D/gamification/CareRules.kt and PetDecay.kt (T052)"
Task: "Implement D/medication/MedicationSchedule.kt (T053)"
Task: "Create A/core/database/entity/*.kt (T063–T068)"
```

## Parallel Example: US4

```bash
Task: "Implement A/core/notifications/ReminderScheduler.kt (T120)"
Task: "Implement A/core/notifications/ReminderReceiver.kt and RescheduleReceiver.kt (T121)"
Task: "Create A/feature/diary/DiaryCalendar.kt (T125)"
Task: "Create A/feature/diary/DiaryEntryEditScreen.kt (T126)"
```

## Implementation Strategy

### MVP

Fases 1 e 2 + Fase 3 (US1, US3, US2, US6). Validar: APK abre offline, Início mostra o dia, água
e medicamentos funcionam e persistem, XP já é concedido.

### Incremental Delivery

1. Fases 1–2 → fundação testada.
2. Fase 3 → MVP de autocuidado (gerar APK de debug e validar).
3. Fase 4 → catálogo e diário.
4. Fase 5 → Casinha, coleção, guarda-roupa e decoração.
5. Fase 6 → APK de release assinado.

## Notes

- Nenhuma tela usa dados fictícios: áreas ainda não entregues mostram estados vazios reais.
- `@Preview` pode usar dados de exemplo (Princípio XII).
- Fazer commit ao fim de cada tarefa ou grupo lógico.
