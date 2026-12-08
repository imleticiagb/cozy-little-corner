package com.diariojaque.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.BottomBarItem
import com.diariojaque.core.theme.components.SketchBottomBar
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.QuickFilter
import com.diariojaque.feature.diary.DiaryEntryEditScreen
import com.diariojaque.feature.diary.DiaryScreen
import com.diariojaque.feature.home.HomeActions
import com.diariojaque.feature.home.HomeScreen
import com.diariojaque.feature.house.DecorateScreen
import com.diariojaque.feature.house.HouseActions
import com.diariojaque.feature.house.HouseScreen
import com.diariojaque.feature.house.PetCollectionScreen
import com.diariojaque.feature.media.MediaEditScreen
import com.diariojaque.feature.media.MediaScreen
import com.diariojaque.feature.settings.CreditsScreen
import com.diariojaque.feature.settings.SettingsScreen
import com.diariojaque.feature.welcome.WelcomeScreen
import com.diariojaque.feature.wellness.meals.MealEditScreen
import com.diariojaque.feature.wellness.meals.MealsScreen
import com.diariojaque.feature.wellness.medication.MedicationEditScreen
import com.diariojaque.feature.wellness.medication.MedicationsScreen
import com.diariojaque.feature.wellness.water.WaterHistoryScreen
import com.diariojaque.feature.wellness.water.WaterScreen
import java.time.LocalDate

private data class TopLevel(val route: Any, val item: BottomBarItem)

private val topLevels = listOf(
    TopLevel(Home, BottomBarItem("Início", R.drawable.ic_home)),
    TopLevel(Media, BottomBarItem("Séries", R.drawable.ic_series)),
    TopLevel(Diary(), BottomBarItem("Diário", R.drawable.ic_diary)),
    TopLevel(House, BottomBarItem("Casinha", R.drawable.ic_house)),
)

