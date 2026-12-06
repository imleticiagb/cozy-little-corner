package com.diariojaque.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max

/**
 * Cópias privadas das capas escolhidas na galeria (FR-035, ADR 0006): reduzidas a 1080 px no
 * lado maior e gravadas em `filesDir/covers/`, para não quebrar se o original sumir.
 */
class CoverStorage(private val context: Context) {

    private val dir: File get() = File(context.filesDir, DIR).apply { mkdirs() }

    /** Copia a imagem e devolve o caminho relativo a `filesDir` (ex.: `covers/abc.webp`). */
    suspend fun importFromGallery(uri: Uri): String = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: error("Não foi possível abrir a imagem.")
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: error("Imagem inválida.")
        val scaled = decoded.scaledToMaxSide(MAX_SIDE)
        val name = "${UUID.randomUUID()}.webp"
        File(dir, name).outputStream().use { out ->
            @Suppress("DEPRECATION")
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
            scaled.compress(format, QUALITY, out)
        }
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        "$DIR/$name"
    }

    fun fileFor(relativePath: String): File = File(context.filesDir, relativePath)

    fun delete(relativePath: String?) {
        if (relativePath != null) fileFor(relativePath).delete()
    }

    private fun Bitmap.scaledToMaxSide(maxSide: Int): Bitmap {
        val largest = max(width, height)
        if (largest <= maxSide) return this
        val ratio = maxSide.toFloat() / largest
        return scale((width * ratio).toInt(), (height * ratio).toInt())
    }

    companion object {
        const val DIR = "covers"
        const val MAX_SIDE = 1080
        private const val QUALITY = 85
    }
}
