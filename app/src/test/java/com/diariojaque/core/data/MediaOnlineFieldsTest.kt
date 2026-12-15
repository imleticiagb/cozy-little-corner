package com.diariojaque.core.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T037: sinopse e referência do TMDB nas obras. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MediaOnlineFieldsTest {
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    @Test
    fun synopsisAndReferenceAreKept() = runBlocking {
        val id = env.media.save(MediaInput(title = "Mushi-Shi", category = MediaCategory.ANIME, synopsis = "  Ginko viaja.  ", tmdbRef = "tv:31910")).getOrThrow()
        val saved = env.media.item(id)!!
        assertEquals("Ginko viaja.", saved.synopsis)
        assertEquals("tv:31910", saved.tmdbRef)
        assertEquals(id, env.media.findByTmdbRef("tv:31910")?.id)

        // Editar à mão sem nova referência mantém a do TMDB; apagar a sinopse a deixa nula.
        env.media.save(MediaInput(id = id, title = "Mushishi", category = MediaCategory.ANIME, synopsis = "")).getOrThrow()
        val edited = env.media.item(id)!!
        assertEquals("tv:31910", edited.tmdbRef)
        assertNull(edited.synopsis)
    }

    @Test
    fun deletedWorkIsNotADuplicate() = runBlocking {
        val id = env.media.save(MediaInput(title = "Dark", category = MediaCategory.SERIES, tmdbRef = "tv:70523")).getOrThrow()
        env.media.delete(id)
        assertNull(env.media.findByTmdbRef("tv:70523"))
    }

    @Test
    fun synopsisLimit() = runBlocking {
        val tooLong = env.media.save(MediaInput(title = "X", category = MediaCategory.MOVIE, synopsis = "a".repeat(2001)))
        assertTrue(tooLong.isFailure)
        val ok = env.media.save(MediaInput(title = "Y", category = MediaCategory.MOVIE, synopsis = "a".repeat(2000)))
        assertTrue(ok.isSuccess)
    }
}
