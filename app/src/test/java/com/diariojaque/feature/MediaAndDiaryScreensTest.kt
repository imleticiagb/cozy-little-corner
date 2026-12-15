package com.diariojaque.feature

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.ListItemInput
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.database.entity.MediaItemEntity
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryQuery
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.domain.media.TextNormalizer
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.diary.DiaryEntryEditViewModel
import com.diariojaque.feature.diary.DiaryScreen
import com.diariojaque.feature.diary.DiaryViewModel
import com.diariojaque.feature.media.MediaScreen
import com.diariojaque.feature.media.MediaViewModel
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.countText
import com.diariojaque.testing.waitForText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Cenários de aceitação de US7 e US4 nas telas (T119, T128). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class MediaAndDiaryScreensTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    @Before
    fun seed() = runBlocking { env.seeder.seedIfNeeded() }

    @After
    fun tearDown() = env.close()

    private fun showMedia(): MediaViewModel {
        val vm = MediaViewModel(env.media)
        compose.setContent { SketchbookTheme(reducedMotion = true) { MediaScreen(onAdd = {}, onEdit = {}, viewModel = vm) } }
        return vm
    }

    @Test
    fun mediaRowRatingAndFavorite() {
        val id = runBlocking {
            env.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, status = WatchStatus.WATCHING, season = 1, episode = 7)).getOrThrow()
        }
        showMedia()
        compose.waitForText("Mushishi")
        compose.onNodeWithText("Anime · Assistindo").assertIsDisplayed()
        compose.onNodeWithText("Temporada 1, episódio 7").assertIsDisplayed()
        compose.onNodeWithContentDescription("avaliação 4 de 5").performClick()
        compose.awaitCondition { runBlocking { env.media.item(id)?.rating } == 4 }
        compose.onNodeWithContentDescription("Favorito: Mushishi").performClick()
        compose.awaitCondition { runBlocking { env.media.item(id)?.favorite } == true }
        compose.awaitCondition {
            compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "favorita")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun searchAndCombinedFiltersAndEmptyState() {
        runBlocking {
            env.media.save(MediaInput(title = "Mushishi", category = MediaCategory.ANIME, status = WatchStatus.WATCHING, favorite = true))
            env.media.save(MediaInput(title = "Música Viva", category = MediaCategory.DORAMA, status = WatchStatus.WATCHING))
            env.media.save(MediaInput(title = "Amélie", category = MediaCategory.MOVIE, status = WatchStatus.FINISHED))
        }
        showMedia()
        compose.waitForText("Amélie")
        compose.onNode(hasContentDescription("Buscar por título")).performTextReplacement("mus")
        compose.awaitCondition { compose.countText("Amélie") == 0 }
        assertEquals(1, compose.countText("Música Viva"))
        // Filtros num menu: fica aberto para combinar; toque fora fecha.
        compose.onNode(hasContentDescription("Filtros: Filtros")).performClick()
        compose.onNodeWithText("Apenas favoritos").performClick()
        compose.awaitCondition { compose.countText("Música Viva") == 0 }
        compose.onNodeWithText("Filme").performClick()
        compose.waitForText("Nada encontrado com esses filtros.")
        // Desmarcar no próprio menu volta a mostrar tudo o que bate com a busca.
        compose.onNodeWithText("Filme").performClick()
        compose.onNodeWithText("Apenas favoritos").performClick()
        compose.waitForText("Música Viva")
    }

    @Test
    fun searchKeepsUpWithTypingOnFiveHundredItems() {
        runBlocking {
            val now = env.time.now()
            val dao = env.db.mediaDao()
            repeat(500) { i ->
                val title = if (i % 50 == 0) "Mushishi $i" else "Obra $i"
                dao.insert(
                    MediaItemEntity(title = title, titleNormalized = TextNormalizer.normalize(title), category = MediaCategory.SERIES, createdAt = now, updatedAt = now),
                )
            }
        }
        val vm = showMedia()
        compose.awaitCondition(10_000) { vm.items.value?.size == 500 }
        val field = compose.onNode(hasContentDescription("Buscar por título"))
        listOf("m", "mu", "mus").forEach { text ->
            val start = System.nanoTime()
            field.performTextReplacement(text)
            compose.awaitCondition { vm.items.value?.all { it.title.lowercase().contains(text) } == true }
            val ms = (System.nanoTime() - start) / 1_000_000
            assertTrue("busca \"$text\" levou $ms ms (SC-005)", ms < 500)
        }
        assertEquals(10, vm.items.value?.size)
    }

    @Test
    fun diaryFiltersCalendarAndNotebookEdit() {
        val today = env.today
        runBlocking {
            env.diary.save(DiaryInput(type = DiaryEntryType.NOTE, title = "Sonho com o mar", notebook = "Sonhos", date = today.minusDays(5)))
            env.diary.save(DiaryInput(type = DiaryEntryType.LIST, title = "Mercado", items = listOf(ListItemInput(text = "Pão", done = true))))
            env.diary.save(DiaryInput(type = DiaryEntryType.REMINDER, title = "Ligar para a vó", date = today.minusDays(2)))
        }
        val vm = DiaryViewModel(env.diary, env.time)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { DiaryScreen(onCreate = {}, onOpen = { _, _ -> }, viewModel = vm) }
        }
        compose.waitForText("Sonho com o mar")
        compose.onNodeWithText("Lembretes").performClick()
        compose.awaitCondition { compose.countText("Sonho com o mar") == 0 }
        compose.onNodeWithText("Ligar para a vó").assertIsDisplayed()
        compose.onNodeWithText("Concluídos").performClick()
        compose.waitForText("Mercado")
        compose.onNodeWithText("Todos").performClick()

        compose.onNodeWithContentDescription("Abrir calendário").performClick()
        compose.awaitCondition { compose.onAllNodes(hasContentDescription("tem registros", substring = true)).fetchSemanticsNodes().size == 3 }
        compose.onNode(hasContentDescription("${today.minusDays(5).dayOfMonth} de", substring = true) and hasContentDescription("tem registros", substring = true))
            .performClick()
        compose.waitForText("Mostrando", substring = true)
        compose.awaitCondition { compose.countText("Mercado") == 0 }
        compose.onNodeWithText("Sonho com o mar").assertIsDisplayed()
        compose.onNodeWithText("Ver todos os dias").performClick()
        compose.waitForText("Mercado")

        // Remover o caderno mantém a nota e a data (US4 cenário 6).
        val note = runBlocking { env.diary.entries(DiaryQuery()).first().first { it.entry.title == "Sonho com o mar" }.entry }
        val edit = DiaryEntryEditViewModel(env.diary, env.settings, env.time, note.id, DiaryEntryType.NOTE)
        compose.awaitCondition { edit.form.value.loaded }
        edit.setNotebook("")
        edit.save()
        compose.awaitCondition { edit.form.value.done }
        val updated = runBlocking { env.diary.details(note.id)!!.entry }
        assertNull(updated.notebook)
        assertEquals(today.minusDays(5), updated.date)
    }

    /** Lista como to-do: os itens aparecem no cartão e marcam direto dali. */
    @Test
    fun listItemsAreCheckableFromTheCard() {
        runBlocking {
            env.diary.save(DiaryInput(type = DiaryEntryType.LIST, title = "Mercado", items = listOf(ListItemInput(text = "Pão"), ListItemInput(text = "Mel"))))
        }
        val vm = DiaryViewModel(env.diary, env.time)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { DiaryScreen(onCreate = {}, onOpen = { _, _ -> }, viewModel = vm) }
        }
        compose.waitForText("Mel")
        compose.waitForText("0 de 2 itens", substring = true)
        compose.onNodeWithText("Pão").performClick()
        compose.waitForText("1 de 2 itens", substring = true)
        val items = runBlocking { env.diary.entries(DiaryQuery()).first().single().items }
        assertEquals(listOf(true, false), items.map { it.done })
    }

    /** "Todos" só mostra; cada aba de tipo tem o seu botão de adicionar. */
    @Test
    fun eachDiaryTabHasItsOwnAddButton() {
        var created: DiaryEntryType? = null
        val vm = DiaryViewModel(env.diary, env.time)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) { DiaryScreen(onCreate = { created = it }, onOpen = { _, _ -> }, viewModel = vm) }
        }
        compose.waitForText("As páginas ainda estão em branco.")
        assertEquals(0, compose.countText("Adicionar", substring = true))
        compose.onNodeWithText("Notas").performClick()
        compose.onNodeWithText("Adicionar nota").performClick()
        assertEquals(DiaryEntryType.NOTE, created)
        compose.onNodeWithText("Lembretes").performClick()
        compose.onNodeWithText("Adicionar lembrete").performClick()
        assertEquals(DiaryEntryType.REMINDER, created)
        compose.onNodeWithText("Listas").performClick()
        compose.onNodeWithText("Adicionar lista").performClick()
        assertEquals(DiaryEntryType.LIST, created)
    }
}
