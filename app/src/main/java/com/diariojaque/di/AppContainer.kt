package com.diariojaque.di

import android.content.Context
import android.os.SystemClock
import com.diariojaque.core.listening.ListeningArt
import com.diariojaque.core.listening.ListeningRecorder
import com.diariojaque.core.listening.ListeningRepository
import com.diariojaque.BuildConfig
import com.diariojaque.core.online.OnlineServices
import com.diariojaque.core.online.onlineHttpClient
import com.diariojaque.core.data.AlbumRepository
import com.diariojaque.core.data.CatalogSeeder
import com.diariojaque.core.data.DeletionPurger
import com.diariojaque.core.data.DiaryRepository
import com.diariojaque.core.data.MediaRepository
import com.diariojaque.core.media.CoverStorage
import com.diariojaque.core.notifications.ReminderScheduler
import com.diariojaque.core.data.HomeSummaryRepository
import com.diariojaque.core.data.MealRepository
import com.diariojaque.core.data.MedicationRepository
import com.diariojaque.core.data.WaterRepository
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.datastore.settingsDataStore
import com.diariojaque.core.time.DayPhaseProvider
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
    val dayPhase = DayPhaseProvider(time)
    val settings = SettingsRepository(context.settingsDataStore)
    val selfCare = SelfCareRepository(database, settings, time)
    val seeder = CatalogSeeder(database, settings, selfCare, time)
    val purger = DeletionPurger(context, database)
    val water = WaterRepository(database, settings, selfCare, time)
    val medications = MedicationRepository(database, selfCare, time)
    val meals = MealRepository(database, selfCare, time)
    val homeSummary = HomeSummaryRepository(database, medications, water, meals, selfCare, time)
    val covers = CoverStorage(context)
    val media = MediaRepository(database, covers, time)
    val albums = AlbumRepository(database, covers, time)
    val reminders = ReminderScheduler(context, time::zone)
    val diary = DiaryRepository(database, selfCare, reminders, time)

    /** Histórico local de músicas (spec 003 US3; ADR 0013): só no aparelho. */
    val listening = ListeningRepository(database, time, ListeningArt(java.io.File(context.filesDir, ListeningArt.DIR)))
    val listeningRecorder = ListeningRecorder(
        repository = listening,
        isOn = { settings.current().listeningOn },
        scope = appScope,
        elapsedMs = SystemClock::elapsedRealtime,
    )

    /** Serviços online opcionais (spec 003; ADR 0011): chaves só do build, nunca do repositório. */
    val online = OnlineServices(settings, onlineHttpClient(), BuildConfig.TMDB_TOKEN)

    /**
     * Conta e amizades (spec 004, ADR 0014): só existem com o `google-services.json` no build.
     * Sem ele, as versões indisponíveis garantem que nada sai do aparelho.
     */
    private val cloudPair by lazy { com.diariojaque.core.cloud.CloudFactory.create(context, BuildConfig.HAS_ACCOUNT) }
    val account: com.diariojaque.core.cloud.AccountGateway get() = cloudPair.first
    val cloud: com.diariojaque.core.cloud.CloudStore get() = cloudPair.second
}
