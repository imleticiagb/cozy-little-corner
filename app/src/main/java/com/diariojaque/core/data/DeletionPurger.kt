package com.diariojaque.core.data

import android.content.Context
import com.diariojaque.core.database.AppDatabase
import java.io.File
import java.time.Duration
import java.time.Instant

/**
 * Remove de vez o que foi excluído há mais que a janela de desfazer (FR-000c), incluindo as
 * cópias de capa. Medicamentos excluídos nunca são removidos: o histórico depende deles.
 */
class DeletionPurger(private val context: Context, private val db: AppDatabase) {

    suspend fun purge(now: Instant) {
        val cutoff = now.minus(UNDO_WINDOW)
        db.mealDao().purgeDeleted(cutoff)
        db.diaryDao().purgeDeleted(cutoff)
        val media = db.mediaDao()
        val covers = media.deletedBefore(cutoff).mapNotNull { it.coverLocalPath }
        media.purgeDeleted(cutoff)
        covers.forEach { File(context.filesDir, it).delete() }
        val albums = db.albumDao()
        val albumCovers = albums.deletedBefore(cutoff).mapNotNull { it.coverLocalPath }
        albums.purgeDeleted(cutoff)
        albumCovers.forEach { File(context.filesDir, it).delete() }
    }

    companion object {
        /** Janela de desfazer: ≥ 5 s exigidos, 10 s adotados (data-model.md). */
        val UNDO_WINDOW: Duration = Duration.ofSeconds(10)
    }
}
