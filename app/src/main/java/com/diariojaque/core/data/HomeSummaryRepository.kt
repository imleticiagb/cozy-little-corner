package com.diariojaque.core.data

import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.time.TodayProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate

data class HomeSummary(
    val date: LocalDate,
    val doses: List<DoseItem>,
    val water: WaterDay,
    val mealCount: Int,
    val reminders: List<DiaryEntryEntity>,
    val progress: Progress,
) {
    val dosesTaken: Int get() = doses.count { it.taken }
    val nextPending: DoseItem? get() = doses.firstOrNull { !it.taken }
}

/** Resumo do dia para a tela inicial (FR-002, FR-004), recalculado na virada do dia. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeSummaryRepository(
    private val db: AppDatabase,
    private val medications: MedicationRepository,
    private val water: WaterRepository,
    private val meals: MealRepository,
    private val selfCare: SelfCareRepository,
    private val time: TodayProvider,
) {
    val summary: Flow<HomeSummary> = time.today.flatMapLatest { today ->
        combine(
            medications.dosesFor(today),
            water.day(today),
            meals.countOn(today),
            db.diaryDao().observeRemindersOn(today),
            selfCare.progress,
        ) { doses, waterDay, mealCount, reminders, progress ->
            HomeSummary(today, doses, waterDay, mealCount, reminders, progress)
        }
    }
}
