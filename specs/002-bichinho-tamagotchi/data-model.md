# Data Model: Bichinho estilo tamagotchi (Fase 1)

Mudanças sobre `specs/001-diario-jaque-app/data-model.md`. O que não aparece aqui continua
igual. Banco: versão **1 → 2** (`MIGRATION_1_2`, research.md §R7).

## 1. Banco (Room)

### `pet_state` — PetStateEntity (alterada)

| Campo | Tipo | Mudança |
|---|---|---|
| pet_id | INTEGER PK | agora 1–13 (posição na coleção, research.md §R8) |
| name | TEXT | nome padrão antigo da mesma posição → nome padrão novo; nome personalizado fica |
| unlocked_at, unlock_announced | | sem mudança |
| mood, hunger, affection, rest, decay_anchor_at | | sem mudança; linhas 11–13 nascem com 75 |
| ~~equipped_head, equipped_neck, equipped_body~~ | | **removidas** (FR-124a) |

### `unlocked_item` — UnlockedItemEntity (alterada)

| Campo | Tipo | Mudança |
|---|---|---|
| item_id | TEXT PK | ids antigos `decor_*`/`wardrobe_*` → `room_xp_*`/`room_lv_*` (tabela §3) |
| kind | TEXT enum `ItemKind` | `ROOM` (valores `WARDROBE` e `DECOR` deixam de existir) |
| unlocked_at | INTEGER | sem mudança |
| placed_x, placed_y | REAL? | fração 0..1 da largura (144 px) e da altura (256 px) do **quarto**; limitada à área do item (`RoomLayout.floor` ou `RoomLayout.wall`); igual para dia e noite (FR-122). Decoração colocada antes: `RoomBounds.fromLegacySquare` (`x' = x`, `y' = 140/256 + y × 108/256`) e, se o item novo for de parede, `RoomBounds.clamp(WALL, …)`. Itens vindos de roupas: `NULL` (guardados) |

Regras de validação:
- Um item só pode ter posição se estiver desbloqueado (linha existe).
- Posição fora da área do item é corrigida para o ponto válido mais próximo
  (`RoomBounds.clamp(area, x, y)`) antes de
  gravar (caso de borda da spec).

`xp_grant` não muda. Nenhum XP é criado, alterado ou apagado pela migração (FR-119a, FR-124a).

## 2. DataStore (`settings`)

| Chave | Tipo | Padrão | Mudança |
|---|---|---|---|
| `active_pet_id` | Int | 1 | sem mudança (posição se mantém) |
| `welcome_seen` | Boolean | false | **nova**; a tela de boas-vindas aparece se `!welcome_seen && !catalog_seeded` (FR-131) |

## 3. Catálogos estáticos (`:domain`)

### Bichinhos (`PetCatalog`, substitui `UnlockCatalog.pets`) — FR-119

| # | Nome padrão | Espécie | Folha | XP | Nome antigo (posição) |
|---|---|---|---|---|---|
| 1 | Musgo | gato | Elthen `cat-sprite-sheet.png` | 0 | Musgo |
| 2 | Lume | hamster | `bichinhos/hamster.png` | 150 | Lume |
| 3 | Nanquim | patinho | `bichinhos/patinho.png` | 300 | Nanquim |
| 4 | Orvalho | gato malhado | ToffeeCraft `FreeCats.png` | 450 | Orvalho |
| 5 | Bruma | ouriço | `bichinhos/ourico.png` | 600 | Bruma |
| 6 | Cardo | tartaruga | `bichinhos/tartaruga.png` | 750 | Cardo |
| 7 | Lírio | coelho | ToffeeCraft `FreeBunny.png` | 900 | Lírio |
| 8 | Sereno | sapo | `bichinhos/sapo.png` | 1050 | Sereno |
| 9 | Ninho | axolote | `bichinhos/axolote.png` | 1200 | Ninho |
| 10 | Aurora | golden retriever | ToffeeCraft `GoldenRetriver.png` | 1350 | Aurora |
| 11 | Seixo | peixinho | `bichinhos/peixinho.png` | 1500 | — |
| 12 | Breu | gato preto | ToffeeCraft `FreeCats2.png` | 1650 | — |
| 13 | Ramo | cobra | `bichinhos/cobra.png` | 1800 | — |

Os nomes padrão 1–10 continuam os mesmos, então a regra "nome padrão antigo → nome padrão
novo" da migração não muda nenhum nome hoje; ela existe para o caso de a lista mudar.

### Folhas de sprites (`SpriteSheets`) — FR-110, FR-111, FR-119b

| Folha | Quadro | Linhas (kind × quadros) |
|---|---|---|
| Gato (Elthen) | 32 × 32 | IDLE 4, IDLE_ALT 4, GROOM 4, GROOM 4, WALK 8, WALK 8, SLEEP 4, PAW 6, JUMP 7, SCARED 8 |
| 8 do pacote `bichinhos_sprites` | 32 × 32 | IDLE 4, WALK 6, SLEEP 4, HAPPY 4 |
| ToffeeCraft gatos | 64 × 64 | IDLE 4, CRY 2, SLEEP 4 (a folha preta ganha 4 px transparentes no topo para alinhar à grade) |
| ToffeeCraft coelho | 32 × 32 | WALK 8 (pulando; conferido na imagem) |
| ToffeeCraft golden | 64 × 64 | WALK 10 |

`SCARED` e `CRY` existem no modelo só para que o teste prove que nunca são escolhidos.

### Quarto (`RoomCatalog`, substitui `UnlockCatalog.decor` e `.wardrobe`) — FR-120, FR-121, FR-124

