package com.animekit.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class AnimekitApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this).crossfade(true).build()
}
