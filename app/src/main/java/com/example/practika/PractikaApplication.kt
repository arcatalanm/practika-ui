package com.example.practika

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.request.CachePolicy
import com.example.practika.data.repository.PractikaRepository

class PractikaApplication : Application(), ImageLoaderFactory {
    val repository by lazy { PractikaRepository(this) }
    override fun onCreate() {
        super.onCreate()
        cacheDir.resolve("image_cache").deleteRecursively()
        cacheDir.listFiles()?.filter { it.name.startsWith("practika-pdf-") || it.name.startsWith("audio-wave-") }
            ?.forEach { it.delete() }
        val expired = System.currentTimeMillis() - 86_400_000L
        for (folder in listOf("profile-photos", "question-media")) {
            cacheDir.resolve(folder).listFiles()?.filter { it.lastModified() < expired }?.forEach { it.delete() }
        }
    }

    override fun newImageLoader() = ImageLoader.Builder(this)
        .okHttpClient(repository.http)
        .diskCache(null)
        .diskCachePolicy(CachePolicy.DISABLED)
        .components { add(SvgDecoder.Factory()); if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory()) }
        .build()
}