Por XP (4 iniciais e um a cada 200 XP):

| XP | id | Item | Pack | Substitui | Área |
|---|---|---|---|---|---|
| 0 | `room_xp_candles` | velas | shubibubi | `decor_moon_lamp` | chão |
| 0 | `room_xp_shelf` | prateleira baixa | shubibubi | `decor_notebook_stack` | chão |
| 0 | `room_xp_monstera` | monstera | Kelano 01 | `decor_plant_pot` | chão |
| 0 | `room_xp_rug` | tapete trançado | shubibubi | `decor_woven_rug` | chão |
| 200 | `room_xp_side_table` | mesinha | shubibubi | `decor_patch_cushion` | chão |
| 400 | `room_xp_chair` | cadeira | shubibubi | `decor_jar_shelf` | chão |
| 600 | `room_xp_rose_frame` | quadro de rosa | shubibubi | `decor_drawing_line` | parede |
| 800 | `room_xp_teacup_plant` | planta na xícara | Kelano 20 | `decor_steaming_cup` | chão |
| 1000 | `room_xp_pothos` | jiboia pendurada | Kelano 17 | `decor_leaf_mobile` | parede |
| 1200 | `room_xp_window_box` | floreira | Kelano 21 | `decor_rain_window` | parede |
| 1400 | `room_xp_yarn` | novelos | ToffeeCraft | `decor_yarn_basket` | chão |
| 1600 | `room_xp_macrame` | macramê | Kelano 18 | `decor_paper_lantern` | parede |

Por nível (2 no nível 1 e um por nível do 2 ao 11):

| Nível | id | Item | Pack | Substitui | Área |
|---|---|---|---|---|---|
| 1 | `room_lv_ranunculus` | ranúnculos | Kelano 15 | `wardrobe_flower_crown` | chão |
| 1 | `room_lv_heart_frame` | quadrinho de coração | ToffeeCraft | `wardrobe_knit_scarf` | parede |
| 2 | `room_lv_fern` | samambaia | Kelano 06 | `wardrobe_moss_sweater` | chão |
| 3 | `room_lv_mouse_toy` | ratinho de brinquedo | ToffeeCraft | `wardrobe_wool_hat` | chão |
| 4 | `room_lv_violet` | violeta | Kelano 13 | `wardrobe_blush_bow` | chão |
| 5 | `room_lv_cat_frame` | quadrinho de gato | ToffeeCraft | `wardrobe_mist_cape` | parede |
| 6 | `room_lv_bonsai` | bonsai | Kelano 10 | `wardrobe_leaf_sprig` | chão |
| 7 | `room_lv_bone_toy` | ossinho | ToffeeCraft | `wardrobe_dotted_scarf` | chão |
| 8 | `room_lv_kennel` | casinha | ToffeeCraft | `wardrobe_patch_vest` | chão |
| 9 | `room_lv_peace_lily` | lírio-da-paz | Kelano 12 | `wardrobe_moon_crown` | chão |
| 10 | `room_lv_rope_toy` | corda de brinquedo | ToffeeCraft | `wardrobe_silver_bell` | chão |
| 11 | `room_lv_cat_tower` | arranhador | ToffeeCraft | `wardrobe_feather_mantle` | chão |

Os ids da coluna "Substitui" são os de `UnlockCatalog.kt` (conferidos em 2026-12-08). A tabela
de equivalência fica em `RoomCatalog.legacyIds` e gera o SQL da migração; um teste confere que
todo id antigo tem um substituto.

Itens das ações (não são decoração, aparecem e somem): tigela azul com ração (Alimentar) e
novelo (Brincar), ambos da ToffeeCraft (FR-114). A cama da ToffeeCraft não é usada (o quarto
tem a sua).

### Créditos (`ArtCredits`) — FR-140

| Obra | Autor | Endereço | Origem |
|---|---|---|---|
| 2D Pixel Art Cat Sprites | Elthen's Pixel Art Shop | elthen.itch.io/2d-pixel-art-cat-sprites | pack |
| Pet Virtual Mobile Pixel Asset | ToffeeCraft | toffeecraft.itch.io/pet-virtual-mobile-pixel-asset | pack |
| Cozy Interior | shubibubi | shubibubi.itch.io/cozy-interior | pack |
| Cozy Houseplants | Kelano Studio | kelano-studio.itch.io/cozy-houseplants | pack |
| Quartos de dia e de noite | gerados por IA a pedido da autora | — | IA |
| 8 bichinhos (hamster a peixinho) | gerados por IA a pedido da autora | — | IA |
| Quatro desenhos de referência | origem desconhecida | — | desconhecida |

## 4. Estado só em memória

| Estado | Onde | Regra |
|---|---|---|
| `DayPhase` | `DayPhaseProvider` (Flow) | derivado da hora local; nunca gravado |
| `PetActivity` (parado, comendo, brincando, dormindo, celebrando) | `HouseViewModel` | perde-se ao sair; ao voltar, parado e acordado (caso de borda) |
| Passos da coreografia | `PetChoreographer` → `HouseViewModel` | nova ação descarta os passos restantes |

Transições de `PetActivity`:

```text
parado ──Alimentar──▶ comendo ──fim──▶ parado
parado ──Brincar────▶ brincando ──fim──▶ parado
parado ──Carinho────▶ celebrando ──fim──▶ parado
parado ──Dormir─────▶ dormindo ──outra ação / sair──▶ parado (ou a nova ação)
qualquer ──nova ação──▶ estado da nova ação
```
