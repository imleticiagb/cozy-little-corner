# Contrato: telas, componentes e navegação

Completa `specs/001-diario-jaque-app/contracts/navigation.md` e `design-system.md`.

## Rotas (`navigation/Routes.kt`)

| Rota | Mudança | Requisito |
|---|---|---|
| `Welcome` | **nova**; `startDestination` quando `!welcome_seen && !catalog_seeded`; o botão "Começar" grava `welcome_seen` e substitui a pilha por `Home` | FR-131 |
| `House` | conteúdo novo (aparelho + `PixelScene`) | FR-100 a FR-118 |
| `PetCollection` | lista os 13; mesma API de escolher e renomear | FR-119 |
| `Decorate` | lista os 24 itens do quarto, em duas seções (por XP, por nível) | FR-120 a FR-124 |
| ~~`Wardrobe`~~ | **removida**; o atalho na Casinha sai | FR-124 |
| `Credits` | **nova**; aberta por "Créditos das artes" em `Settings` | FR-140 |

Pilha: `Welcome` nunca fica na pilha depois de "Começar"; voltar de `Credits` volta a
`Settings`.

## Componentes novos ou alterados (`core/theme/components`)

```kotlin
@Composable fun PixelScene(
    phase: DayPhase, scale: Int, layers: List<PixelLayer>, modifier: Modifier = Modifier,
    crop: ArtRect? = null,                 // cartão da Início (FR-118)
)
// PixelLayer: Room(phase) | Item(sheet, src: ArtRect, at: ArtPoint) | Pet(sheet, frame, at, flipX)

@Composable fun TamagotchiDevice(screen: @Composable () -> Unit, modifier: Modifier = Modifier)
// casca de ovo em traço de lápis (charcoal 1,5 dp) sobre paper-2; telinha mist com borda moss-2

@Composable fun ReferenceDrawing(ref: Reference, modifier: Modifier = Modifier)
// borda esfumada; sem semântica (ignorado pelo leitor de tela)

@Composable fun NightEmptyState(phrase: String)     // parâmetro `illustration` removido; usa ref_abraco_lua
@Composable fun SketchScreen(..., headerArt: Reference? = null, ...)
```

Regras:
- `PixelScene` desenha tudo num só `Canvas` com `FilterQuality.None` e destinos inteiros
  (research.md §R1); nunca recebe `ContentScale`.
- `PixelScene` tem semântica própria: `contentDescription` = "<nome> está <atividade>", ex.:
  "Musgo está dormindo" (FR-117).
- `TamagotchiDevice` não usa cor fora dos tokens; as cores dos bitmaps ficam isentas.

## Casinha (`feature/house/HouseScreen`)

Ordem vertical, rolável: título → aparelho com a telinha → 4 ações (ícone + rótulo, ≥ 48 dp:
Alimentar, Brincar, Colocar para dormir, Fazer carinho) → 4 `SoftMeter` (Humor, Fome, Carinho,
Descanso) com número → convite gentil quando alguma necessidade < 60 → atalhos "Coleção" e
"Decorar".

Estado exposto pelo `HouseViewModel`:

```kotlin
data class HouseUi(
    val pet: PetUi,                  // id, nome, folha, nível, XP
    val vitals: PetVitals,
    val phase: DayPhase,
    val placed: List<PlacedRoomItem>,
    val activity: PetActivity,
    val steps: List<Step>,           // coreografia em curso
    val nudge: String?,              // convite gentil (FR-113)
)
```

## Início (`feature/home/PetSummaryCard`)

`PixelScene(crop = faixa do chão)` com o bichinho ativo parado + nome, nível e barra de XP
(FR-118). Sem coreografia; respeita redução de movimento.

## Cabeçalhos com desenho (FR-130)

| Tela | `headerArt` |
|---|---|
| Diário | `Reference.Galhadas` |
| Séries (aba Séries de Filmes e Séries) | `Reference.Coral`; nenhum outro coral em repouso na tela |
| Boas-vindas | `Reference.Elfo` (corpo da tela, não cabeçalho) |
| Estados vazios | `Reference.Lua` via `NightEmptyState` |
