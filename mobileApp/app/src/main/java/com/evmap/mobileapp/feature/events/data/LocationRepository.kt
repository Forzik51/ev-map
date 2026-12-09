package com.evmap.mobileapp.feature.events.data

import com.evmap.mobileapp.core.data.remote.LocationsApi
import com.evmap.mobileapp.core.data.dto.*
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie wydarzeń, formularza i galerii. */
@Singleton
class LocationRepository @Inject constructor(retrofit: Retrofit) {
    val api: LocationsApi = retrofit.create(LocationsApi::class.java)
    /** Potwierdza wybór zwróconego miejsca i rozwiązuje kandydata, gdy to konieczne. */
    suspend fun select(item: LocationDto) = if(item.id!=null) item else api.resolve(ResolveLocationRequest(requireNotNull(item.candidateId)))
}
