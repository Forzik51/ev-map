package com.evmap.mobileapp.feature.feed.data.di


import com.evmap.mobileapp.core.data.remote.AuthApi
import com.evmap.mobileapp.core.data.remote.ChatsApi
import com.evmap.mobileapp.core.data.remote.EventsApi
import com.evmap.mobileapp.core.data.remote.ListsApi
import com.evmap.mobileapp.core.data.remote.MapApi
import com.evmap.mobileapp.core.data.remote.NotificationsApi
import com.evmap.mobileapp.core.data.remote.ReportsApi
import com.evmap.mobileapp.core.data.remote.SearchApi
import com.evmap.mobileapp.core.data.remote.UsersApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/** Udostępnia interfejsy API Retrofit używane przez poszczególne funkcje aplikacji. */
@Module
@InstallIn(SingletonComponent::class)
object AppPageModule {
    /** Tworzy interfejs [AuthApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun authApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    /** Tworzy interfejs [EventsApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun eventsApi(retrofit: Retrofit): EventsApi =
        retrofit.create(EventsApi::class.java)

    /** Tworzy interfejs [UsersApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun usersApi(retrofit: Retrofit): UsersApi =
        retrofit.create(UsersApi::class.java)

    /** Tworzy interfejs [MapApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun mapApi(retrofit: Retrofit): MapApi =
        retrofit.create(MapApi::class.java)

    /** Tworzy interfejs [SearchApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun searchApi(retrofit: Retrofit): SearchApi =
        retrofit.create(SearchApi::class.java)

    /** Tworzy interfejs [ListsApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun listsApi(retrofit: Retrofit): ListsApi =
        retrofit.create(ListsApi::class.java)

    /** Tworzy interfejs [ChatsApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun chatsApi(retrofit: Retrofit): ChatsApi =
        retrofit.create(ChatsApi::class.java)

    /** Tworzy interfejs [ReportsApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun reportsApi(retrofit: Retrofit): ReportsApi =
        retrofit.create(ReportsApi::class.java)

    /** Tworzy interfejs [NotificationsApi] z przekazanej instancji Retrofit. */
    @Provides @Singleton
    fun notificationsApi(retrofit: Retrofit): NotificationsApi =
        retrofit.create(NotificationsApi::class.java)
}
