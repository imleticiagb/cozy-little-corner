package com.diariojaque.core.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.domain.music.AlbumQuery
import com.diariojaque.domain.music.ListenStatus
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Spec 003 T046: regras da coleção de álbuns. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AlbumRepositoryTest {
    private val env = TestEnv()
    private val repo = env.albums

    @After
    fun tearDown() = env.close()

    @Test
    fun defaultsAndValidation() = runBlocking {
        val id = repo.save(AlbumInput(title = " Blonde ", artist = "Frank Ocean")).getOrThrow()
        val a = repo.album(id)!!
        assertEquals("Blonde", a.title)
        assertEquals(ListenStatus.WANT_TO_LISTEN, a.status)
        assertNull(a.rating)
        assertFalse(a.favorite)
        assertTrue(repo.save(AlbumInput(title = "", artist = "X")).isFailure)
        assertTrue(repo.save(AlbumInput(title = "X", artist = " ")).isFailure)
        assertTrue(repo.save(AlbumInput(title = "a".repeat(121), artist = "X")).isFailure)
        assertTrue(repo.save(AlbumInput(title = "X", artist = "a".repeat(121))).isFailure)
        assertTrue(repo.save(AlbumInput(title = "X", artist = "Y", notes = "n".repeat(2001))).isFailure)
        assertTrue(repo.save(AlbumInput(title = "X", artist = "Y", cover = CoverChange.Link("ftp://x/y.jpg"))).isFailure)
        assertTrue(repo.save(AlbumInput(title = "X", artist = "Y", rating = 6)).isFailure)
    }

    @Test
    fun searchAndFiltersWorkOffline() = runBlocking {
        repo.save(AlbumInput(title = "Vespertine", artist = "Björk", status = ListenStatus.LISTENED, favorite = true)).getOrThrow()
        repo.save(AlbumInput(title = "Blonde", artist = "Frank Ocean", status = ListenStatus.LISTENING)).getOrThrow()
        suspend fun titles(q: AlbumQuery) = repo.albums(q).first().map { it.title }.toSet()
        assertEquals(setOf("Vespertine"), titles(AlbumQuery("bjork")))
        assertEquals(setOf("Blonde"), titles(AlbumQuery("ocean")))
        assertEquals(setOf("Blonde"), titles(AlbumQuery(statuses = setOf(ListenStatus.LISTENING))))
        assertEquals(setOf("Vespertine"), titles(AlbumQuery(onlyFavorites = true)))
        assertEquals(2, titles(AlbumQuery()).size)
    }

    @Test
    fun deleteAndUndo() = runBlocking {
        val id = repo.save(AlbumInput(title = "Blonde", artist = "Frank Ocean")).getOrThrow()
        val token = repo.delete(id)
        assertTrue(repo.albums(AlbumQuery()).first().isEmpty())
        repo.undo(token)
        assertEquals(1, repo.albums(AlbumQuery()).first().size)
    }

    @Test
    fun duplicatesByNameOrMbid() = runBlocking {
        val id = repo.save(AlbumInput(title = "Blonde on Blonde", artist = "Bob Dylan", musicBrainzRef = "abc")).getOrThrow()
        assertNotNull(repo.findDuplicate("BLONDE ON BLONDE", "bob dylan", null))
        assertNotNull(repo.findDuplicate("Outro nome", "Outro", "abc"))
        assertNull(repo.findDuplicate("Blonde on Blonde", "Bob Dylan", null, exceptId = id))
        assertNull(repo.findDuplicate("Blonde", "Frank Ocean", null))
    }

    @Test
    fun ratingAndFavorite() = runBlocking {
        val id = repo.save(AlbumInput(title = "Blonde", artist = "Frank Ocean")).getOrThrow()
        repo.setRating(id, 4)
        assertTrue(repo.toggleFavorite(id))
        val a = repo.album(id)!!
        assertEquals(4, a.rating)
        assertTrue(a.favorite)
    }
}
