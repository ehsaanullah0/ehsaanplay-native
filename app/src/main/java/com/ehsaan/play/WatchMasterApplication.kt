package com.ehsaan.play

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.request.CachePolicy
import com.ehsaan.play.core.prefs.AppPrefs
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WatchMasterApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .diskCachePolicy(
                if (AppPrefs.onlineArtworkOnlyValue()) CachePolicy.DISABLED
                else CachePolicy.ENABLED
            )
            .respectCacheHeaders(false)
            .build()
    }
}
