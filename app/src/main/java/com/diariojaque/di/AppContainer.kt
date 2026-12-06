package com.diariojaque.di

import android.content.Context
import com.diariojaque.core.data.CatalogSeeder
import com.diariojaque.core.data.DeletionPurger
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.datastore.settingsDataStore
import com.diariojaque.core.time.TodayProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Injeção de dependências manual (research.md §R15). Cada fase acrescenta aqui os repositórios
 * que cria; as telas recebem o contêiner pela fábrica do ViewModel.
 */
class AppContainer(
    val context: Context,
    val database: AppDatabase = AppDatabase.build(context),
    val time: TodayProvider = TodayProvider(),
) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settings = SettingsRepository(context.settingsDataStore)
    val selfCare = SelfCareRepository(database, settings, time)
    val seeder = CatalogSeeder(database, settings, selfCare, time)
    val purger = DeletionPurger(context, database)
}
