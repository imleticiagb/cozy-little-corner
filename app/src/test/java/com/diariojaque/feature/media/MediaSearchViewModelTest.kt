package com.diariojaque.feature.media

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.CoverChange
import com.diariojaque.core.online.OnlineMessages
import com.diariojaque.core.online.OnlineResult
import com.diariojaque.core.online.WorkSearchResult
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.common.OnlineSearchController
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T039: debounce, só a última busca vale, consentimento e escolha de resultado. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MediaSearchViewModelTest {
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    private fun result(title: String, poster: String? = "https://image.tmdb.org/t/p/w342/x.jpg", overview: String? = "Sinopse de $title") =
        WorkSearchResult("tv:${title.hashCode()}", title, 2005, poster, poster, overview, MediaCategory.ANIME)

    @Test
    fun fastTypingSendsOnlyTheLastSearch() = runTest {
        val sent = mutableListOf<String>()
        val controller = OnlineSearchController(
            scope = backgroundScope, hasKey = true, isEnabled = { true }, enable = {},
            search = { q -> sent += q; delay(100); OnlineResult.Ok(listOf(result(q))) },
        )
        listOf("mu", "mus", "mush", "mushi").forEach {
            controller.onQueryChange(it)
            advanceTimeBy(100)
        }
        advanceTimeBy(500)
        runCurrent()
        assertEquals(listOf("mushi"), sent)
        assertEquals(listOf("mushi"), controller.ui.value.results.map { it.title })
    }

    @Test
    fun oldAnswerIsDiscardedWhenANewSearchStarts() = runTest {
        val controller = OnlineSearchController(
            scope = backgroundScope, hasKey = true, isEnabled = { true }, enable = {},
            search = { q -> delay(if (q == "dark") 2_000 else 10); OnlineResult.Ok(listOf(result(q))) },
        )
        controller.onQueryChange("dark")
        advanceTimeBy(400) // a busca por "dark" começou e ainda não respondeu
        controller.onQueryChange("mushishi")
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(listOf("mushishi"), controller.ui.value.results.map { it.title })
    }

    @Test
    fun consentFlow() = runTest {
        var enabled = false
        var searches = 0
        val controller = OnlineSearchController(
            scope = backgroundScope, hasKey = true, isEnabled = { enabled }, enable = { enabled = true },
            search = { q -> searches++; if (enabled) OnlineResult.Ok(listOf(result(q))) else OnlineResult.Unavailable(OnlineResult.Reason.DISABLED) },
        )
        controller.onFocus()
        runCurrent()
        assertTrue(controller.ui.value.needsConsent)
        controller.manualOnly()
        assertFalse(controller.ui.value.needsConsent)
        assertEquals(OnlineMessages.DISABLED, controller.ui.value.status)
        controller.onFocus()
        runCurrent()
        assertFalse("não pergunta de novo nesta tela", controller.ui.value.needsConsent)
        controller.allow()
        controller.onQueryChange("mushishi")
        advanceTimeBy(500)
        runCurrent()
        assertEquals(1, controller.ui.value.results.size)
    }

    @Test
    fun withoutKeyItSaysUnavailable() = runTest {
        val controller = OnlineSearchController<WorkSearchResult>(
            scope = backgroundScope, hasKey = false, isEnabled = { true }, enable = {}, search = { OnlineResult.Ok(emptyList()) },
        )
        controller.onFocus()
        assertEquals(OnlineMessages.UNAVAILABLE, controller.ui.value.status)
        assertFalse(controller.ui.value.needsConsent)
    }

    @Test
    fun choosingKeepsWhatThePersonTyped() {
        val vm = MediaEditViewModel(env.media, null)
        vm.update { it.copy(status = WatchStatus.WATCHING, season = "2", episode = "5", rating = 4, favorite = true, notes = "rever") }
        vm.choose(result("Mushi-Shi"))
        vm.choose(result("Mushishi: Zoku Shou", poster = null, overview = null))
        val f = vm.form.value
        assertEquals("Mushishi: Zoku Shou", f.title)
        assertEquals(MediaCategory.ANIME, f.category)
        assertEquals("a capa do primeiro fica quando o segundo não tem", CoverChange.Link("https://image.tmdb.org/t/p/w342/x.jpg"), f.cover)
        assertEquals("Sinopse de Mushi-Shi", f.synopsis)
        assertEquals(WatchStatus.WATCHING, f.status)
        assertEquals("2", f.season)
        assertEquals("5", f.episode)
        assertEquals(4, f.rating)
        assertTrue(f.favorite)
        assertEquals("rever", f.notes)
    }
}
