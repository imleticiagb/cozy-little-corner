package com.diariojaque.core.database

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.database.entity.AlbumEntity
import com.diariojaque.domain.media.TextNormalizer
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
import java.io.File
import java.time.Instant

/** Spec 003 T021/T024: álbuns no banco, repetidos e purga com a capa copiada. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AlbumDaoTest {
    private val env = TestEnv()
    private val dao = env.db.albumDao()
    private val now = Instant.parse("2026-12-09T12:00:00Z")

    @After
    fun tearDown() = env.close()

    private fun album(title: String, artist: String, cover: String? = null, mbid: String? = null) = AlbumEntity(
        title = title, titleNormalized = TextNormalizer.normalize(title),
        artist = artist, artistNormalized = TextNormalizer.normalize(artist),
        coverLocalPath = cover, musicBrainzRef = mbid, createdAt = now, updatedAt = now,
    )

    @Test
    fun duplicatesByNameOrMbid() = runBlocking {
        dao.insert(album("Vespertine", "Björk", mbid = "abc"))
        assertNotNull(dao.findDuplicate("vespertine", "bjork", null))
        assertNotNull(dao.findDuplicate("outro", "alguem", "abc"))
        assertNull(dao.findDuplicate("vespertine", "outra", null))
    }

    @Test
    fun deletedAlbumIsHiddenAndPurgedWithItsCover() = runBlocking {
        val dir = File(env.context.filesDir, "covers").apply { mkdirs() }
        val cover = File(dir, "album-teste.jpg").apply { writeText("x") }
        val id = dao.insert(album("Blonde", "Frank Ocean", cover = "covers/album-teste.jpg"))
        dao.markDeleted(id, now)
        assertTrue(dao.observeVisible().first().isEmpty())
        assertNull(dao.findDuplicate("blonde", "frank ocean", null))
        dao.restore(id)
        assertEquals(1, dao.observeVisible().first().size)
        dao.markDeleted(id, env.clock.instant())
        env.advance(java.time.Duration.ofSeconds(11))
        com.diariojaque.core.data.DeletionPurger(env.context, env.db).purge(env.clock.instant())
        assertNull(dao.album(id))
        assertFalse(cover.exists())
    }
}
