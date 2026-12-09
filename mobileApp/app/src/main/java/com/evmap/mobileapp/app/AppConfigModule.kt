package com.evmap.mobileapp.app

import com.evmap.mobileapp.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/** Udostępnia adres bazowy API w grafie zależności Androida. */
@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {
    /** Udostępnia skonfigurowany adres bazowy API aplikacji. */
    @Provides
    @Singleton
    @Named("baseUrl")
    fun provideBaseUrl(): String = BuildConfig.BASE_URL
}