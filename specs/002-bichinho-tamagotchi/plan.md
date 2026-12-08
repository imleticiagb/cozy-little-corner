# Implementation Plan: Bichinho estilo tamagotchi, quarto em pixel art e desenhos de referência

**Branch**: `002-bichinho-tamagotchi` (trabalho no `master`, como na 001) | **Date**: 2026-12-08 |
**Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/002-bichinho-tamagotchi/spec.md`

## Summary

Trocar a Casinha ilustrada por um tamagotchi: aparelho em forma de ovo desenhado a lápis com
uma telinha em pixel art, onde o bichinho ativo (13 na coleção) vive num quarto que muda entre
dia e noite pelo relógio. Toda a pixel art de uma cena é desenhada num único `Canvas` com
filtragem "vizinho mais próximo" e uma escala inteira (o maior fator em que o quarto de 144 px
cabe, mínimo 2×). Regras puras novas em `:domain` (fase do dia, escala, catálogos, resolução de
animação, coreografia, limites do quarto); migração Room 1 → 2 troca o guarda-roupa e a
decoração antiga por 24 itens dos packs sem perder XP, nível, bichinhos nem nomes. Também:
desenhos de referência em boas-vindas, cabeçalhos e estados vazios; fim do itálico serifado;
tela de créditos.

## Technical Context

**Language/Version**: Kotlin 2.5.0, JDK toolchain 17 (sem mudança)

**Primary Dependencies**: as da 001 (Compose BOM 2026.12.00 sem Material, Navigation 2.10.2,
Room 2.8.5, DataStore 1.3.0, Lifecycle). Nenhuma dependência nova: o desenho usa
`androidx.compose.ui.graphics` (`drawImage`, `FilterQuality.None`).

**Storage**: Room `diario_jaque.db` versão 1 → 2 (`MIGRATION_1_2`, esquema `2.json` em
`app/schemas/`); DataStore ganha `welcome_seen`; PNGs em `res/drawable-nodpi/`

**Testing**: JUnit 5 em `:domain`; JUnit 4 + Robolectric + Compose UI Test + Roborazzi em
`:app`; `MigrationTestHelper` instrumentado; `lint-tests` para a nova regra de itálico

**Target Platform**: Android 8.0+ (`minSdk 26`, `targetSdk 35`), retrato

**Project Type**: mobile-app (`:app`, `:domain`, `:lint-rules`)

**Performance Goals**: animação a 8 qps sem queda de quadro da UI; reação à ação em < 1 s
(SC-101); troca dia/noite em ≤ 1 min (SC-100); laço de animação parado fora da tela

**Constraints**: pixel art sem suavização e em escala inteira única (FR-104/106); offline;
redução de movimento; contraste e 48 dp; APK de uso pessoal (Princípio XIV) — tamanho extra das
artes ≤ 1,5 MB (referências em WebP 720 px)

**Scale/Scope**: 13 bichinhos, 13 folhas de sprites, 24 itens do quarto, 2 quartos, 4 desenhos,
5 histórias, ~35 requisitos novos; telas novas: Boas-vindas e Créditos; tela removida:
Guarda-roupa

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constituição v1.4.0.

| Princípio | Como o plano atende | Pré | Pós |
|---|---|---|---|
| I. Requisitos | Cada artefato cita FR/SC da spec 002; tabela "Relação com a 001" guia o que sai | ✅ | ✅ |
| II. Modular | Regras novas puras em `:domain` (`DayPhases`, `SceneScale`, catálogos, `ClipResolver`, `PetChoreographer`, `RoomBounds`); UI só executa passos | ✅ | ✅ |
| III. Offline | Artes no APK (`drawable-nodpi`); créditos sem rede nem links automáticos | ✅ | ✅ |
| IV. Integridade | `MIGRATION_1_2` à mão, esquema 2 exportado, teste com `MigrationTestHelper`; XP intocado; equivalência testada | ✅ | ✅ |
| V. Privacidade | Nada novo sai do aparelho; nenhuma permissão nova | ✅ | ✅ |
| VI. Acessibilidade | Estado do bichinho em texto e número; `PixelScene` com descrição; desenhos sem semântica; redução de movimento = quadro parado; fonte 200% testada | ✅ | ✅ |
| VII. Identidade | Desenhos de referência nos lugares de FR-130; pixel art só no espaço do bichinho | ✅ | ✅ |
| VIII. Tokens | Aparelho e telinha só com tokens; isenção só para bitmaps | ✅ | ✅ |
| IX. Testes | Domínio, migração, provider de tempo, capturas 2×/3×, lint de itálico (quickstart) | ✅ | ✅ |
| X. Medicamentos | Não tocado | ✅ | ✅ |
| XI. Gamificação | Sem animação triste/chorosa/assustada (teste 13 × 5); convite gentil; nada perdido na migração | ✅ | ✅ |
| XII. Incremental | Fatias por história (US1 → US5); dados reais migrados | ✅ | ✅ |
| XIII. Documentação | ADRs 0009 e 0010; `sync_pixel_art.py` exige entrada em `art/README.md` | ✅ | ✅ |
| XIV. APK | Smoke/release continuam; distribuição só pessoal | ✅ | ✅ |
| XV. Anti-genérico | Lint contra itálico; sem ✦/♡ em texto, FAB "+", grade de cartões; pôsteres do pack com pessoas/marcas excluídos | ✅ | ✅ |
| XVI. Tamagotchi | Aparelho de ovo; 13 bichinhos com mapeamento único e testado; substituição feliz → parado → quadro; quarto por relógio com teste de borda; packs sem recoloração; escala inteira única ≥ 2× | ✅ | ✅ |

**Ajustes de interpretação** (não são violações):

1. **Nomes dos bichinhos**: a coleção nova mantém os nomes padrão 1–10 por posição (Musgo,
   Lume...) e dá nomes novos só a 11–13; assim nenhum nome muda na atualização.
2. **Pontos do quarto** (cama, tigela, brinquedo, chão) são constantes em pixels da arte,
   ajustáveis na implementação sem mudar contrato.
3. **Telinha estreita** (< 288 dp): rola na horizontal em vez de baixar de 2×.

Gate: **PASS** (sem violações; Complexity Tracking vazio).

## Project Structure

### Documentation (this feature)

```text
specs/002-bichinho-tamagotchi/
├── plan.md                    # este arquivo
├── research.md                # Fase 0 (R1–R12, ADRs 0009 e 0010)
├── data-model.md              # Fase 1: banco v2, DataStore, catálogos, estado em memória
├── quickstart.md              # Fase 1: validação automática e manual
├── contracts/
│   ├── domain-rules.md        # DayPhases, SceneScale, catálogos, ClipResolver, Choreographer, RoomBounds
│   └── ui-and-navigation.md   # rotas, PixelScene, TamagotchiDevice, ReferenceDrawing, Casinha
├── checklists/requirements.md
└── tasks.md                   # Fase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
tools/art/sync_pixel_art.py             # novo: art/ → res/drawable-nodpi, checa art/README.md

