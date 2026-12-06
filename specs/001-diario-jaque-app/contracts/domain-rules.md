# Contrato: regras de domínio (`:domain`)

Funções puras, sem I/O e sem Android. Toda função recebe o tempo como parâmetro (`LocalDate`,
`Instant`) — nunca lê o relógio. Os exemplos abaixo são casos de teste obrigatórios.

## XpPolicy (FR-063 a FR-066)

```kotlin
enum class XpSource { DOSE, MEAL, DIARY, WATER, CARE_FEED, CARE_PET, CARE_SLEEP, CARE_PLAY }

data class XpGrantRecord(val source: XpSource, val sourceKey: String,
                         val localDate: LocalDate, val amount: Int, val grantedAt: Instant)

sealed interface RewardDecision {
    data class Grant(val amount: Int) : RewardDecision
    data class Denied(val reason: DenyReason, val nextAvailableAt: Instant?) : RewardDecision
}
enum class DenyReason { ALREADY_GRANTED, DAILY_LIMIT, COOLDOWN, NOT_TODAY }

object XpPolicy {
    fun decide(source: XpSource, sourceKey: String, eventDate: LocalDate, today: LocalDate,
               now: Instant, grantsToday: List<XpGrantRecord>,
               alreadyGrantedKeys: Set<String>): RewardDecision
}
```

| Fonte | XP | Limite | Exemplo |
|---|---|---|---|
| DOSE | 15 | 1 por chave; só `eventDate == today` | dose de ontem → `Denied(NOT_TODAY)` |
| MEAL | 15 | 5/dia | 6ª refeição → `Denied(DAILY_LIMIT)` |
| DIARY | 15 | 5/dia (criação + conclusões somadas) | |
| WATER | 10 | 4/dia; só adições em `today` | 5ª adição → `Denied(DAILY_LIMIT)` |
| CARE_* | 10 | 30 min por tipo; 6/dia somando os 4 tipos | 2º `CARE_FEED` em 20 min → `Denied(COOLDOWN, nextAvailableAt = +10 min)` |

Precedência das negações: `ALREADY_GRANTED` > `NOT_TODAY` > `DAILY_LIMIT` > `COOLDOWN`.

## LevelCalculator e UnlockCatalog (FR-066 a FR-071)

```kotlin
object LevelCalculator {
    fun level(totalXp: Int): Int                // 1 + totalXp / 100
    fun progressInLevel(totalXp: Int): Pair<Int, Int>  // (totalXp % 100, 100)
}
object UnlockCatalog {
    val pets: List<PetDef>; val wardrobe: List<WardrobeDef>; val decor: List<DecorDef>
    fun petsUnlockedAt(totalXp: Int): Set<PetId>          // 150 × (n − 1) ≤ XP
    fun wardrobeUnlockedAt(level: Int): Set<ItemId>
    fun decorUnlockedAt(totalXp: Int): Set<ItemId>
    fun newUnlocks(beforeXp: Int, afterXp: Int): Unlocks  // o que cruzou limiar nesta concessão
}
```

| XP | Nível | Bichinhos | Roupas | Decoração |
|---|---|---|---|---|
| 0 | 1 | 1 | 2 | 4 |
| 149 | 2 | 1 | 3 | 4 |
| 150 | 2 | 2 | 3 | 4 |
| 400 | 5 | 3 | 6 | 6 |
| 1350 | 14 | 10 | 12 | 10 |
| 1600 | 17 | 10 | 12 | 12 |

## CareAction e PetDecay (FR-061, FR-061a, FR-062)

```kotlin
data class PetVitals(val mood: Int, val hunger: Int, val affection: Int, val rest: Int)
enum class CareAction { FEED, PET, SLEEP, PLAY }

object CareRules { fun apply(v: PetVitals, a: CareAction): PetVitals }
// FEED hunger+25 · PET affection+20, mood+5 · SLEEP rest+30 · PLAY mood+20 · teto 100

object PetDecay {
    data class Result(val vitals: PetVitals, val newAnchor: Instant)
    fun apply(v: PetVitals, anchor: Instant, now: Instant): Result
}
```

| Vitals | Âncora → agora | Resultado |
|---|---|---|
| 75 em todos | 2 h 59 min | sem mudança; âncora igual |
| 75 em todos | 6 h 30 min | 65 em todos; âncora +6 h |
| 52 em todos | 9 h | 50 em todos (piso) |
| 40 (abaixo do piso por regra antiga) | 30 dias | 40 (decaimento nunca reduz abaixo de 50 nem reduz valores já abaixo) |
| qualquer | agora < âncora | sem mudança; âncora = agora |

## MedicationSchedule (FR-010a, FR-010b, FR-012)

```kotlin
data class ScheduleVersion(val validFrom: LocalDate, val validTo: LocalDate?, val daysMask: Int,
                           val times: List<LocalTime>, val startDate: LocalDate,
                           val endDate: LocalDate?)
object MedicationSchedule {
    fun dosesOn(date: LocalDate, versions: List<ScheduleVersion>,
                deletedOn: LocalDate?): List<LocalTime>
    fun canMark(date: LocalDate, today: LocalDate): Boolean   // date <= today
}
```

Exemplos: seg/qui às 08:00 → terça = `[]`; término 10/12 → 11/12 = `[]`, 10/12 = `[08:00]`;
versão nova a partir de hoje não altera ontem; excluído hoje → hoje e futuro = `[]`.

## WaterRules (FR-020 a FR-024)

`add(total, ml) = min(total + ml, 10000)`; `remove(total, 200) = max(total − 200, 0)`;
`isValidGoal(g) = g in 250..10000`; `percent(total, goal) = total * 100 / goal` (inteiro).

## DiaryFilter (FR-054 a FR-056)

```kotlin
enum class QuickFilter { ALL, NOTES, REMINDERS, LISTS, COMPLETED }
data class DiaryQuery(val quick: QuickFilter, val day: LocalDate?)
fun isCompleted(type, reminderCompleted, itemCount, doneCount): Boolean
```

`COMPLETED` = lembrete concluído ou lista com `itemCount > 0 && doneCount == itemCount`.

## MediaFilter e TextNormalizer (FR-039, FR-040)

`TextNormalizer.normalize("Mushishi — Ã") == "mushishi — a"` (NFD, remove marcas, minúsculas).
`MediaQuery(text, categories: Set, statuses: Set, onlyFavorites)`: conjuntos vazios = sem filtro;
dentro do conjunto = "ou"; entre critérios = "e".

## DateFormats (FR-001)

`DateFormats.longPtBr(LocalDate.of(2026, 12, 5)) == "sábado, 5 de dezembro de 2026"`.
