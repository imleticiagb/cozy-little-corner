package com.diariojaque.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.domain.water.WaterRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Spec 004 data-model.md §2: o que o aparelho guarda da conta. Tudo começa desligado: a
 * sincronização e os três interruptores do que as amizades veem (FR-320, FR-330, SC-304).
 */
data class AccountPrefs(
    val nickname: String? = null,
    val friendCode: String? = null,
    val email: String? = null,
    val syncOn: Boolean = false,
    val syncMergedOnce: Boolean = false,
    val shareMusic: Boolean = false,
    val shareMedia: Boolean = false,
    val sharePet: Boolean = false,
    val pendingRequestsSeen: Int = 0,
)

/** As três partes que as amizades podem ver (spec 004 FR-320). */
enum class SharePart { MUSIC, MEDIA, PET }

/** Preferências (data-model.md §7). Ficam em `files/datastore/`, incluído só na transferência direta. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val waterGoalMl: Int = WaterRules.DEFAULT_GOAL,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val activePetId: Int = 1,
    val catalogSeeded: Boolean = false,
    val exactAlarmHintShown: Boolean = false,
    /**
     * Boas-vindas já vistas (FR-131). Quem atualizou da versão 1 (catálogo já semeado, sem a
     * chave) conta como visto; numa instalação nova a chave nasce falsa ao semear o catálogo.
     */
    val welcomeSeen: Boolean = false,
    /** Serviços online (spec 003 FR-200): chave ausente = desligado, inclusive em atualizações. */
    val onlineTmdb: Boolean = false,
    val onlineMusicBrainz: Boolean = false,
    /**
     * Contagem de músicas (spec 003 US3): só acontece com o "Acesso a notificações" dado pela
     * pessoa no Android; este interruptor permite pausar sem tirar o acesso. Ausente = ligado.
     */
    val listeningOn: Boolean = true,
    /** Conta (spec 004 data-model.md §2): cópia local do perfil; nulos = sem conta. */
    val account: AccountPrefs = AccountPrefs(),
) {
    fun isOnline(service: OnlineService): Boolean = when (service) {
        OnlineService.TMDB -> onlineTmdb
        OnlineService.MUSICBRAINZ -> onlineMusicBrainz
    }
}

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val waterGoal = intPreferencesKey("water_goal_ml")
        val theme = stringPreferencesKey("theme_mode")
        val activePet = intPreferencesKey("active_pet_id")
        val seeded = booleanPreferencesKey("catalog_seeded")
        val exactAlarmHint = booleanPreferencesKey("exact_alarm_hint_shown")
        val welcomeSeen = booleanPreferencesKey("welcome_seen")
        val onlineTmdb = booleanPreferencesKey("online_tmdb")
        val onlineMusicBrainz = booleanPreferencesKey("online_musicbrainz")
        val listeningOn = booleanPreferencesKey("listening_on")
        val nickname = stringPreferencesKey("account_nickname")
        val friendCode = stringPreferencesKey("account_friend_code")
        val email = stringPreferencesKey("account_email")
        val syncOn = booleanPreferencesKey("sync_on")
        val syncMerged = booleanPreferencesKey("sync_merged_once")
        val shareMusic = booleanPreferencesKey("share_music")
        val shareMedia = booleanPreferencesKey("share_media")
        val sharePet = booleanPreferencesKey("share_pet")
        val requestsSeen = intPreferencesKey("pending_requests_seen")
        val accountKeys = listOf(nickname, friendCode, email, syncOn, syncMerged, shareMusic, shareMedia, sharePet, requestsSeen)

        fun share(part: SharePart) = when (part) {
            SharePart.MUSIC -> shareMusic
            SharePart.MEDIA -> shareMedia
            SharePart.PET -> sharePet
        }

        fun online(service: OnlineService) = when (service) {
            OnlineService.TMDB -> onlineTmdb
            OnlineService.MUSICBRAINZ -> onlineMusicBrainz
        }
    }

    val settings: Flow<AppSettings> = dataStore.data.map { p ->
        AppSettings(
            waterGoalMl = p[Keys.waterGoal] ?: WaterRules.DEFAULT_GOAL,
            themeMode = p[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.LIGHT,
            activePetId = p[Keys.activePet] ?: 1,
            catalogSeeded = p[Keys.seeded] ?: false,
            exactAlarmHintShown = p[Keys.exactAlarmHint] ?: false,
            welcomeSeen = p[Keys.welcomeSeen] ?: (p[Keys.seeded] == true),
            onlineTmdb = p[Keys.onlineTmdb] ?: false,
            onlineMusicBrainz = p[Keys.onlineMusicBrainz] ?: false,
            listeningOn = p[Keys.listeningOn] ?: true,
            account = AccountPrefs(
                nickname = p[Keys.nickname],
                friendCode = p[Keys.friendCode],
                email = p[Keys.email],
                syncOn = p[Keys.syncOn] ?: false,
                syncMergedOnce = p[Keys.syncMerged] ?: false,
                shareMusic = p[Keys.shareMusic] ?: false,
                shareMedia = p[Keys.shareMedia] ?: false,
                sharePet = p[Keys.sharePet] ?: false,
                pendingRequestsSeen = p[Keys.requestsSeen] ?: 0,
            ),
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

    /** Na primeira semeadura a chave das boas-vindas nasce falsa: a tela ainda vai aparecer. */
    suspend fun markCatalogSeeded() {
        dataStore.edit {
            it[Keys.seeded] = true
            if (it[Keys.welcomeSeen] == null) it[Keys.welcomeSeen] = false
        }
    }

    suspend fun markWelcomeSeen() {
        dataStore.edit { it[Keys.welcomeSeen] = true }
    }

    suspend fun markExactAlarmHintShown() {
        dataStore.edit { it[Keys.exactAlarmHint] = true }
    }

    /** Liga ou desliga um serviço online; vale na hora (FR-201). */
    suspend fun setOnline(service: OnlineService, enabled: Boolean) {
        dataStore.edit { it[Keys.online(service)] = enabled }
    }

    /** Pausa ou retoma a contagem de músicas sem mexer no acesso do Android. */
    suspend fun setListeningOn(on: Boolean) {
        dataStore.edit { it[Keys.listeningOn] = on }
    }

    /** Guarda a cópia local do perfil ao entrar ou ao trocar o apelido (spec 004 FR-302–FR-304). */
    suspend fun setAccountProfile(nickname: String, friendCode: String, email: String?) {
        dataStore.edit {
            it[Keys.nickname] = nickname
            it[Keys.friendCode] = friendCode
            if (email != null) it[Keys.email] = email else it.remove(Keys.email)
        }
    }

    suspend fun setNickname(nickname: String) {
        dataStore.edit { it[Keys.nickname] = nickname }
    }

    suspend fun setShare(part: SharePart, on: Boolean) {
        dataStore.edit { it[Keys.share(part)] = on }
    }

    suspend fun setSyncOn(on: Boolean) {
        dataStore.edit { it[Keys.syncOn] = on }
    }

    suspend fun markSyncMerged(merged: Boolean) {
        dataStore.edit { it[Keys.syncMerged] = merged }
    }

    suspend fun setPendingRequestsSeen(count: Int) {
        dataStore.edit { it[Keys.requestsSeen] = count }
    }

    /** Ao sair ou excluir a conta: apaga só as chaves da conta; o resto fica (FR-301). */
    suspend fun clearAccount() {
        dataStore.edit { prefs -> Keys.accountKeys.forEach { prefs.remove(it) } }
    }
}
