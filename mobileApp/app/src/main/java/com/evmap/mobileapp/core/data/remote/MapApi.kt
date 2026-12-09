package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.MapClusterDto
import com.evmap.mobileapp.core.data.dto.MapEventDetailsDto
import com.evmap.mobileapp.core.data.dto.MapEventItemDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface MapApi {
    /**
     * Pobiera wydarzenia z sąsiedztwa wyrażonego promieniem w metrach.
     *
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     * @param radiusMeters promień wyszukiwania w metrach.
     * @param limit maksymalna liczba zwracanych elementów.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    @GET("api/map/events/nearby")
    suspend fun nearby(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radiusMeters") radiusMeters: Double? = null,
        @Query("limit") limit: Int? = null,
        @Query("categoryIds") categoryIds: List<Long>? = null,
        @Query("tags") tags: List<String>? = null,
    ): List<MapEventItemDto>

    /**
     * Pobiera wydarzenia przecinające zadany obszar geograficzny.
     *
     * @param minLat południowa granica szerokości geograficznej w stopniach.
     * @param minLng zachodnia granica długości geograficznej w stopniach.
     * @param maxLat północna granica szerokości geograficznej w stopniach.
     * @param maxLng wschodnia granica długości geograficznej w stopniach.
     * @param limit maksymalna liczba zwracanych elementów.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    @GET("api/map/events/bounds")
    suspend fun bounds(
        @Query("minLat") minLat: Double,
        @Query("minLng") minLng: Double,
        @Query("maxLat") maxLat: Double,
        @Query("maxLng") maxLng: Double,
        @Query("limit") limit: Int? = null,
        @Query("categoryIds") categoryIds: List<Long>? = null,
        @Query("tags") tags: List<String>? = null,
    ): List<MapEventItemDto>

    /**
     * Pobiera zagregowane punkty i liczebności wydarzeń w obszarze mapy.
     *
     * @param minLat południowa granica szerokości geograficznej w stopniach.
     * @param minLng zachodnia granica długości geograficznej w stopniach.
     * @param maxLat północna granica szerokości geograficznej w stopniach.
     * @param maxLng wschodnia granica długości geograficznej w stopniach.
     * @param zoom poziom zbliżenia mapy.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    @GET("api/map/events/clusters")
    suspend fun clusters(
        @Query("minLat") minLat: Double,
        @Query("minLng") minLng: Double,
        @Query("maxLat") maxLat: Double,
        @Query("maxLng") maxLng: Double,
        @Query("zoom") zoom: Int,
        @Query("categoryIds") categoryIds: List<Long>? = null,
        @Query("tags") tags: List<String>? = null,
    ): List<MapClusterDto>

    /**
     * Odczytuje dane wskazanego zasobu mapy.
     *
     * @param eventId identyfikator wydarzenia.
     */
    @GET("api/map/events/{eventId}")
    suspend fun details(
        @Path("eventId") eventId: Long,
    ): MapEventDetailsDto

    /**
     * Pobiera wyniki aplikacji pasujące do zapytania i obsługiwanych filtrów.
     *
     * @param query tekst wyszukiwania.
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     * @param limit maksymalna liczba zwracanych elementów.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    @GET("api/map/events/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("limit") limit: Int? = null,
        @Query("categoryIds") categoryIds: List<Long>? = null,
        @Query("tags") tags: List<String>? = null,
    ): List<MapEventItemDto>
}
