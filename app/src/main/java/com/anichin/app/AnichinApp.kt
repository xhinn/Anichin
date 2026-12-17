package com.anichin.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class AnichinApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            // Poster dipakai dari cache disk walau server menyuruh unduh ulang.
            .respectCacheHeaders(false)
            .crossfade(true).build()
}
