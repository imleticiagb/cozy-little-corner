package com.diariojaque.core.data

import androidx.room.withTransaction
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.DiaryChecklistItemEntity
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.notifications.ReminderScheduler
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryFilter
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.domain.gamification.XpSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

data class ListItemInput(val id: Long? = null, val text: String, val done: Boolean = false)

data class DiaryInput(
    val id: Long? = null,
    val type: DiaryEntryType,
    val title: String,
    val body: String? = null,
    val notebook: String? = null,
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val items: List<ListItemInput> = emptyList(),
)

data class DiaryEntrySummary(
    val entry: DiaryEntryEntity,
    val itemCount: Int,
    val doneCount: Int,
    /** Itens da lista, em ordem (vazio para notas e lembretes). */
    val items: List<DiaryChecklistItemEntity> = emptyList(),
) {
    val completed: Boolean get() = DiaryFilter.isCompleted(entry.type, entry.completed, itemCount, doneCount)
}

data class DiaryEntryDetails(val entry: DiaryEntryEntity, val items: List<DiaryChecklistItemEntity>)

/**
 * Notas, lembretes e listas (FR-050 a FR-058; data-model.md §5). Agendamento dos lembretes
 * acompanha cada escrita (FR-051b).
 */
class DiaryRepository(
    private val db: AppDatabase,
    private val selfCare: SelfCareRepository,
    private val reminders: ReminderScheduler,
    private val time: TodayProvider,
) {
    private val dao = db.diaryDao()

    fun entries(query: DiaryQuery): Flow<List<DiaryEntrySummary>> =
        combine(dao.observeEntries(query.day), dao.observeVisibleItems()) { rows, items ->
            val byEntry = items.groupBy { it.entryId }
            rows.map { DiaryEntrySummary(it.entry, it.itemCount, it.doneCount, byEntry[it.entry.id].orEmpty()) }
                .filter { DiaryFilter.matches(query, it.entry.type, it.entry.effectiveDate, it.completed) }
        }

    fun daysWithEntries(month: YearMonth): Flow<Set<LocalDate>> =
        dao.observeDaysWithEntries(month.atDay(1), month.atEndOfMonth()).map { it.toSet() }

    fun notebooks(): Flow<List<String>> = dao.observeNotebooks()

    suspend fun details(id: Long): DiaryEntryDetails? {
        val entry = dao.entry(id) ?: return null
        if (entry.deletedAt != null) return null
        return DiaryEntryDetails(entry, dao.items(id))
    }

    /** Cria ou edita; XP na criação (até 5 por dia somando conclusões, FR-063). */
    suspend fun save(input: DiaryInput): Result<RewardOutcome?> {
        val title = input.title.trim()
        val error = when {
            title.isEmpty() -> if (input.type == DiaryEntryType.LIST) "Dê um nome à lista." else "Informe o título."
            title.length > DiaryFilter.MAX_TITLE_LENGTH -> "Use até ${DiaryFilter.MAX_TITLE_LENGTH} caracteres."
            input.time != null && input.date == null -> "Escolha a data do lembrete."
            input.items.any { it.text.trim().length > DiaryFilter.MAX_ITEM_LENGTH } -> "Itens com até ${DiaryFilter.MAX_ITEM_LENGTH} caracteres."
            else -> null
        }
        if (error != null) return Result.failure(IllegalArgumentException(error))
        val now = time.now()
        var saved: DiaryEntryEntity? = null
        val outcome = db.withTransaction {
            val existing = input.id?.let { dao.entry(it) }
            val createdDate = existing?.createdDate ?: time.todayDate()
            val entity = DiaryEntryEntity(
                id = existing?.id ?: 0,
                type = existing?.type ?: input.type,
                title = title,
                body = input.body?.trim()?.ifEmpty { null }.takeIf { input.type != DiaryEntryType.LIST },
                notebook = input.notebook?.trim()?.ifEmpty { null },
                date = input.date,
                time = input.time.takeIf { input.type == DiaryEntryType.REMINDER },
                createdDate = createdDate,
                effectiveDate = DiaryFilter.effectiveDate(input.date, createdDate),
                completed = existing?.completed ?: false,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            )
            val id = if (existing == null) dao.insert(entity) else entity.id.also { dao.update(entity) }
            if (entity.type == DiaryEntryType.LIST) replaceItems(id, input.items)
            saved = entity.copy(id = id)
            if (existing == null) selfCare.grant(XpSource.DIARY, "diary-create:$id", createdDate) else null
        }
        saved?.let { reminders.sync(it, now) }
        return Result.success(outcome)
    }

    suspend fun setReminderCompleted(id: Long, done: Boolean): RewardOutcome? {
        val now = time.now()
        var entry: DiaryEntryEntity? = null
        val outcome = db.withTransaction {
            val current = dao.entry(id) ?: return@withTransaction null
            entry = current.copy(completed = done, updatedAt = now).also { dao.update(it) }
            if (done) selfCare.grant(XpSource.DIARY, "diary-done:$id", time.todayDate()) else null
        }
        entry?.let { reminders.sync(it, now) }
        return outcome
    }

    suspend fun setItemDone(itemId: Long, done: Boolean): RewardOutcome? = db.withTransaction {
        val item = dao.item(itemId) ?: return@withTransaction null
        dao.updateItem(item.copy(done = done))
        if (done) selfCare.grant(XpSource.DIARY, "item-done:$itemId", time.todayDate()) else null
    }

    suspend fun delete(id: Long): UndoToken {
        dao.markDeleted(id, time.now())
        reminders.cancel(id)
        return UndoToken(id)
    }

    suspend fun undo(token: UndoToken) {
        dao.restore(token.id)
        dao.entry(token.id)?.let { reminders.sync(it, time.now()) }
    }

    /** Mantém os itens existentes (e o XP já dado a eles) e ajusta texto, ordem e estado. */
    private suspend fun replaceItems(entryId: Long, items: List<ListItemInput>) {
        val current = dao.items(entryId).associateBy { it.id }
        val keep = items.filter { it.text.isNotBlank() }
        // Reinsere com os mesmos ids: as chaves de XP "item-done:<id>" continuam valendo.
        dao.deleteItems(entryId)
        dao.insertItems(
            keep.mapIndexed { index, item ->
                DiaryChecklistItemEntity(
                    id = item.id?.takeIf { it in current } ?: 0,
                    entryId = entryId,
                    text = item.text.trim(),
                    position = index,
                    done = item.done,
                )
            },
        )
    }
}
