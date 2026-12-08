# Contrato: regras de domínio novas (`:domain`)

Funções puras, sem Android, testadas com JUnit 5. Completa
`specs/001-diario-jaque-app/contracts/domain-rules.md`; `CareRules`, `PetDecay`, `XpPolicy` e
`LevelCalculator` não mudam.

## DayPhase (FR-102, FR-103)

```kotlin
enum class DayPhase { DAY, NIGHT }
object DayPhases {
    fun of(time: LocalTime): DayPhase                       // DAY se 06:00 ≤ t < 18:00
    fun nextChange(now: LocalDateTime): LocalDateTime       // próxima 06:00 ou 18:00
}
```

| Hora | Fase | `nextChange` (mesmo dia salvo indicação) |
|---|---|---|
| 05:59:59 | NIGHT | 06:00 |
| 06:00:00 | DAY | 18:00 |
| 17:59:59 | DAY | 18:00 |
| 18:00:00 | NIGHT | 06:00 do dia seguinte |
| 00:00:00 | NIGHT | 06:00 |

## SceneScale (FR-104 a FR-106)

```kotlin
object SceneScale {
    const val ROOM_WIDTH_PX = 144; const val ROOM_HEIGHT_PX = 256; const val MIN = 2
    fun fit(availableWidthDp: Int): Int      // max(MIN, availableWidthDp / ROOM_WIDTH_PX)
}
```

| Largura disponível (dp) | Escala |
|---|---|
| 200 | 2 (rola na horizontal) |
| 288 | 2 |
| 431 | 2 |
| 432 | 3 |
| 600 | 4 |

## Camera (FR-105, FR-106; decisão de 2026-12-08)

```kotlin
object Camera {
    const val SCALE = 4; const val MIN_WIDTH = 64
    fun viewport(availableWidthDp: Int): Pair<Int, Int>   // largura = dp/4 (64..144), altura = 4/3 da largura (≤ 256)
    fun follow(pet: ArtPoint, width: Int, height: Int, petHeight: Int = 32): ArtRect  // centrada no bichinho, dentro do quarto
}
```

| Largura útil (dp) | Janela (px da arte) |
|---|---|
| 288 | 72 × 96 |
| 336 | 84 × 112 |
| 200 | 64 × 85 |
| 800 | 144 × 192 |

`SceneScale.fit` continua valendo onde o quarto aparece inteiro (tela Decorar).

## PetCatalog e RoomCatalog (FR-119, FR-121, FR-124)

```kotlin
object PetCatalog {
    val pets: List<PetDef>                       // 13, ordem de data-model.md §3
    fun unlockedAt(totalXp: Int): Set<PetId>     // 150 × (n − 1) ≤ XP
}
object RoomCatalog {
    val items: List<RoomItemDef>                 // 24: 12 por XP, 12 por nível
    val legacyIds: Map<String, String>           // id antigo → id novo (24 entradas)
    fun unlockedAt(totalXp: Int, level: Int): Set<ItemId>
}
object Unlocks { fun newUnlocks(beforeXp: Int, afterXp: Int): Unlocks }  // bichinhos + itens
```

| XP | Nível | Bichinhos | Itens por XP | Itens por nível | Total de itens |
|---|---|---|---|---|---|
| 0 | 1 | 1 | 4 | 2 | 6 |
| 150 | 2 | 2 | 4 | 3 | 7 |
| 1000 | 11 | 7 | 9 | 12 | 21 |
| 1600 | 17 | 11 | 12 | 12 | 24 |
| 1800 | 19 | 13 | 12 | 12 | 24 |

## SpriteSheet e ClipResolver (FR-111, FR-112, FR-119b)

```kotlin
enum class ClipKind { IDLE, IDLE_ALT, GROOM, WALK, SLEEP, PAW, JUMP, HAPPY, SCARED, CRY }
data class SpriteClip(val kind: ClipKind, val row: Int, val frames: Int)
data class SpriteSheet(val frameW: Int, val frameH: Int, val clips: List<SpriteClip>)

object ClipResolver {
    /** Clip pedido, ou HAPPY → IDLE → quadro 0 da primeira linha. Nunca SCARED nem CRY. */
    fun resolve(sheet: SpriteSheet, wanted: ClipKind): Resolved
}
sealed interface Resolved { data class Clip(val clip: SpriteClip): Resolved
                            data class Still(val row: Int, val frame: Int): Resolved }
```

| Folha | Pedido | Resultado |
|---|---|---|
| gato | GROOM | GROOM (linha 2) |
| hamster | GROOM | HAPPY |
| gato ToffeeCraft | HAPPY | IDLE |
| golden | SLEEP | Still(0, 0) (sem SLEEP, HAPPY nem IDLE) |
| qualquer | SCARED ou CRY | `IllegalArgumentException` (nunca pedido) |

## PetChoreographer (FR-111, FR-119b, casos de borda)

```kotlin
sealed interface Trigger { data class Care(val action: CareAction): Trigger; data object Celebrate: Trigger }
sealed interface Step {
    data class ShowProp(val prop: Prop): Step; data object HideProp: Step
    data class WalkTo(val point: ArtPoint): Step                 // usa WALK resolvido
    data class Play(val resolved: Resolved, val loops: Int): Step
    data class Hold(val resolved: Resolved): Step                 // até a próxima ação
}
object PetChoreographer {
    fun plan(sheet: SpriteSheet, trigger: Trigger, from: ArtPoint): List<Step>
    fun stillFrame(sheet: SpriteSheet, activity: PetActivity): Resolved.Still   // redução de movimento
}
```

| Bichinho | Gatilho | Passos |
|---|---|---|
| gato | Alimentar | ShowProp(BOWL), WalkTo(bowl), Play(GROOM, 1), HideProp |
| gato | Brincar | ShowProp(TOY), Play(PAW, 1), Play(JUMP, 1), HideProp |
| gato | Dormir | WalkTo(bed), Hold(SLEEP) |
| gato | Carinho | Play(GROOM, 1) |
| hamster | Carinho | Play(HAPPY, 1) |
| hamster | Brincar | ShowProp(TOY), Play(HAPPY, 1), HideProp |
| golden | Dormir | WalkTo(bed), Hold(Still) — parado ao lado da cama |
| qualquer | Celebrate | Play(JUMP ou HAPPY resolvido, 1) |

Propriedade testada para os 13 × 5: nenhum passo contém SCARED/CRY; todo plano tem ao menos
um `Play` ou `Hold`.

## RoomBounds (FR-122, caso de borda)

```kotlin
enum class RoomArea { FLOOR, WALL }
object RoomLayout { val floor: ArtRect; val wall: ArtRect; val bed: ArtPoint; val bowl: ArtPoint; val toy: ArtPoint }
object RoomBounds {
    fun clamp(area: RoomArea, x: Float, y: Float): Pair<Float, Float>   // frações 0..1 do quarto, dentro da área
    fun fromLegacySquare(x: Float, y: Float): Pair<Float, Float>  // migração 1→2
}
```

| Área | Entrada | `clamp` |
|---|---|---|
| FLOOR | (0,5; 0,8) | igual (já no chão) |
| FLOOR | (0,5; 0,1) | (0,5; 140/256) |
| FLOOR | (1,4; 0,9) | (136/144; 0,9) |
| WALL | (0,5; 0,8) | (0,5; 124/256) |
