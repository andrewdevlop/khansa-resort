package com.tera.hoteltv

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.tera.hoteltv.data.remote.ApiHost
import com.tera.hoteltv.domain.repository.ConfigRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application entry point. Hilt owns the dependency graph; Coil is configured
 * app-wide with GIF support because CMS/admin images may be animated.
 */
@HiltAndroidApp
class HotelTvApp : Application(), ImageLoaderFactory {

    @Inject
    lateinit var configRepository: ConfigRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Point the network layer at the technician-configured backend as early as possible.
        appScope.launch {
            runCatching {
                val cfg = configRepository.config.first()
                if (cfg.baseUrl.isNotBlank()) ApiHost.baseUrl = cfg.baseUrl
            }
        }
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .crossfade(true)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
}
