package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.*
import retrofit2.http.*

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface LocationsApi {
    /**
     * Pobiera podpowiedzi tagów pasujące do wprowadzonego tekstu.
     *
     * @param query tekst wyszukiwania.
     */
    @GET("api/event-taxonomy/tags") suspend fun tags(@Query("query") query: String): List<EventTagDto>
    /**
     * Pobiera wyniki aplikacji pasujące do zapytania i obsługiwanych filtrów.
     *
     * @param query tekst wyszukiwania.
     */
    @GET("api/locations/search") suspend fun search(@Query("query") query: String): List<LocationDto>
    /** Odczytuje dane wskazanego zasobu miejsca. */
    @GET("api/locations/{id}") suspend fun get(@Path("id") id: Long): LocationDto
    /** Zapisuje lub odczytuje miejsce odpowiadające wybranemu kandydatowi geokodowania. */
    @POST("api/locations/resolve") suspend fun resolve(@Body request: ResolveLocationRequest): LocationDto
    /** Tworzy nowy zapis miejsca. */
    @POST("api/locations") suspend fun create(@Body request: CreateLocationRequest): LocationDto
    /** Przyjmuje propozycję nowej kategorii do kolejki moderacji. */
    @POST("api/event-taxonomy/category-requests") suspend fun propose(@Body request: Map<String,String>): CategoryRequestDto
    /** Pobiera propozycje kategorii dostępne do rozpatrzenia. */
    @GET("api/event-taxonomy/category-requests") suspend fun categoryRequests(@Query("all") all: Boolean): List<CategoryRequestDto>
    /** Przyjmuje żądane rozstrzygnięcie i aktualizuje stan odpowiedniego zgłoszenia lub propozycji. */
    @POST("api/event-taxonomy/category-requests/{id}/decision") suspend fun decide(@Path("id") id: Long,@Body decision: Map<String,@JvmSuppressWildcards Any>)
}