/** Navega para uma das quatro áreas sem empilhar repetidos e restaurando o estado (contracts/navigation.md). */
fun NavHostController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Grafo de navegação com crossfade de 300 ms e sem deslize lateral (FR-008). A barra inferior
 * aparece nas quatro áreas principais.
 */
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    deepLinkEntryId: Long? = null,
    onDeepLinkHandled: () -> Unit = {},
    /** Primeiro uso: começa pelas boas-vindas (FR-131). */
    startWithWelcome: Boolean = false,
    /** Chamado no "Começar" das boas-vindas, para gravar que já foram vistas. */
    onWelcomeDone: () -> Unit = {},
) {
    val motion = SketchTheme.motion
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val selected = when {
        destination == null -> 0
        destination.hasRoute<Home>() -> 0
        destination.hasRoute<Media>() -> 1
        destination.hasRoute<Diary>() -> 2
        destination.hasRoute<House>() -> 3
        else -> -1
    }

    // Toque na notificação de lembrete: abre o registro (contracts/navigation.md, FR-051d).
    LaunchedEffect(deepLinkEntryId) {
        if (deepLinkEntryId != null) {
            navController.navigateTopLevel(Diary())
            navController.navigate(DiaryEntryEdit(deepLinkEntryId, DiaryEntryType.REMINDER.name))
            onDeepLinkHandled()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = if (startWithWelcome) Welcome else Home,
                enterTransition = { fadeIn(motion.tabCrossfade()) },
                exitTransition = { fadeOut(motion.tabCrossfade()) },
                popEnterTransition = { fadeIn(motion.tabCrossfade()) },
                popExitTransition = { fadeOut(motion.tabCrossfade()) },
            ) {
                composable<Welcome> {
                    WelcomeScreen(onStart = {
                        onWelcomeDone()
                        navController.navigate(Home) { popUpTo<Welcome> { inclusive = true } }
                    })
                }
                composable<Home> {
                    HomeScreen(
                        HomeActions(
                            openSettings = { navController.navigate(Settings) },
                            openMedications = { navController.navigate(Medications()) },
                            openWater = { navController.navigate(Water()) },
                            openMeals = { navController.navigate(Meals(day = LocalDate.now().toString())) },
                            openRemindersToday = {
                                navController.navigateTopLevel(Diary(day = LocalDate.now().toString(), filter = "REMINDERS"))
                            },
                            openHouse = { navController.navigateTopLevel(House) },
                            write = { navController.navigate(DiaryEntryEdit(type = DiaryEntryType.NOTE.name)) },
                        ),
                    )
                }
                composable<Settings> {
                    SettingsScreen(onBack = navController::popBackStack, onOpenCredits = { navController.navigate(Credits) })
                }
                composable<Credits> { CreditsScreen(onBack = navController::popBackStack) }
                composable<Medications> { entry ->
                    val route = entry.toRoute<Medications>()
                    MedicationsScreen(
                        onBack = navController::popBackStack,
                        onAdd = { navController.navigate(MedicationEdit()) },
                        onEdit = { navController.navigate(MedicationEdit(it)) },
                        initialDate = route.date?.let(LocalDate::parse),
                    )
                }
                composable<MedicationEdit> { entry ->
                    MedicationEditScreen(id = entry.toRoute<MedicationEdit>().id, onDone = { navController.popBackStack() })
                }
                composable<Water> { entry ->
                    WaterScreen(
                        onBack = navController::popBackStack,
                        onOpenHistory = { navController.navigate(WaterHistory) },
                        initialDate = entry.toRoute<Water>().date?.let(LocalDate::parse),
                    )
                }
                composable<WaterHistory> {
                    WaterHistoryScreen(
                        onBack = navController::popBackStack,
                        onOpenDay = { navController.navigate(Water(it.date.toString())) },
                    )
                }
                composable<Meals> { entry ->
                    MealsScreen(
                        onBack = navController::popBackStack,
                        onAdd = { navController.navigate(MealEdit()) },
                        onEdit = { navController.navigate(MealEdit(it)) },
                        initialDay = entry.toRoute<Meals>().day?.let(LocalDate::parse),
                    )
                }
                composable<MealEdit> { entry ->
                    MealEditScreen(id = entry.toRoute<MealEdit>().id, onDone = { navController.popBackStack() })
                }
                composable<Media> {
                    MediaScreen(onAdd = { navController.navigate(MediaEdit()) }, onEdit = { navController.navigate(MediaEdit(it)) })
                }
                composable<MediaEdit> { entry ->
                    MediaEditScreen(id = entry.toRoute<MediaEdit>().id, onDone = { navController.popBackStack() })
                }
                composable<Diary> { entry ->
                    val route = entry.toRoute<Diary>()
                    DiaryScreen(
                        onCreate = { navController.navigate(DiaryEntryEdit(type = it.name)) },
                        onOpen = { id, type -> navController.navigate(DiaryEntryEdit(id, type.name)) },
                        initialDay = route.day?.let(LocalDate::parse),
                        initialFilter = route.filter?.let { f -> QuickFilter.entries.firstOrNull { it.name == f } } ?: QuickFilter.ALL,
                    )
                }
                composable<DiaryEntryEdit> { entry ->
                    val route = entry.toRoute<DiaryEntryEdit>()
                    DiaryEntryEditScreen(
                        id = route.id,
                        type = DiaryEntryType.entries.firstOrNull { it.name == route.type } ?: DiaryEntryType.NOTE,
                        onDone = { navController.popBackStack() },
                    )
                }
                composable<House> {
                    HouseScreen(
                        HouseActions(
                            openCollection = { navController.navigate(PetCollection) },
                            openDecorate = { navController.navigate(Decorate) },
                        ),
                    )
                }
                composable<PetCollection> { PetCollectionScreen(onBack = navController::popBackStack) }
                composable<Decorate> { DecorateScreen(onBack = navController::popBackStack) }
            }
        }
        if (selected >= 0) {
            SketchBottomBar(
                items = topLevels.map { it.item },
                selectedIndex = selected,
                onSelect = { index -> navController.navigateTopLevel(topLevels[index].route) },
            )
        }
    }
}
