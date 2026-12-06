package com.diariojaque.core.media

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade

/**
 * Carregador do Coil 3 só para capas (FR-035a): cache em disco de 50 MB em
 * `cacheDir/image_cache`. Nenhum outro uso de rede existe no app.
 */
object ImageLoaderFactory {
    private const val DISK_CACHE_BYTES = 50L * 1024 * 1024

    fun create(context: Context): ImageLoader = ImageLoader.Builder(context)
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve("image_cache"))
                .maxSizeBytes(DISK_CACHE_BYTES)
                .build()
        }
        .components { add(OkHttpNetworkFetcherFactory()) }
        .crossfade(false)
        .build()
}
