# Research: Bichinho estilo tamagotchi (Fase 0)

Decisões técnicas para a feature 002. Tudo o que não aparece aqui segue
`specs/001-diario-jaque-app/research.md`. Nenhuma dúvida técnica ficou em aberto: as três
dúvidas de produto foram resolvidas no `/speckit-clarify` (spec, seção Clarifications).

## R1. Como desenhar pixel art nítida no Compose

- **Decisão**: cada cena de pixel art é um único `Canvas` (`PixelScene`) que desenha recortes de
  `ImageBitmap` com `DrawScope.drawImage(image, srcOffset, srcSize, dstOffset, dstSize,
  filterQuality = FilterQuality.None)`. Todos os destinos são `IntOffset`/`IntSize` em pixels
  físicos, calculados como `coordenada_da_arte × escala_px`. As PNGs ficam em
  `res/drawable-nodpi/` e são carregadas com `ImageBitmap.imageResource`, sem redimensionamento
  pela densidade.
- **Escala**: o fator inteiro vem de `SceneScale.fit(larguraDisponivelPx, densidade)` (R4), e o
  tamanho em pixels físicos de 1 pixel da arte é `fator × densidade` arredondado para inteiro
  (`round(fator × density)`), para que nunca haja pixel "meio a meio".
- **Por quê**: `Image(painter)` com `ContentScale` aplica filtragem bilinear e escala
  fracionária; `drawImage` com `FilterQuality.None` e destinos inteiros dá o pixel duro que a
  constituição exige, e um único `Canvas` garante a mesma escala para quarto, bichinho e itens.
- **Alternativas**: `Image` + `FilterQuality.None` por camada (várias camadas acabam com
  arredondamentos diferentes); `AndroidView` com `ImageView` e `BitmapDrawable.isFilterBitmap =
  false` (sai do Compose sem ganho); pré-ampliar as PNGs no build (APK maior e escala fixa).

## R2. Empacotamento das artes

- **Decisão**: `tools/art/sync_pixel_art.py` copia de `art/` para
  `app/src/main/res/drawable-nodpi/` com nomes Android (`px_room_day`, `px_room_night`,
  `px_pet_cat`, `px_pet_hamster`, ..., `px_pack_toffeecraft_demo`, `px_pack_interior`,
  `px_plant_01_monstera`...). O script falha se um arquivo não tiver entrada em
  `art/README.md` (Princípio XIII). As 4 referências vão para `res/drawable-nodpi/ref_*.webp`
  (WebP com perda, qualidade 85, lado maior 720 px) para não pesar o APK.
- **Recortes**: as coordenadas de cada item dentro das folhas dos packs ficam em código, em
  `:domain` (`PixelAtlas`, só números) — não há ferramenta de atlas. Um teste confere que todo
  recorte cabe dentro das dimensões da folha (`PixelAtlasTest`, com as dimensões copiadas pelo
  script para um arquivo gerado `PixelSheetSizes.kt`).
- **R8/shrinker**: os recursos são referenciados por `R.drawable.*`, então o shrink de
  recursos os mantém; nenhum keep extra.
- **Alternativas**: `assets/` com leitura por caminho (perde a checagem de compilação de
  `R.drawable`); sprite sheets em VectorDrawable (inviável para pixel art).

## R3. Folhas de sprites e animação quadro a quadro

- **Decisão**: `SpriteSheet` (`:domain`) descreve cada folha: tamanho do quadro, e uma lista de
  `SpriteClip(kind, row, frames)`. `kind` é um enum fechado `ClipKind` (IDLE, IDLE_ALT, GROOM,
  WALK, SLEEP, PAW, JUMP, HAPPY, SCARED, CRY). A ToffeeCraft tem quadros de tamanhos
  diferentes (gatos 32×32 em linhas de 4, coelho 32×32 em 1 linha de 8, golden 64×64 em 1
  linha de 10); cada `SpriteSheet` declara o seu.
- **Relógio de quadros**: um `LaunchedEffect` por cena avança um contador a cada 125 ms
  (`delay(125)`), dentro de `repeatOnLifecycle(STARTED)` via
  `LocalLifecycleOwner` — o laço para quando a Casinha sai da tela ou o app vai para segundo
  plano (FR-115) e recomeça ao voltar. Com `LocalReducedMotion` verdadeiro, o laço nem
  começa e a cena mostra o quadro estático (FR-116).
