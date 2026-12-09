package com.evmap.mobileapp

import android.content.Context
import com.evmap.mobileapp.core.data.session.TokenStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/** Punkt dostępu debug udostępniający magazyn sesji testom instrumentacyjnym. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface TestTokenStoreEntryPoint {
    /** Przygotowuje lub odczytuje zestaw tokenów używany w teście sesji. */
    fun tokens(): TokenStore
}

/** Pobiera magazyn sesji z grafu zależności debug do użycia w testach. */
fun testTokenStore(context: Context): TokenStore =
    EntryPointAccessors.fromApplication(context, TestTokenStoreEntryPoint::class.java).tokens()
