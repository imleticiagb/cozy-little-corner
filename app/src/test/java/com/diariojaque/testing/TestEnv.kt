package com.diariojaque.testing

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.diariojaque.core.data.CatalogSeeder
import com.diariojaque.core.data.DiaryRepository
import com.diariojaque.core.data.HomeSummaryRepository
import com.diariojaque.core.data.MediaRepository
import com.diariojaque.core.media.CoverStorage
import com.diariojaque.core.notifications.ReminderScheduler
import com.diariojaque.core.data.MealRepository
import com.diariojaque.core.data.MedicationRepository
import com.diariojaque.core.data.WaterRepository
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.database.AppDatabase
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** Relógio de teste que pode avançar. */
class MutableClock(var current: Instant, private val zoneId: ZoneId = ZoneOffset.UTC) : Clock() {
    override fun getZone(): ZoneId = zoneId
    override fun withZone(zone: ZoneId): Clock = MutableClock(current, zone)
    override fun instant(): Instant = current
    fun advance(duration: Duration) {
        current = current.plus(duration)
    }
}

/** Banco em memória, DataStore temporário e relógio controlado. */
class TestEnv(start: Instant = Instant.parse("2026-12-06T12:00:00Z")) {
    val today: java.time.LocalDate get() = time.todayDate()
    val context: Context = ApplicationProvider.getApplicationContext()
    val clock = MutableClock(start)
    val time = TodayProvider { clock }
    val db: AppDatabase = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .addCallback(com.diariojaque.core.database.SyncTriggers.callback).allowMainThreadQueries().build()
    private val file = File.createTempFile("settings", ".preferences_pb", context.cacheDir).also { it.delete() }
    val settings = SettingsRepository(
        PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { file },
    )
    val selfCare = SelfCareRepository(db, settings, time)
    val seeder = CatalogSeeder(db, settings, selfCare, time)
    val water = WaterRepository(db, settings, selfCare, time)
    val medications = MedicationRepository(db, selfCare, time)
    val meals = MealRepository(db, selfCare, time)
    val homeSummary = HomeSummaryRepository(db, medications, water, meals, selfCare, time)
    val covers = CoverStorage(context)
    val media = MediaRepository(db, covers, time)
    val albums = com.diariojaque.core.data.AlbumRepository(db, covers, time)
    val listeningArtDir = File(context.cacheDir, "listen_art_test_${System.nanoTime()}")
    val listening = com.diariojaque.core.listening.ListeningRepository(db, time, com.diariojaque.core.listening.ListeningArt(listeningArtDir))
    val reminders = ReminderScheduler(context, time::zone)
    val diary = DiaryRepository(db, selfCare, reminders, time)

    fun advance(duration: Duration) {
        clock.advance(duration)
        time.refresh()
    }

    fun close() {
        db.close()
        file.delete()
        listeningArtDir.deleteRecursively()
    }
}