- **Por quê**: 8 qps em degrau não precisa de `withFrameNanos`; `delay` gasta menos bateria e
  é determinístico em teste com `mainClock`.

## R4. Escala da cena (FR-104 a FR-106)

> **Atualização 2026-12-08**: com o quarto inteiro a 2×, o gato da Elthen (desenho de ~12 px)
> ficou pequeno demais. A Casinha passou a usar uma câmera a 4× que acompanha o bichinho
> (`Camera`, contracts/domain-rules.md); o cartão da Início usa a mesma câmera numa faixa de
> 44 px de altura. A regra abaixo continua valendo para a tela Decorar.

- **Decisão**: função pura `SceneScale.fit(availableWidthDp: Int, roomWidthPx: Int = 144):
  Int = max(2, availableWidthDp / roomWidthPx)`. Se a largura disponível não comportar 2×
  (< 288 dp), a telinha rola na horizontal dentro do aparelho em vez de reduzir a escala;
  na prática todos os retratos ≥ 320 dp de largura útil comportam 2× com o aparelho a
  16 dp das bordas.
- **Telinha**: 144 × 256 px da arte → 288 × 512 dp em 2×, 432 × 768 dp em 3×. O aparelho
  envolve a telinha; ações e necessidades ficam abaixo, numa coluna com rolagem vertical
  (texto grande nunca encolhe a cena).
- **Cartão da Início (FR-118)**: mesma `PixelScene`, recortando a faixa do chão do quarto
  (y 128–224 da arte, 144 × 96 px) com o bichinho no centro, escala 2×.

## R5. Dia e noite (FR-102, FR-103)

- **Decisão**: `DayPhase.of(time: LocalTime): DayPhase` em `:domain`
  (`DAY` se 06:00 ≤ t < 18:00, senão `NIGHT`) e `DayPhase.nextChange(now: LocalDateTime):
  LocalDateTime`. No app, `DayPhaseProvider` expõe um `Flow<DayPhase>` que:
  emite o valor atual; dorme até `nextChange` (no máximo 60 s por vez, para pegar mudanças de
  relógio); e também reemite ao receber `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED` e
  `ACTION_TIME_TICK` (receiver registrado só enquanto há coletor). Usa o `TodayProvider`
  existente (`() -> Clock` injetável), então os testes usam `MutableClock`.
- **Troca visual**: `Crossfade(phase, animationSpec = tween(300))`, ou troca direta com
  redução de movimento.

## R6. Coreografia das ações (FR-111, FR-119b)

- **Decisão**: máquina de estados pura `PetChoreographer` em `:domain`. Entrada: espécie
  (`SpriteSheet`), ação (`CareAction` ou `Celebrate`), estado atual. Saída: uma lista de
  `Step` (`ShowProp(BOWL|TOY)`, `WalkTo(point)`, `Play(clip, loops)`, `Hold(clip)`,
  `HideProp`). A resolução de animação passa por `ClipResolver.resolve(sheet, wanted)`, que
  aplica a ordem de substituição feliz → parado → quadro parado e **nunca** devolve
  `SCARED` nem `CRY` (FR-112). O app só executa os passos.
- **Interrupção**: nova ação descarta os passos restantes (caso de borda da spec).
- **Ocioso**: a cada 6–12 s parado (sorteio com `Random` injetado), toca uma variação
  (lambendo-se ou andando) se a folha tiver.
- **Pontos do quarto**: `RoomLayout` (constantes em px da arte): chão
  `x 8..136, y 140..248`, parede `x 8..136, y 16..124`, cama `(36, 170)`, tigela `(104, 226)`, brinquedo `(92, 206)`.
- **Teste**: tabela de `PetChoreographerTest` para as 13 espécies × 5 ações, verificando que
  nenhuma lista contém `SCARED`/`CRY` e que toda ação tem pelo menos um `Play` ou `Hold`
  (SC-108).

## R7. Migração do banco 1 → 2 (FR-119a, FR-123, FR-124a)

