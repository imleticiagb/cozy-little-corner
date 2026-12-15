package com.diariojaque.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.diariojaque.core.database.dao.AlbumDao
import com.diariojaque.core.database.dao.DiaryDao
import com.diariojaque.core.database.dao.ListenDao
import com.diariojaque.core.database.dao.MealDao
import com.diariojaque.core.database.dao.MediaDao
import com.diariojaque.core.database.dao.MedicationDao
import com.diariojaque.core.database.dao.ProgressDao
import com.diariojaque.core.database.dao.WaterDao
import com.diariojaque.core.database.dao.SyncRefDao
import com.diariojaque.core.database.entity.SyncRefEntity
import com.diariojaque.core.database.entity.AlbumEntity
import com.diariojaque.core.database.entity.DiaryChecklistItemEntity
import com.diariojaque.core.database.entity.DiaryEntryEntity
import com.diariojaque.core.database.entity.ListenEntity
import com.diariojaque.core.database.entity.MealEntity
import com.diariojaque.core.database.entity.MediaItemEntity
import com.diariojaque.core.database.entity.MedicationEntity
import com.diariojaque.core.database.entity.MedicationLogEntity
import com.diariojaque.core.database.entity.MedicationScheduleEntity
import com.diariojaque.core.database.entity.PetStateEntity
import com.diariojaque.core.database.entity.UnlockedItemEntity
import com.diariojaque.core.database.entity.WaterLogEntity
import com.diariojaque.core.database.entity.XpGrantEntity

/**
 * Banco v5 (data-model.md; spec 004 data-model.md §1; spec 002 data-model.md §1; spec 003 data-model.md §1–2b). Toda mudança de esquema exige `Migration(n, n+1)` escrita à mão e
 * teste com `MigrationTestHelper`; `fallbackToDestructiveMigration` é proibido (Princípio IV).
 */
@Database(
    version = 5,
    exportSchema = true,
    entities = [
        MedicationEntity::class, MedicationScheduleEntity::class, MedicationLogEntity::class,
        WaterLogEntity::class, MealEntity::class, MediaItemEntity::class,
        DiaryEntryEntity::class, DiaryChecklistItemEntity::class,
        XpGrantEntity::class, PetStateEntity::class, UnlockedItemEntity::class,
        AlbumEntity::class, ListenEntity::class, SyncRefEntity::class,
    ],
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationDao(): MedicationDao
    abstract fun waterDao(): WaterDao
    abstract fun mealDao(): MealDao
    abstract fun mediaDao(): MediaDao
    abstract fun diaryDao(): DiaryDao
    abstract fun progressDao(): ProgressDao
    abstract fun albumDao(): AlbumDao
    abstract fun listenDao(): ListenDao
    abstract fun syncRefDao(): SyncRefDao

    companion object {
        const val NAME = "diario_jaque.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, Migration4To5 { System.currentTimeMillis() })
                .addCallback(SyncTriggers.callback)
                .build()
    }
}
