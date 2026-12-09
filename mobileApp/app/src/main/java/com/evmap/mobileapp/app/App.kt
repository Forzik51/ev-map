package com.evmap.mobileapp.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.evmap.mobileapp.BuildConfig
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Named

/** Punkt wejścia aplikacji Android i fabryka klienta obrazów z obsługą chronionych multimediów. */
@HiltAndroidApp
class App : Application(), ImageLoaderFactory {
    @Inject @Named("mediaOkHttp")
    lateinit var mediaClient: OkHttpClient

    /** Buduje moduł ładowania obrazów używający klienta HTTP dla multimediów. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this).okHttpClient(mediaClient).components { add(SvgDecoder.Factory()) }.build()

    /** Inicjuje ekran i obserwację sesji po utworzeniu aktywności. */
    override fun onCreate() {
        super.onCreate()
        android.util.Log.d("App", "BASE_URL=${BuildConfig.BASE_URL}")
    }
}

