package com.example.practika

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import com.example.practika.data.repository.PractikaRepository

class PractikaApplication : Application(), ImageLoaderFactory {
    val repository by lazy { PractikaRepository(this) }
    override fun newImageLoader() = ImageLoader.Builder(this)
        .okHttpClient(repository.http)
        .diskCache { DiskCache.Builder().directory(cacheDir.resolve("image_cache")).maxSizeBytes(50L * 1024 * 1024).build() }
        .components { add(SvgDecoder.Factory()); if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory()) }
        .build()
}