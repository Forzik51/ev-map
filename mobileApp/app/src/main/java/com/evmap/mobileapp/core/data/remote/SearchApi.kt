package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.SearchResponseDto
import com.evmap.mobileapp.core.data.dto.SearchSuggestionDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface SearchApi {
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
    @GET("api/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("type") type: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("limit") limit: Int? = null,
        @Query("sort") sort: String? = null,
        @Query("categoryIds") categoryIds: List<Long>? = null,
        @Query("tags") tags: List<String>? = null,
    ): SearchResponseDto

    /**
     * Pobiera propozycje uzupełnienia zapytania wyszukiwania.
     *
     * @param query tekst wyszukiwania.
     * @param limit maksymalna liczba zwracanych elementów.
     */
    @GET("api/search/suggestions")
    suspend fun suggestions(
        @Query("query") query: String,
        @Query("limit") limit: Int? = null,
    ): List<SearchSuggestionDto>

    /**
     * Pobiera popularne frazy dostępne przed wpisaniem zapytania.
     *
     * @param limit maksymalna liczba zwracanych elementów.
     */
    @GET("api/search/popular")
    suspend fun popular(
        @Query("limit") limit: Int? = null,
    ): List<SearchSuggestionDto>
}
