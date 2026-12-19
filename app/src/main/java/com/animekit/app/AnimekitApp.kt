package com.animekit.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class AnimekitApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        com.animekit.app.data.LaporanGalat.pasang(this)
    }
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        com.animekit.app.data.LaporanGalat.jejak("memori: onTrimMemory level=$level")
    }
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this).crossfade(true).build()
}