domain/src/main/kotlin/com/diariojaque/domain/
├── gamification/
│   ├── UnlockCatalog.kt                # reduzido a Unlocks (orquestra PetCatalog + RoomCatalog)
│   ├── PetCatalog.kt                   # novo: 13 bichinhos
│   └── RoomCatalog.kt                  # novo: 24 itens + legacyIds
├── pixel/                              # novo pacote
│   ├── SpriteSheet.kt  SpriteSheets.kt # folhas e clipes
│   ├── ClipResolver.kt  PetChoreographer.kt
│   ├── SceneScale.kt  RoomLayout.kt  RoomBounds.kt  PixelAtlas.kt
│   └── PixelSheetSizes.kt              # gerado pelo script
├── time/DayPhases.kt                   # novo
└── credits/ArtCredits.kt               # novo
domain/src/test/kotlin/...              # testes de cada arquivo acima

app/src/main/
├── res/drawable-nodpi/                 # px_room_*, px_pet_*, px_pack_*, px_plant_*, ref_*.webp
├── res/font/                           # − cormorant_garamond_medium_italic.ttf
├── res/drawable/                       # − pet_*, wardrobe_*, decor_*, house_scene, empty_*
└── java/com/diariojaque/
    ├── core/database/                  # AppDatabase v2, Migrations.kt (MIGRATION_1_2), entidades
    ├── core/data/                      # SelfCareRepository sem equip; ProgressModels sem wardrobe
    ├── core/datastore/                 # welcome_seen
    ├── core/time/DayPhaseProvider.kt   # novo
    ├── core/theme/                     # SketchTypography sem itálico
    ├── core/theme/components/          # PixelScene, TamagotchiDevice, ReferenceDrawing; Imagery/Screen ajustados
    ├── core/theme/illustration/        # − PetAnchors/ItemArt (VectorDrawables) → PixelArt.kt (R.drawable por folha)
    ├── navigation/                     # + Welcome, Credits; − Wardrobe
    └── feature/
        ├── welcome/WelcomeScreen.kt    # novo
        ├── house/                      # HouseScreen/HouseScene/ViewModel novos; − WardrobeScreen, PetIllustration
        ├── home/PetSummaryCard.kt
        └── settings/CreditsScreen.kt   # novo
app/schemas/.../2.json                  # gerado
app/src/androidTest/.../Migration1To2Test.kt
lint-rules/src/main/.../SerifItalicDetector.kt
docs/adr/0009-pixel-art-canvas.md, 0010-migracao-colecao-pixel.md
```

**Structure Decision**: mesma estrutura de três módulos da 001. O pacote novo
`domain/pixel` concentra as regras de sprites e cena; os VectorDrawables de bichinhos,
roupas, decoração e cenário saem do `:app` (e as fontes SVG correspondentes em `art/` e a
parte de `tools/art/build_art.py` que os gera, mantendo os ícones).

## Complexity Tracking

Sem violações a justificar.
