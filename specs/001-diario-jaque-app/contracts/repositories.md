# Contrato: repositórios (`app/core/data`)

ViewModels dependem apenas destas interfaces (nunca de DAOs). Leituras são `Flow` e reemitem a
cada mudança no banco; escritas são `suspend` e **atômicas** (uma transação Room cobre a escrita
do hábito, a concessão de XP e os desbloqueios). Toda escrita que concede XP devolve
`RewardOutcome` para a UI mostrar feedback gentil.

```kotlin
data class RewardOutcome(val decision: RewardDecision, val totalXp: Int,
                         val newPets: List<PetId>, val newItems: List<ItemId>)
```

## SettingsRepository (DataStore)

```kotlin
val settings: Flow<AppSettings>          // waterGoalMl, themeMode, activePetId
suspend fun setThemeMode(mode: ThemeMode)
suspend fun setWaterGoal(ml: Int): Result<Unit>   // falha fora de 250..10000
suspend fun setActivePet(id: PetId): Result<Unit> // falha se bloqueado
```

## MedicationRepository

```kotlin
fun dosesFor(date: LocalDate): Flow<List<DoseItem>>   // nome, horário, taken, canMark
suspend fun create(name: String, schedule: ScheduleInput): Result<Long>
suspend fun update(id: Long, name: String, schedule: ScheduleInput): Result<Unit> // versiona agenda
suspend fun delete(id: Long)                           // deleted_at; histórico preservado
suspend fun setTaken(medId: Long, date: LocalDate, time: LocalTime, taken: Boolean): RewardOutcome?
```

## WaterRepository

```kotlin
fun day(date: LocalDate): Flow<WaterDay>               // total, goal, percent
fun history(): Flow<List<WaterDay>>                     // mais recente primeiro
suspend fun add(date: LocalDate, ml: Int): RewardOutcome?   // ml ∈ {200, 400}
suspend fun remove(date: LocalDate): Unit                    // −200, nunca XP
```

## MealRepository

```kotlin
fun history(day: LocalDate?): Flow<List<MealDayGroup>>  // agrupado por dia, ordenado por hora
suspend fun save(input: MealInput): Result<RewardOutcome?>  // XP só na criação com data de hoje
suspend fun delete(id: Long): UndoToken
suspend fun undo(token: UndoToken)
```

## MediaRepository

```kotlin
fun items(query: MediaQuery): Flow<List<MediaItem>>
suspend fun save(input: MediaInput): Result<Long>       // valida, normaliza título
suspend fun setCoverFromGallery(id: Long, uri: Uri): Result<Unit>  // copia p/ filesDir/covers
suspend fun setCoverUrl(id: Long, url: String): Result<Unit>       // só http/https
suspend fun setRating(id: Long, rating: Int?)
suspend fun toggleFavorite(id: Long): Boolean
suspend fun delete(id: Long): UndoToken
suspend fun undo(token: UndoToken)
```

## DiaryRepository

```kotlin
fun entries(query: DiaryQuery): Flow<List<DiaryEntrySummary>>
fun daysWithEntries(month: YearMonth): Flow<Set<LocalDate>>
fun notebooks(): Flow<List<String>>
suspend fun saveNote(input: NoteInput): Result<RewardOutcome?>
suspend fun saveReminder(input: ReminderInput): Result<RewardOutcome?>  // (re)agenda alarme
suspend fun saveList(input: ListInput): Result<RewardOutcome?>
suspend fun setReminderCompleted(id: Long, done: Boolean): RewardOutcome?  // cancela alarme
suspend fun setItemDone(itemId: Long, done: Boolean): RewardOutcome?
suspend fun delete(id: Long): UndoToken                 // cancela alarme; undo reagenda
suspend fun undo(token: UndoToken)
```

## SelfCareRepository (coordenador de progresso)

Único ponto que escreve em `xp_grant`, `pet_state` (desbloqueio) e `unlocked_item`. Os outros
repositórios o chamam **dentro da própria transação**.

```kotlin
val progress: Flow<Progress>            // totalXp, level, progressInLevel, activePet, pets
suspend fun grant(source: XpSource, key: String, eventDate: LocalDate): RewardOutcome  // em transação
suspend fun care(action: CareAction): RewardOutcome    // aplica efeito sempre; XP conforme política
suspend fun applyDecay(now: Instant)                   // ON_START
suspend fun renamePet(id: PetId, name: String): Result<Unit>
suspend fun equip(petId: PetId, item: ItemId?, slot: Slot): Result<Unit>   // só liberados
suspend fun placeDecor(item: ItemId, x: Float?, y: Float?): Result<Unit>  // null = guardar
suspend fun markUnlockAnnounced(id: PetId)
```

## Garantias testáveis

1. Falha no meio de `setTaken` não deixa dose marcada sem XP nem XP sem dose.
2. Chamar `setTaken(true)` duas vezes para a mesma dose concede XP uma vez.
3. `history()`/`entries()` emitem novo valor após qualquer escrita relacionada.
4. Exclusão + `undo` dentro de 10 s restaura a linha idêntica (e o alarme/capa).
5. Reabrir o processo preserva tudo (teste instrumentado).
