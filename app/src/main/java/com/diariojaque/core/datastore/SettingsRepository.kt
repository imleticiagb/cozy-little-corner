package com.diariojaque.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.domain.water.WaterRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Preferências (data-model.md §7). Ficam em `files/datastore/`, incluído só na transferência direta. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val waterGoalMl: Int = WaterRules.DEFAULT_GOAL,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val activePetId: Int = 1,
    val catalogSeeded: Boolean = false,
    val exactAlarmHintShown: Boolean = false,
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val waterGoal = intPreferencesKey("water_goal_ml")
        val theme = stringPreferencesKey("theme_mode")
        val activePet = intPreferencesKey("active_pet_id")
        val seeded = booleanPreferencesKey("catalog_seeded")
        val exactAlarmHint = booleanPreferencesKey("exact_alarm_hint_shown")
    }

    val settings: Flow<AppSettings> = dataStore.data.map { p ->
        AppSettings(
            waterGoalMl = p[Keys.waterGoal] ?: WaterRules.DEFAULT_GOAL,
            themeMode = p[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.LIGHT,
            activePetId = p[Keys.activePet] ?: 1,
            catalogSeeded = p[Keys.seeded] ?: false,
            exactAlarmHintShown = p[Keys.exactAlarmHint] ?: false,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.theme] = mode.name }
    }

    /** Falha fora de 250..10 000 ml (FR-020). */
    suspend fun setWaterGoal(ml: Int): Result<Unit> {
        if (!WaterRules.isValidGoal(ml)) {
            return Result.failure(IllegalArgumentException("A meta deve ficar entre ${WaterRules.MIN_GOAL} e ${WaterRules.MAX_GOAL} ml."))
        }
        dataStore.edit { it[Keys.waterGoal] = ml }
        return Result.success(Unit)
    }

    /** Quem chama garante que o bichinho está desbloqueado (SelfCareRepository.setActivePet). */
    internal suspend fun writeActivePet(id: Int) {
        dataStore.edit { it[Keys.activePet] = id }
    }

    suspend fun markCatalogSeeded() {
        dataStore.edit { it[Keys.seeded] = true }
    }

    suspend fun markExactAlarmHintShown() {
        dataStore.edit { it[Keys.exactAlarmHint] = true }
    }
}