- **Decisão**: `MIGRATION_1_2` escrita à mão:
  1. `pet_state`: recria a tabela sem `equipped_head/neck/body` (o SQLite do API 26 não tem
     `DROP COLUMN`), copiando as linhas; nomes iguais ao nome padrão antigo da mesma posição
     passam a ser o nome padrão novo; nomes personalizados ficam; insere as linhas 11–13
     bloqueadas com necessidades em 75.
  2. `unlocked_item`: `UPDATE` com `CASE` troca os ids antigos de decoração e de roupa pelos
     ids novos (tabela em `data-model.md`), `kind` vira `ROOM`, e as posições das decorações
     colocadas são remapeadas da cena quadrada antiga para o chão do quarto novo
     (`x' = x`, `y' = 140/256 + y × 108/256`); itens vindos de roupas ficam guardados
     (`placed_* = NULL`).
- **Depois da migração**: `SelfCareRepository.reconcileUnlocks` (já existente) roda na
  abertura e libera o que o XP e o nível já cobrem, incluindo os bichinhos 11–13.
- **Teste**: `Migration1To2Test` instrumentado com `MigrationTestHelper` (banco v1 com roupas
  vestidas, decoração colocada, nome personalizado e nome padrão) e um teste Robolectric da
  função pura de mapeamento.

## R8. Ids estáveis dos bichinhos

- **Decisão**: `pet_id` continua sendo a posição 1–13 (FR-119a pede "mesma posição"); a
  ordem fixa é: 1 gato (Elthen), 2 hamster, 3 patinho, 4 gato malhado (ToffeeCraft), 5 ouriço,
  6 tartaruga, 7 coelho (ToffeeCraft), 8 sapo, 9 axolote, 10 golden retriever (ToffeeCraft),
  11 peixinho, 12 gato preto (ToffeeCraft), 13 cobra. Os bichinhos mais completos vêm cedo, e
  os 3 já desbloqueáveis por quem passou de 1350 XP ficam por último.

## R9. Desenhos de referência e boas-vindas (FR-130, FR-131)

- **Decisão**: componente `ReferenceDrawing(ref, modifier)` em `core/theme/components` com
  borda esfumada feita por `drawWithContent` + `BlendMode.DstIn` com gradiente radial do
  token `paper` para transparente; `contentDescription = null` e
  `Modifier.clearAndSetSemantics {}`. `NightEmptyState` passa a usar sempre a figura com a lua
  (o parâmetro `illustration` sai). `SketchScreen` ganha um slot opcional `headerArt`.
- **Boas-vindas**: nova chave DataStore `welcome_seen`. A tela aparece se `!welcome_seen &&
  !catalog_seeded` (quem atualiza não é "primeiro uso"); o botão grava `welcome_seen = true`.
  A rota `Welcome` é o `startDestination` condicional do `AppNavHost`.

## R10. Sem itálico (FR-132)

- **Decisão**: remover `cormorant_garamond_medium_italic.ttf` e a entrada `FontStyle.Italic`
  de `SketchTypography.kt`; nova regra em `:lint-rules` (`SerifItalicDetector`) que falha em
  qualquer `FontStyle.Italic` no módulo `:app`. Como só há uma fonte serifada, a regra proíbe
  itálico em geral, o que também atende a Nunito Sans (nenhum uso hoje).

## R11. Créditos (FR-140)

- **Decisão**: catálogo estático `ArtCredits` em `:domain` (autor, obra, endereço, licença
  resumida, nota de origem) e tela `CreditsScreen` em `feature/settings`. Endereços são texto
  selecionável, não links (nada abre sozinho; nada de rede).

## R12. Decoração nova (FR-120 a FR-124)

- **Decisão**: um catálogo só, `RoomCatalog` (`:domain`), com 24 itens: 12 por XP
  (4 iniciais e um a cada 200 XP, ids `room_xp_*`) e 12 por nível (2 no nível 1 e um por nível
  do 2 ao 11, ids `room_lv_*`). `ItemKind` passa a `ROOM` (o valor `WARDROBE` deixa de
  existir; `DECOR` é renomeado no banco pela migração). Itens com imagens de pessoas reais ou
  de marcas dos pôsteres do pack shubibubi ficam de fora (FR-133).
- **Arraste**: o `HouseScene` atual já arrasta itens com posição normalizada; a posição passa a
  ser relativa ao quarto (0..1 de 144 × 256) e é limitada à área do item (chão ou parede) pelo
  `RoomBounds.clamp(area, x, y)` puro.

## ADRs

- `docs/adr/0009-pixel-art-canvas.md`: R1–R4 (desenho, empacotamento, escala).
- `docs/adr/0010-migracao-colecao-pixel.md`: R7–R8 e R12 (migração 1→2, ids, catálogo do quarto).
