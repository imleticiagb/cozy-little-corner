---

description: "Lista de tarefas da feature 002 (bichinho tamagotchi, quarto em pixel art, desenhos de referência)"
---

# Tasks: Bichinho estilo tamagotchi, quarto em pixel art e desenhos de referência

**Input**: Design documents from `specs/002-bichinho-tamagotchi/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: obrigatórios pelo Princípio IX da constituição. Cada fase traz os testes do código
que ela cria; uma tarefa só está pronta com seus testes verdes.

**Organization**: Fases 1 e 2 preparam artes, regras puras, banco v2 e a cena em pixel art;
Fases 3 a 7 seguem as histórias da spec por prioridade (US1, US2 → US3, US4 → US5); Fase 8
fecha a verificação.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência pendente)
- **[Story]**: história da spec 002 (US1…US5)
- Restrições de campos são citadas como `data-model.md` + `Entidade.campo`, sem repetir a regra

## Path Conventions

- `A/` = `app/src/main/java/com/diariojaque/`
- `AR/` = `app/src/main/res/`
- `AT/` = `app/src/test/java/com/diariojaque/` (Robolectric/JVM)
- `AIT/` = `app/src/androidTest/java/com/diariojaque/` (instrumentado)
- `D/` = `domain/src/main/kotlin/com/diariojaque/domain/`
- `DT/` = `domain/src/test/kotlin/com/diariojaque/domain/`
- `L/` = `lint-rules/src/`

---

## Phase 1: Setup (artes e decisões)

**Purpose**: levar as artes de `art/` para o APK e registrar as decisões técnicas.

- [X] T001 Criar `tools/art/sync_pixel_art.py` (research.md §R2): copia quartos, folhas de bichinhos, folhas dos packs e plantas Kelano 32 px usadas para `AR/drawable-nodpi/px_*.png`; converte as 4 referências em `AR/drawable-nodpi/ref_*.webp` (qualidade 85, lado maior 720 px); gera `D/pixel/PixelSheetSizes.kt` com largura/altura de cada folha; falha se um arquivo de origem não tiver entrada em `art/README.md`; modo `--check` só compara
- [X] T002 Rodar `python3 tools/art/sync_pixel_art.py` e versionar `AR/drawable-nodpi/px_*.png`, `AR/drawable-nodpi/ref_*.webp` e `D/pixel/PixelSheetSizes.kt`; confirmar com `--check` sem diferenças
- [X] T003 [P] Escrever `docs/adr/0009-pixel-art-canvas.md` (research.md §R1–R4: um `Canvas`, `FilterQuality.None`, `drawable-nodpi`, escala inteira ≥ 2×)
- [X] T004 [P] Escrever `docs/adr/0010-migracao-colecao-pixel.md` (research.md §R7, §R8, §R12: migração 1→2, ids por posição, catálogo do quarto)

---

## Phase 2: Foundational (regras puras, banco v2, cena em pixel art)

**Purpose**: tudo de que as histórias dependem: folhas de sprites, catálogos novos, migração
sem perda de dados, remoção do guarda-roupa e o componente `PixelScene`.

**⚠️ CRITICAL**: nenhuma história começa antes desta fase terminar (o banco v2 muda entidades
usadas por US1 e US3).

### Regras puras (`:domain`)

- [X] T005 [P] Criar `D/pixel/SpriteSheet.kt` com `ClipKind`, `SpriteClip`, `SpriteSheet`, `ArtPoint` e `ArtRect` (contracts/domain-rules.md, seção SpriteSheet)
- [X] T006 Criar `D/pixel/SpriteSheets.kt` com as 13 folhas e suas linhas conforme data-model.md §3 "Folhas de sprites" (gato Elthen 10 linhas; 8 do pacote `bichinhos_sprites`; gatos, coelho e golden da ToffeeCraft com seus tamanhos de quadro); conferir pela imagem os quadros do coelho e do golden e corrigir data-model.md §3 "Folhas de sprites" se forem diferentes
- [X] T007 [P] Criar `D/pixel/PixelAtlas.kt` com o recorte (`ArtRect`) de cada um dos 24 itens do quarto, da tigela com ração e do novelo nas folhas dos packs (data-model.md §3 "Quarto"; itens das ações)
- [X] T008 [P] Criar `D/pixel/SceneScale.kt` (`fit(availableWidthDp)`, mínimo 2×) conforme contracts/domain-rules.md, seção SceneScale
- [X] T009 [P] Criar `D/pixel/RoomLayout.kt` (chão, parede, cama, tigela, brinquedo em px da arte, research.md §R6), `RoomArea` e `D/pixel/RoomBounds.kt` (`clamp(area, x, y)`, `fromLegacySquare`) conforme contracts/domain-rules.md, seção RoomBounds
- [X] T010 Criar `D/gamification/PetCatalog.kt` com os 13 bichinhos na ordem, nomes padrão, folha e XP de data-model.md §3 "Bichinhos" (`pet_state.pet_id` 1–13, ver data-model.md `PetStateEntity.pet_id`) e `unlockedAt(totalXp)`
- [X] T011 Criar `D/gamification/RoomCatalog.kt` com os 24 itens (12 por XP, 12 por nível), cada um com sua `RoomArea` (coluna Área), ids `room_xp_*`/`room_lv_*`, `legacyIds` (24 entradas) e `unlockedAt(totalXp, level)` conforme data-model.md §3 "Quarto"
- [X] T012 Reduzir `D/gamification/UnlockCatalog.kt` a `Unlocks.newUnlocks(beforeXp, afterXp)` sobre `PetCatalog` e `RoomCatalog`; remover `wardrobe`, `decor`, `Slot`, `WardrobeDef` e `DecorDef`
- [X] T013 [P] Testes `DT/pixel/SpriteSheetsTest.kt`, `DT/pixel/PixelAtlasTest.kt` (todo recorte cabe em `PixelSheetSizes`), `DT/pixel/SceneScaleTest.kt` e `DT/pixel/RoomBoundsTest.kt` com as tabelas de contracts/domain-rules.md
- [X] T014 [P] Testes `DT/gamification/PetCatalogTest.kt` e `DT/gamification/RoomCatalogTest.kt` (tabela de limiares de contracts/domain-rules.md; `legacyIds` cobre todos os ids antigos de `UnlockCatalog` da versão 1) e ajuste de `DT/gamification/LevelAndUnlockTest.kt`

### Banco v2 e dados

- [X] T015 Alterar `A/core/database/entity/ProgressEntities.kt`: remover data-model.md `PetStateEntity.equipped_head`, `PetStateEntity.equipped_neck` e `PetStateEntity.equipped_body`; `ItemKind` passa a ter só `ROOM` (data-model.md `UnlockedItemEntity.kind`); documentar a nova referência de data-model.md `UnlockedItemEntity.placed_x` e `UnlockedItemEntity.placed_y` (frações do quarto); ajustar `A/core/database/dao/ProgressDao.kt`; `AppDatabase` em `A/core/database/AppDatabase.kt` vai para `version = 2`
- [X] T016 Criar `A/core/database/Migrations.kt` com `MIGRATION_1_2` (research.md §R7): recria `pet_state` sem as colunas de roupa preservando data-model.md `PetStateEntity.name` (nome padrão antigo → nome padrão novo; personalizado fica) e copiando sem alteração data-model.md `PetStateEntity.unlocked_at`, `PetStateEntity.unlock_announced` e `PetStateEntity.decay_anchor_at`, e insere as linhas 11–13 com data-model.md `PetStateEntity.mood`/`hunger`/`affection`/`rest` = 75; mantém data-model.md `UnlockedItemEntity.unlocked_at` com o valor original; troca data-model.md `UnlockedItemEntity.item_id` pelo SQL gerado de `RoomCatalog.legacyIds`, define `kind = 'ROOM'`, remapeia `placed_x`/`placed_y` da decoração com `RoomBounds.fromLegacySquare` (e `RoomBounds.clamp(WALL, …)` para itens novos de parede) e zera a posição dos itens vindos de roupas; registrar com `addMigrations` e exportar `app/schemas/com.diariojaque.core.database.AppDatabase/2.json`
- [X] T017 Teste instrumentado `AIT/core/database/Migration1To2Test.kt` com `MigrationTestHelper`: banco v1 com roupas vestidas, decoração colocada, nome padrão e nome personalizado, bichinhos 1–10 em vários estados → v2 com XP igual, mesmas linhas de `xp_grant`, itens equivalentes liberados, posições dentro da área de cada item, roupas guardadas, e datas de desbloqueio, aviso de desbloqueio e âncora do decaimento idênticos antes e depois (SC-103)
- [X] T018 [P] Teste Robolectric `AT/core/database/LegacyMappingTest.kt` da geração do SQL de equivalência e da conversão de posição
- [X] T019 Atualizar `A/core/data/SelfCareRepository.kt` (remover `equip`; `reconcileUnlocks`/`applyUnlocks` com `PetCatalog` e `RoomCatalog`, incluindo itens por nível; `placeDecor` vira `placeItem`/`removeItem` com `RoomBounds.clamp`), `A/core/data/ProgressModels.kt` (sem `equipped`/`unlockedWardrobe`; `PlacedRoomItem`; `pendingAnnouncements` sem id fixo) e `A/core/data/CatalogSeeder.kt` (13 bichinhos; `INITIAL_LAYOUT` dos 4 itens iniciais em coordenadas do quarto)
- [X] T020 Remover o guarda-roupa: `A/feature/house/WardrobeScreen.kt`, rota `Wardrobe` em `A/navigation/Routes.kt` e `A/navigation/AppNavHost.kt`, `equip` em `A/feature/house/HouseViewModel.kt`, `AR/drawable/wardrobe_*.xml`, `art/wardrobe/` e a geração correspondente em `tools/art/build_art.py`
- [X] T021 Atualizar `AT/core/data/SelfCareRepositoryTest.kt`, `AT/core/database/DaoTests.kt` e `AT/navigation/NavigationTest.kt` para o banco v2, o catálogo novo e a ausência de `Wardrobe`

### Cena em pixel art

- [X] T022 Criar `A/core/theme/illustration/PixelArt.kt` ligando cada `SpriteSheet`, folha de pack e quarto ao seu `R.drawable.px_*`; carregar com `ImageBitmap.imageResource` (sem escala de densidade)
- [X] T023 Criar `A/core/theme/components/PixelScene.kt` conforme contracts/ui-and-navigation.md (`PixelLayer` Room/Item/Pet, `crop`, `flipX`): um único `Canvas`, `drawImage` com `FilterQuality.None`, destinos inteiros com `round(scale × density)` px por pixel da arte, sobra como margem de papel (FR-104, FR-105)
- [X] T024 Teste de captura `AT/core/theme/PixelSceneScreenshotTest.kt` (Roborazzi) em 2× e 3×, conferindo pixel duro e mesmo tamanho de pixel no quarto, bichinho e item (SC-102)

**Checkpoint**: `./gradlew :domain:test :app:testDebugUnitTest` verde; migração testada no aparelho/emulador.

---

## Phase 3: User Story 1 - Cuidar do bichinho no aparelho de tamagotchi (Priority: P1) 🎯 MVP

**Goal**: a Casinha mostra o aparelho de ovo com o bichinho ativo animado no quarto (de dia), e
cada ação dispara sua coreografia; coleção de 13 e cartão da Início no novo estilo.

**Independent Test**: abrir a Casinha, observar o bichinho parado por 10 s, tocar as quatro
ações e conferir animação, indicador e XP; repetir com "remover animações" ligado.

### Regras e testes (`:domain`)

- [X] T025 [P] [US1] Criar `D/pixel/ClipResolver.kt` (substituição HAPPY → IDLE → quadro parado; nunca SCARED/CRY) conforme contracts/domain-rules.md, seção ClipResolver
- [X] T026 [US1] Criar `D/pixel/PetChoreographer.kt` com `Trigger`, `Step`, `Prop`, `PetActivity`, `plan(...)`, `stillFrame(...)` e as variações ociosas a cada 6–12 s com `Random` injetado (contracts/domain-rules.md, seção PetChoreographer; FR-111, FR-119b)
- [X] T027 [P] [US1] Testes `DT/pixel/ClipResolverTest.kt` e `DT/pixel/PetChoreographerTest.kt`: tabelas do contrato e a propriedade 13 bichinhos × 5 gatilhos sem SCARED/CRY e com ao menos um `Play`/`Hold` (SC-108)

### Casinha

- [X] T028 [P] [US1] Criar `A/core/theme/components/TamagotchiDevice.kt`: casca de ovo em traço de lápis charcoal 1,5 dp sobre paper-2, telinha mist com borda moss-2, só tokens (FR-100, FR-101)
- [X] T029 [US1] Reescrever `A/feature/house/HouseViewModel.kt` com `HouseUi` de contracts/ui-and-navigation.md: `care` aplica efeitos e XP como hoje e pede `PetChoreographer.plan`; nova ação interrompe a anterior; dormir fica até outra ação; ao sair, volta a parado; `nudge` gentil quando alguma necessidade < 60 (FR-113); `Celebrate` ao subir de nível ou liberar item
- [X] T030 [US1] Reescrever `A/feature/house/HouseScene.kt` sobre `PixelScene`: quarto de dia (fixo até a US2), executor de passos (`WalkTo` interpolando posição por quadro, `ShowProp` com tigela/novelo de `PixelAtlas`), relógio de 125 ms dentro de `repeatOnLifecycle(STARTED)` (FR-115), quadro parado com `LocalReducedMotion` (FR-116), descrição "<nome> está <atividade>" (FR-117)
- [X] T031 [US1] Reescrever `A/feature/house/HouseScreen.kt` na ordem de contracts/ui-and-navigation.md (aparelho, 4 ações com ícone e rótulo ≥ 48 dp, 4 `SoftMeter` com número, convite, atalhos Coleção e Decorar), com escala de `SceneScale.fit` e rolagem vertical
- [X] T032 [US1] Atualizar `A/feature/house/PetCollectionScreen.kt` para os 13 bichinhos (miniatura = quadro parado em `PixelScene`; bloqueados com o XP em texto; escolher e renomear até 24 caracteres como data-model.md `PetStateEntity.name`)
- [X] T033 [US1] Atualizar `A/feature/home/PetSummaryCard.kt` para `PixelScene(crop = faixa do chão)` com o bichinho ativo parado, nome, nível e XP (FR-118)
- [X] T034 [US1] Remover `A/feature/house/PetIllustration.kt`, `PetAnchors` em `A/core/theme/illustration/PetAnchors.kt`, `AR/drawable/pet_*.xml`, `AR/drawable/house_scene.xml`, `art/pets/`, `art/house/` e a geração correspondente em `tools/art/build_art.py`
- [X] T035 [US1] Atualizar `AT/feature/house/HouseScreensTest.kt` (cada ação muda o indicador e mostra a animação; segunda ação em < 30 min sobe o indicador sem XP; dormir até outra ação; redução de movimento mostra quadro parado; descrições do leitor de tela; o primeiro quadro da animação e o novo valor do indicador aparecem em menos de 1 s depois do toque (SC-101); com redução de movimento, nem o cartão da tela inicial nem as miniaturas da coleção avançam quadros (SC-105)) e as capturas em `AT/feature/ArtScreenshotTest.kt`/`AT/feature/ScreensScreenshotTest.kt`

**Checkpoint**: US1 funcional e testada sozinha (MVP).

---

## Phase 4: User Story 2 - Quarto que acompanha o dia e a noite (Priority: P1)

**Goal**: o quarto segue o relógio local, inclusive trocando com a tela aberta, na Casinha e no
cartão da Início.

**Independent Test**: relógio em 17:59 com a Casinha aberta → vira noite em até 1 min;
repetir 05:59 → 06:00.

- [ ] T036 [P] [US2] Criar `D/time/DayPhases.kt` (`of`, `nextChange`) conforme contracts/domain-rules.md, seção DayPhase
- [ ] T037 [P] [US2] Teste `DT/time/DayPhasesTest.kt` com 05:59:59, 06:00, 17:59:59, 18:00 e 00:00 (FR-102, SC-100)
- [ ] T038 [US2] Criar `A/core/time/DayPhaseProvider.kt` (research.md §R5): `Flow<DayPhase>` sobre `TodayProvider`, espera até `nextChange` em passos de no máximo 60 s, reemite em `ACTION_TIME_CHANGED`/`ACTION_TIMEZONE_CHANGED`/`ACTION_TIME_TICK` com receiver só enquanto coletado; registrar em `A/di/AppContainer.kt`
- [ ] T039 [US2] Ligar `DayPhaseProvider` a `HouseViewModel` e ao ViewModel da Início; em `PixelScene`, trocar a camada do quarto com `Crossfade` de 300 ms, ou de uma vez com `LocalReducedMotion` (FR-103)
- [ ] T040 [US2] Testes `AT/core/time/DayPhaseProviderTest.kt` (`MutableClock` 17:59:50 → 18:00 emite NIGHT em ≤ 60 s; mudança de fuso) e captura noturna da Casinha e do cartão em `AT/feature/ScreensScreenshotTest.kt`

**Checkpoint**: US1 + US2 = Casinha completa de dia e de noite.

---

## Phase 5: User Story 3 - Decorar o quarto com móveis e plantinhas (Priority: P2)

**Goal**: colocar, mover e retirar os 24 itens dos packs no chão do quarto, com posições que
persistem e valem para dia e noite.

**Independent Test**: colocar uma planta e um quadro, mover um, retirar o outro, reabrir o app.

- [X] T041 [US3] Reescrever `A/feature/house/DecorateScreen.kt`: duas seções (por XP e por nível), miniaturas por recorte de `PixelAtlas`, bloqueados com XP ou nível em texto (FR-121, FR-124), colocar com um toque no item e outro no quarto (SC-106)
- [X] T042 [US3] Em `A/feature/house/HouseScene.kt`, desenhar e arrastar itens colocados na mesma escala do quarto; soltar fora da área do item (chão ou parede) leva ao ponto válido mais próximo (`RoomBounds.clamp(area, …)`); gravar data-model.md `UnlockedItemEntity.placed_x` e `UnlockedItemEntity.placed_y`; "Retirar" zera a posição
- [X] T043 [US3] Em `A/feature/house/HouseViewModel.kt`, expor `placeItem`, `moveItem` e `removeItem` via `SelfCareRepository`
- [ ] T044 [US3] Testes `AT/feature/house/DecorateTest.kt`: colocar, mover, retirar, persistir após recriar o ViewModel; mesmas posições de dia e de noite; um quadro arrastado para o chão volta para a parede; colocar em ≤ 3 toques a partir da Casinha
- [X] T045 [US3] Remover `AR/drawable/decor_*.xml`, `ItemArt` em `A/core/theme/illustration/`, `art/decor/` e a geração correspondente em `tools/art/build_art.py`

**Checkpoint**: decoração completa sobre o banco migrado.

---

## Phase 6: User Story 4 - Desenhos de referência e tipografia sem itálico (Priority: P2)

**Goal**: os quatro desenhos nos lugares de FR-130, boas-vindas no primeiro uso, nenhum itálico
e nenhum sinal de "cara de IA".

**Independent Test**: instalação nova → boas-vindas; diário/séries vazios; percorrer as telas
procurando itálico e os sinais proibidos.

- [ ] T046 [P] [US4] Criar `A/core/theme/components/ReferenceDrawing.kt` (`Reference` Elfo/Galhadas/Coral/Lua; borda esfumada com `BlendMode.DstIn`; `clearAndSetSemantics {}`) conforme contracts/ui-and-navigation.md
- [ ] T047 [US4] Alterar `NightEmptyState` em `A/core/theme/components/Imagery.kt` para usar sempre `Reference.Lua` (remover o parâmetro `illustration`); atualizar os usos em Medicamentos, Diário, Mídia, Refeições e Histórico de água; remover `AR/drawable/empty_*.xml` e `art/empty/`
- [ ] T048 [US4] Adicionar o slot `headerArt` a `SketchScreen` em `A/core/theme/components/Screen.kt`; usar `Reference.Galhadas` em `A/feature/diary/DiaryScreen.kt` e `Reference.Coral` na área Séries de `A/feature/media/MediaScreen.kt`, sem outro coral em repouso na tela
- [ ] T049 [US4] Adicionar data-model.md `DataStore.welcome_seen` a `A/core/datastore/SettingsRepository.kt` (`AppSettings.welcomeSeen`, `markWelcomeSeen()`)
- [ ] T050 [US4] Criar `A/feature/welcome/WelcomeScreen.kt` (desenho do elfo, nome do app, um botão "Começar", sem saudação nem ícones) e a rota `Welcome` como destino inicial condicional em `A/navigation/AppNavHost.kt` (`!welcome_seen && !catalog_seeded`), limpando a pilha ao começar (FR-131)
- [ ] T051 [US4] Remover `AR/font/cormorant_garamond_medium_italic.ttf` e a entrada `FontStyle.Italic` de `A/core/theme/SketchTypography.kt` (FR-132)
- [ ] T052 [P] [US4] Criar `L/main/.../SerifItalicDetector.kt` (falha em `FontStyle.Italic` no `:app`), registrar no `IssueRegistry` e testar em `L/test/.../SerifItalicDetectorTest.kt`
- [ ] T053 [US4] Auditar e corrigir `AR/values/strings.xml` e os composables contra FR-133 (✦/♡ em texto, saudações genéricas, FAB "+" circular, grade uniforme de cartões com foto e ícone, todo bloco como cartão translúcido, fotos de pessoas) e conferir que nenhuma tela fora de Casinha, Início (cartão), Coleção e Decorar usa `PixelScene` ou `px_*` (FR-134)
- [ ] T054 [US4] Testes `AT/feature/welcome/WelcomeTest.kt` (aparece em instalação nova; não aparece depois de "Começar" nem quando `catalog_seeded` já é verdadeiro) e `AT/core/theme/ReferenceDrawingTest.kt` (sem nó de acessibilidade); capturas do Diário, Séries e estado vazio

**Checkpoint**: atmosfera nova em todo o app.

---

## Phase 7: User Story 5 - Créditos das artes (Priority: P3)

**Goal**: tela em Configurações com autor, obra, endereço e notas de origem.

**Independent Test**: Configurações → Créditos das artes, em modo avião.

- [ ] T055 [P] [US5] Criar `D/credits/ArtCredits.kt` com as entradas de data-model.md §3 "Créditos" e teste `DT/credits/ArtCreditsTest.kt` (todas com autor; IA e origem desconhecida marcadas)
- [ ] T056 [US5] Criar `A/feature/settings/CreditsScreen.kt` (endereços como texto selecionável, sem abrir nada) e a rota `Credits` em `A/navigation/Routes.kt`/`A/navigation/AppNavHost.kt`, com a entrada "Créditos das artes" em `A/feature/settings/SettingsScreen.kt` (FR-140)
- [ ] T057 [US5] Teste `AT/feature/settings/CreditsScreenTest.kt` (lista os 4 packs, a nota de IA e a de origem desconhecida; nenhuma `Intent` disparada)

---

## Phase 8: Polish & Cross-Cutting Concerns

- [ ] T058 [P] Incluir Casinha, Coleção, Decorar, Boas-vindas e Créditos em `AT/accessibility/FontScaleScreenshotTest.kt` com fonte 200% (SC-107)
- [ ] T059 [P] Acrescentar ao teste de contraste dos tokens o par borda moss-2 × mist da telinha (≥ 3:1)
- [ ] T060 Conferir com `./gradlew assembleSmoke` que o APK abre a Casinha com R8 (recursos `px_*`/`ref_*` mantidos) e que o aumento de tamanho é ≤ 1,5 MB em relação a `a7e5217`
- [ ] T061 [P] Atualizar `art/README.md` (o que vai para o APK e por qual script; fontes SVG removidas; corrigir a nota da ToffeeCraft: os 2 gatos, o coelho e o golden entram na coleção, sem recoloração) e a seção "Regras" sobre a ferramenta antiga em `tools/art/build_art.py`
- [ ] T062 Rodar a parte automática de `specs/002-bichinho-tamagotchi/quickstart.md` (§1 e §2) e registrar o resultado em `docs/validation/2026-release-2.md`
- [ ] T063 Roteiro manual de `specs/002-bichinho-tamagotchi/quickstart.md` §3 no celular (inclui atualização sobre a versão 1); anotar em `docs/validation/2026-release-2.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Fase 1)**: sem dependências.
- **Foundational (Fase 2)**: depende de T001–T002 (artes e `PixelSheetSizes`); bloqueia todas as histórias.
- **US1 (Fase 3)**: depende da Fase 2.
- **US2 (Fase 4)**: depende da Fase 2; T039 mexe em arquivos da US1 (`HouseViewModel`, `PixelScene`), então vem depois de T029–T030.
- **US3 (Fase 5)**: depende da Fase 2; T042–T043 mexem em `HouseScene`/`HouseViewModel`, então vêm depois de T029–T030.
- **US4 (Fase 6)**: depende só da Fase 2 (não toca na Casinha); pode correr em paralelo com US1–US3.
- **US5 (Fase 7)**: depende só da Fase 2; pode correr em paralelo com qualquer história.
- **Polish (Fase 8)**: depois de todas as histórias.

### Within Each Story

- Regras puras e seus testes antes da UI; ViewModel antes da cena; remoção de arte antiga só
  depois de a tela nova estar no lugar.

## Parallel Example

```text
# Fase 2, regras puras em paralelo:
T005 SpriteSheet.kt · T007 PixelAtlas.kt · T008 SceneScale.kt · T009 RoomLayout/RoomBounds.kt

# US1, em paralelo:
T025 ClipResolver.kt · T028 TamagotchiDevice.kt

# Histórias independentes depois da Fase 2:
US4 (T046–T054) e US5 (T055–T057) enquanto US1 → US2 → US3 seguem na Casinha
```

## Implementation Strategy

1. **MVP**: Fases 1, 2 e 3 (US1). A Casinha já é um tamagotchi de dia, com 13 bichinhos e
   dados migrados sem perda. Validar e gerar o APK smoke.
2. **Incremento 2**: US2 (dia e noite) — completa as duas histórias P1.
3. **Incremento 3**: US3 (decoração) e US4 (referências e tipografia), em qualquer ordem.
4. **Incremento 4**: US5 (créditos) e Fase 8.
