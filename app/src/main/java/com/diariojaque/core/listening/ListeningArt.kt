package com.diariojaque.core.listening

import android.graphics.Bitmap
import android.os.Build
import androidx.core.graphics.scale
import com.diariojaque.domain.media.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Miniaturas das capas do histórico (spec 003 FR-235): vêm da imagem que o próprio player
 * informa, sem internet, e ficam só no aparelho, uma por álbum (ou por música sem álbum).
 * Apagar o histórico apaga todas.
 */
class ListeningArt(private val dir: File) {

    /** A miniatura já guardada desta música, ou `null` (ilustração substituta). */
    fun file(artist: String, album: String?, track: String): File? =
        fileFor(artist, album, track).takeIf { it.isFile }

    /** Guarda a capa se ainda não houver uma para o mesmo álbum; devolve o arquivo. */
    suspend fun save(artist: String, album: String?, track: String, art: Bitmap): File? = withContext(Dispatchers.IO) {
        val target = fileFor(artist, album, track)
        if (target.isFile) return@withContext target
        runCatching {
            dir.mkdirs()
            val side = max(art.width, art.height)
            val scaled = if (side > MAX_SIDE) {
                val k = MAX_SIDE.toFloat() / side
                art.scale((art.width * k).roundToInt().coerceAtLeast(1), (art.height * k).roundToInt().coerceAtLeast(1))
            } else {
                art
            }
            val tmp = File(dir, target.name + ".tmp")
            tmp.outputStream().use { out ->
                @Suppress("DEPRECATION")
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
                scaled.compress(format, QUALITY, out)
            }
            if (scaled !== art) scaled.recycle()
            tmp.renameTo(target)
            target.takeIf { it.isFile }
        }.getOrNull()
    }

    /** Apaga todas as miniaturas ("Apagar histórico de músicas"). */
    suspend fun clear() = withContext(Dispatchers.IO) { dir.deleteRecursively() }

    private fun fileFor(artist: String, album: String?, track: String): File {
        val what = album?.trim()?.takeIf { it.isNotEmpty() }?.let(::norm) ?: ("#" + norm(track))
        val digest = MessageDigest.getInstance("SHA-1").digest("${norm(artist)}|$what".toByteArray())
        return File(dir, digest.joinToString("") { "%02x".format(it) } + ".webp")
    }

    private fun norm(text: String) = TextNormalizer.normalize(text.trim())

    companion object {
        const val DIR = "listen_art"
        private const val MAX_SIDE = 192
        private const val QUALITY = 85
    }
}
