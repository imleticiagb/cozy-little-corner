package com.diariojaque.feature

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.ListItemInput
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.core.time.LocalDayPhase
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.meals.MealType
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.domain.medication.DaysMask
import com.diariojaque.domain.time.DayPhase
import com.diariojaque.feature.diary.DiaryScreen
import com.diariojaque.feature.diary.DiaryViewModel
import com.diariojaque.feature.home.HomeActions
import com.diariojaque.feature.home.HomeScreen
import com.diariojaque.feature.home.HomeViewModel
import com.diariojaque.feature.house.HouseScreen
import com.diariojaque.feature.house.HouseViewModel
import com.diariojaque.feature.media.MediaScreen
import com.diariojaque.feature.media.MediaViewModel
import com.diariojaque.feature.wellness.meals.MealsScreen
import com.diariojaque.feature.wellness.meals.MealsViewModel
import com.diariojaque.feature.wellness.medication.MedicationsScreen
import com.diariojaque.feature.wellness.medication.MedicationsViewModel
import com.diariojaque.feature.wellness.water.WaterHistoryScreen
import com.diariojaque.feature.wellness.water.WaterHistoryViewModel
import com.diariojaque.feature.wellness.water.WaterScreen
import com.diariojaque.feature.wellness.water.WaterViewModel
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.seedListens
import com.diariojaque.testing.awaitCondition
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Referências visuais das telas (T141, T142): cada tela com dados reais de teste nos temas
 * claro e escuro, e os estados vazios noturnos. Verificadas pelo `check`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreensScreenshotTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv(Instant.parse("2026-12-05T12:00:00Z"))

    @After
    fun tearDown() = env.close()

    private fun fill() = runBlocking {
        env.seeder.seedIfNeeded()
        val id = env.medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(8, 0), LocalTime.of(20, 0)), env.today, null)).getOrThrow()
        env.medications.setTaken(id, env.today, LocalTime.of(8, 0), true)
        repeat(6) { env.water.add(env.today, 200) }
        env.meals.save(MealInput(description = "Pão com manteiga", type = MealType.BREAKFAST, date = env.today, time = LocalTime.of(8, 0)))
        env.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, status = WatchStatus.WATCHING, season = 1, episode = 7, rating = 4, favorite = true))
        env.media.save(MediaInput(title = "Amélie", category = MediaCategory.MOVIE, status = WatchStatus.FINISHED, rating = 5, favorite = true))
        env.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Sonho com o mar", body = "Havia uma casa de vidro na areia.", notebook = "Sonhos"))
        env.diary.save(DiaryInput(type = DiaryEntryType.LIST, title = "Mercado", items = listOf(ListItemInput(text = "Pão", done = true), ListItemInput(text = "Mel"))))
        env.diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Ligar para a vó", date = env.today, time = LocalTime.of(18, 0)))
    }

    /** No tema escuro, Casinha e cartão aparecem com o quarto de noite (T040). */
    private fun shoot(
        name: String,
        mode: ThemeMode,
        ready: () -> Boolean,
        phase: DayPhase = DayPhase.DAY,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            SketchbookTheme(mode, reducedMotion = true) { CompositionLocalProvider(LocalDayPhase provides phase) { content() } }
        }
        compose.awaitCondition(10_000, ready)
        compose.onRoot().captureRoboImage("src/test/snapshots/screen_${name}_${mode.name.lowercase()}.png")
    }

    private fun screens(mode: ThemeMode) {
        fill()
        val home = HomeViewModel(env.homeSummary, env.water, env.time)
        val phase = if (mode == ThemeMode.DARK) DayPhase.NIGHT else DayPhase.DAY
        shoot("home", mode, { home.summary.value != null }, phase) { HomeScreen(HomeActions(), home) }
    }

    @Test fun homeLight() = screens(ThemeMode.LIGHT)

    @Test fun homeDark() = screens(ThemeMode.DARK)

    @Test
    fun waterDark() {
        fill()
        val vm = WaterViewModel(env.water, env.time)
        shoot("water", ThemeMode.DARK, { vm.day.value.totalMl == 1200 }) { WaterScreen({}, {}, viewModel = vm) }
    }

    @Test
    fun medicationsDark() {
        fill()
        val vm = MedicationsViewModel(env.medications, env.time)
        shoot("medications", ThemeMode.DARK, { vm.doses.value?.isNotEmpty() == true }) { MedicationsScreen({}, {}, {}, viewModel = vm) }
    }

    /** Spec 003 T032: Configurações com a seção "Serviços online" (histórico ligado, com o nome). */
    @Test
    fun settingsLight() {
        runBlocking { env.settings.setOnline(com.diariojaque.core.online.OnlineService.TMDB, true) }
        val vm = com.diariojaque.feature.settings.SettingsViewModel(
            env.settings, { true }, env.listening,
        ) { true }
        // Conta falsa e desconectada: a captura não depende de o google-services.json existir.
        val account = com.diariojaque.feature.account.AccountViewModel(
            com.diariojaque.testing.FakeAccountGateway(), com.diariojaque.testing.FakeCloudStore(com.diariojaque.testing.FakeCloudBackend()), env.settings,
        )
        shoot("settings", ThemeMode.LIGHT, { vm.state.value.onlineTmdb }) {
            com.diariojaque.feature.settings.SettingsScreen(onBack = {}, viewModel = vm, accountViewModel = account)
        }
    }

    /** Spec 004 T033: seção de conta com a pessoa conectada (apelido, código, amizades). */
    private fun accountSettings(name: String, mode: ThemeMode, signedIn: Boolean) {
        val backend = com.diariojaque.testing.FakeCloudBackend()
        val gateway = com.diariojaque.testing.FakeAccountGateway()
        if (signedIn) {
            runBlocking { env.settings.setAccountProfile("Leti", "ABCDEF12", "leti@example.com") }
            backend.profiles["uid-leti"] = com.diariojaque.core.cloud.Profile("uid-leti", "Leti", "ABCDEF12")
            backend.profiles["uid-amiga"] = com.diariojaque.core.cloud.Profile("uid-amiga", "Bia", "QRST2345")
            backend.requests += "uid-amiga" to "uid-leti"
            gateway.signInAs(com.diariojaque.core.cloud.Session("uid-leti", "leti@example.com", "Letícia"))
        }
        val account = com.diariojaque.feature.account.AccountViewModel(gateway, com.diariojaque.testing.FakeCloudStore(backend), env.settings)
        val settingsVm = com.diariojaque.feature.settings.SettingsViewModel(env.settings)
        shoot(name, mode, { !signedIn || account.ui.value.profile != null && account.pendingRequests.value == 1 }) {
            com.diariojaque.feature.settings.SettingsScreen(onBack = {}, viewModel = settingsVm, accountViewModel = account)
        }
    }

    @Test
    fun settingsAccountSignedOutLight() = accountSettings("settings_account_out", ThemeMode.LIGHT, signedIn = false)

    @Test
    fun settingsAccountLight() = accountSettings("settings_account", ThemeMode.LIGHT, signedIn = true)

    @Test
    fun settingsAccountDark() = accountSettings("settings_account", ThemeMode.DARK, signedIn = true)

    /** Spec 004 T041: Amizades com pedido recebido, enviado e uma amiga; Início com o cartão. */
    private fun friendsWorld(): Pair<com.diariojaque.testing.FakeAccountGateway, com.diariojaque.testing.FakeCloudBackend> {
        val backend = com.diariojaque.testing.FakeCloudBackend()
        val gateway = com.diariojaque.testing.FakeAccountGateway()
        runBlocking { env.settings.setAccountProfile("Leti", "ABCDEF12", "leti@example.com") }
        listOf("uid-leti" to "Leti", "uid-bia" to "Bia", "uid-carol" to "Carol", "uid-duda" to "Duda").forEachIndexed { i, (uid, nick) ->
            backend.profiles[uid] = com.diariojaque.core.cloud.Profile(uid, nick, "ABCDEF1$i")
        }
        backend.friendships += com.diariojaque.domain.social.PairId.of("uid-leti", "uid-bia")
        backend.requests += "uid-carol" to "uid-leti"
        backend.requests += "uid-leti" to "uid-duda"
        gateway.signInAs(com.diariojaque.core.cloud.Session("uid-leti", "leti@example.com", "Letícia"))
        return gateway to backend
    }

    private fun friends(mode: ThemeMode) {
        val (gateway, backend) = friendsWorld()
        val vm = com.diariojaque.feature.friends.FriendsViewModel(gateway, com.diariojaque.testing.FakeCloudStore(backend), env.settings)
        shoot("friends", mode, { vm.relations.value.friends.isNotEmpty() && vm.relations.value.received.isNotEmpty() }) {
            com.diariojaque.feature.friends.FriendsScreen(onBack = {}, viewModel = vm)
        }
    }

    @Test
    fun friendsLight() = friends(ThemeMode.LIGHT)

    @Test
    fun friendsDark() = friends(ThemeMode.DARK)

    @Test
    fun friendsEmptyLight() {
        val backend = com.diariojaque.testing.FakeCloudBackend()
        val gateway = com.diariojaque.testing.FakeAccountGateway()
        runBlocking { env.settings.setAccountProfile("Leti", "ABCDEF12", null) }
        gateway.signInAs(com.diariojaque.core.cloud.Session("uid-leti", null, "Letícia"))
        val vm = com.diariojaque.feature.friends.FriendsViewModel(gateway, com.diariojaque.testing.FakeCloudStore(backend), env.settings)
        shoot("friends_empty", ThemeMode.LIGHT, { vm.me.value != null }) {
            com.diariojaque.feature.friends.FriendsScreen(onBack = {}, viewModel = vm)
        }
    }

    @Test
    fun homeWithFriendLight() {
        fill()
        val (gateway, backend) = friendsWorld()
        val home = HomeViewModel(env.homeSummary, env.water, env.time)
        val friends = com.diariojaque.feature.friends.FriendsViewModel(gateway, com.diariojaque.testing.FakeCloudStore(backend), env.settings)
        shoot("home_friend", ThemeMode.LIGHT, { home.summary.value != null && friends.relations.value.friends.isNotEmpty() }) {
            HomeScreen(HomeActions(), home, friends)
        }
    }

    @Test
    fun nicknameSheetLight() {
        shoot("nickname_sheet", ThemeMode.LIGHT, { true }) {
            com.diariojaque.feature.account.NicknameSheet(draft = "Letícia", error = null, onChange = {}, onSave = {}, onDismiss = {})
        }
    }

    /** Spec 003 T042: cadastro de obra com resultados do TMDB e com o pedido de consentimento. */
    @Test
    fun mediaEditSearchLight() {
        runBlocking { env.settings.setOnline(com.diariojaque.core.online.OnlineService.TMDB, true) }
        val http = com.diariojaque.testing.FakeHttp { 200 to com.diariojaque.testing.fixture("tmdb_multi_mushishi.json") }
        val vm = com.diariojaque.feature.media.MediaEditViewModel(
            env.media, null, com.diariojaque.core.online.OnlineServices(env.settings, http.client, "token-falso"), env.settings,
        )
        vm.search?.onQueryChange("mushishi")
        shoot("media_edit_search", ThemeMode.LIGHT, { vm.search?.ui?.value?.results?.isNotEmpty() == true }) {
            com.diariojaque.feature.media.MediaEditScreen(id = null, onDone = {}, viewModel = vm)
        }
    }

    @Test
    fun mediaEditConsentDark() {
        val http = com.diariojaque.testing.FakeHttp()
        val vm = com.diariojaque.feature.media.MediaEditViewModel(
            env.media, null, com.diariojaque.core.online.OnlineServices(env.settings, http.client, "token-falso"), env.settings,
        )
        vm.search?.onFocus()
        shoot("media_edit_consent", ThemeMode.DARK, { vm.search?.ui?.value?.needsConsent == true }) {
            com.diariojaque.feature.media.MediaEditScreen(id = null, onDone = {}, viewModel = vm)
        }
    }

    /** Spec 003 T053 e T059: aba Música (álbuns, vazia, histórico) e cadastro de álbum. */
    private fun music(
        name: String,
        mode: ThemeMode,
        access: Boolean = true,
        listens: Boolean = false,
        view: com.diariojaque.feature.music.MusicView = com.diariojaque.feature.music.MusicView.PLAYED,
        ready: (com.diariojaque.feature.music.HistoryViewModel) -> Boolean,
    ) {
        if (listens) env.seedListens()
        val history = com.diariojaque.feature.music.HistoryViewModel(
            env.listening, env.settings,
            kotlinx.coroutines.flow.MutableStateFlow(if (listens) com.diariojaque.testing.playingIvy else null), env.time,
        ) { access }
        history.setView(view)
        shoot(name, mode, { ready(history) }) { com.diariojaque.feature.music.MusicScreen(viewModel = history) }
    }

    @Test
    fun musicEmptyLight() = music("music_empty", ThemeMode.LIGHT) { h -> h.days.value?.isEmpty() == true }

    @Test
    fun musicHistoryConsentLight() = music("music_history_consent", ThemeMode.LIGHT, access = false) { h -> h.days.value != null }

    @Test
    fun musicHistoryLight() = music("music_history", ThemeMode.LIGHT, listens = true) { h -> h.days.value?.isNotEmpty() == true }

    @Test
    fun musicHistoryDark() = music("music_history", ThemeMode.DARK, listens = true) { h -> h.days.value?.isNotEmpty() == true }

    @Test
    fun musicTopTracksLight() = music("music_top_tracks", ThemeMode.LIGHT, listens = true, view = com.diariojaque.feature.music.MusicView.TRACKS) { h ->
        h.topTracks.value.isNotEmpty() && h.scrobbles.value != null
    }

    @Test
    fun musicTopAlbumsDark() = music("music_top_albums", ThemeMode.DARK, listens = true, view = com.diariojaque.feature.music.MusicView.ALBUMS) { h ->
        h.topAlbums.value.isNotEmpty() && h.scrobbles.value != null
    }

    @Test
    fun mediaLightAndDark() {
        fill()
        val vm = MediaViewModel(env.media)
        shoot("media", ThemeMode.LIGHT, { vm.items.value?.size == 2 }) { MediaScreen({}, {}, vm) }
    }

    @Test
    fun mediaDark() {
        fill()
        val vm = MediaViewModel(env.media)
        shoot("media", ThemeMode.DARK, { vm.items.value?.size == 2 }) { MediaScreen({}, {}, vm) }
    }

    @Test
    fun diaryDark() {
        fill()
        val vm = DiaryViewModel(env.diary, env.time)
        shoot("diary", ThemeMode.DARK, { vm.entries.value?.size == 3 }) { DiaryScreen({}, { _, _ -> }, viewModel = vm) }
    }

    @Test
    fun houseLight() {
        fill()
        val vm = HouseViewModel(env.selfCare, env.time)
        shoot("house", ThemeMode.LIGHT, { vm.progress.value?.activePet != null }) { HouseScreen(viewModel = vm) }
    }

    @Test
    fun houseDark() {
        fill()
        val vm = HouseViewModel(env.selfCare, env.time)
        shoot("house", ThemeMode.DARK, { vm.progress.value?.activePet != null }, DayPhase.NIGHT) { HouseScreen(viewModel = vm) }
    }

    // --- Estados vazios noturnos (T141) ---

    @Test
    fun emptyStatesLight() = emptyStates(ThemeMode.LIGHT)

    @Test
    fun emptyStatesDark() = emptyStates(ThemeMode.DARK)

    private fun emptyStates(mode: ThemeMode) {
        runBlocking { env.seeder.seedIfNeeded() }
        val meals = MealsViewModel(env.meals)
        val media = MediaViewModel(env.media)
        val diary = DiaryViewModel(env.diary, env.time)
        val meds = MedicationsViewModel(env.medications, env.time)
        val history = WaterHistoryViewModel(env.water)
        // Uma só composição por teste: troca a tela exibida e captura cada uma.
        var current by mutableIntStateOf(0)
        val screens: List<Triple<String, () -> Boolean, @Composable () -> Unit>> = listOf(
            Triple("empty_meals", { meals.groups.value != null }, { MealsScreen({}, {}, {}, viewModel = meals) }),
            Triple("empty_media", { media.items.value != null }, { MediaScreen({}, {}, media) }),
            Triple("empty_diary", { diary.entries.value != null }, { DiaryScreen({}, { _, _ -> }, viewModel = diary) }),
            Triple("empty_medications", { meds.doses.value != null }, { MedicationsScreen({}, {}, {}, viewModel = meds) }),
            Triple("empty_water_history", { history.days.value != null }, { WaterHistoryScreen({}, {}, viewModel = history) }),
        )
        compose.setContent { SketchbookTheme(mode, reducedMotion = true) { key(current) { screens[current].third() } } }
        screens.forEachIndexed { index, (name, ready, _) ->
            current = index
            compose.awaitCondition(10_000, ready)
            compose.onRoot().captureRoboImage("src/test/snapshots/screen_${name}_${mode.name.lowercase()}.png")
        }
    }
}
