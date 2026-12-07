package com.diariojaque.testing

import androidx.compose.runtime.Composable
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.ListItemInput
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.meals.MealType
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.diary.DiaryScreen
import com.diariojaque.feature.diary.DiaryViewModel
import com.diariojaque.feature.home.HomeActions
import com.diariojaque.feature.home.HomeScreen
import com.diariojaque.feature.home.HomeViewModel
import com.diariojaque.feature.house.DecorateScreen
import com.diariojaque.feature.house.HouseScreen
import com.diariojaque.feature.house.HouseViewModel
import com.diariojaque.feature.house.PetCollectionScreen
import com.diariojaque.feature.house.WardrobeScreen
import com.diariojaque.feature.media.MediaScreen
import com.diariojaque.feature.media.MediaViewModel
import com.diariojaque.feature.settings.SettingsScreen
import com.diariojaque.feature.settings.SettingsViewModel
import com.diariojaque.feature.wellness.meals.MealsScreen
import com.diariojaque.feature.wellness.meals.MealsViewModel
import com.diariojaque.feature.wellness.medication.MedicationsScreen
import com.diariojaque.feature.wellness.medication.MedicationsViewModel
import com.diariojaque.feature.wellness.water.WaterScreen
import com.diariojaque.feature.wellness.water.WaterViewModel
import kotlinx.coroutines.runBlocking
import java.time.LocalTime

/** Uma tela pronta para teste: nome, condição de carregada e conteúdo. */
class CatalogScreen(val name: String, val ready: () -> Boolean, val content: @Composable () -> Unit)

/** Preenche o banco com um dia típico e devolve as telas principais do app. */
fun TestEnv.typicalDayScreens(): List<CatalogScreen> {
    runBlocking {
        seeder.seedIfNeeded()
        val id = medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0), LocalTime.of(20, 0)), today, null)).getOrThrow()
        medications.setTaken(id, today, LocalTime.of(8, 0), true)
        repeat(3) { water.add(today, 200) }
        meals.save(MealInput(description = "Pão com manteiga", type = MealType.BREAKFAST, date = today, time = LocalTime.of(8, 0)))
        media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, status = WatchStatus.WATCHING, season = 1, episode = 7, rating = 4, favorite = true))
        diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Sonho com o mar", body = "Uma casa de vidro na areia.", notebook = "Sonhos"))
        diary.save(DiaryInput(type = DiaryEntryType.LIST, title = "Mercado", items = listOf(ListItemInput(text = "Pão"))))
        diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Ligar para a vó", date = today, time = LocalTime.of(18, 0)))
    }
    val home = HomeViewModel(homeSummary, water, time)
    val waterVm = WaterViewModel(water, time)
    val meds = MedicationsViewModel(medications, time)
    val mealsVm = MealsViewModel(meals)
    val mediaVm = MediaViewModel(media)
    val diaryVm = DiaryViewModel(diary, time)
    val house = HouseViewModel(selfCare, time)
    val settingsVm = SettingsViewModel(settings)
    return listOf(
        CatalogScreen("Início", { home.summary.value != null }) { HomeScreen(HomeActions(), home) },
        CatalogScreen("Água", { waterVm.day.value.totalMl > 0 }) { WaterScreen({}, {}, viewModel = waterVm) },
        CatalogScreen("Medicamentos", { meds.doses.value?.isNotEmpty() == true }) { MedicationsScreen({}, {}, {}, viewModel = meds) },
        CatalogScreen("Refeições", { mealsVm.groups.value?.isNotEmpty() == true }) { MealsScreen({}, {}, {}, viewModel = mealsVm) },
        CatalogScreen("Séries", { mediaVm.items.value?.isNotEmpty() == true }) { MediaScreen({}, {}, mediaVm) },
        CatalogScreen("Diário", { diaryVm.entries.value?.size == 3 }) { DiaryScreen({}, { _, _ -> }, viewModel = diaryVm) },
        CatalogScreen("Casinha", { house.progress.value?.activePet != null }) { HouseScreen(viewModel = house) },
        CatalogScreen("Coleção", { house.progress.value != null }) { PetCollectionScreen({}, house) },
        CatalogScreen("Guarda-roupa", { house.progress.value != null }) { WardrobeScreen({}, house) },
        CatalogScreen("Decorar", { house.progress.value != null }) { DecorateScreen({}, house) },
        CatalogScreen("Configurações", { true }) { SettingsScreen({}, settingsVm) },
    )
}
