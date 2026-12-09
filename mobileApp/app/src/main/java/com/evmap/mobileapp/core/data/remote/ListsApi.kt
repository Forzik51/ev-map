package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.CreateListRequest
import com.evmap.mobileapp.core.data.dto.ListDto
import com.evmap.mobileapp.core.data.dto.SavedListDetailsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface ListsApi {
    /** Tworzy nowy zapis listy. */
    @POST("api/lists")
    suspend fun create(@Body request: CreateListRequest): Long

    /** Pobiera prywatne listy aktualnie zalogowanego użytkownika. */
    @GET("api/lists/me")
    suspend fun mine(): List<ListDto>

    /**
     * Odczytuje dane wskazanego zasobu listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @GET("api/lists/{listId}")
    suspend fun details(@Path("listId") listId: Long): SavedListDetailsDto

    /**
     * Odczytuje identyfikatory wydarzeń z odpowiedzi testowej.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @GET("api/lists/{listId}/events")
    suspend fun eventIds(@Path("listId") listId: Long): List<Long>

    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @POST("api/lists/{listId}/events/{eventId}")
    suspend fun addEvent(
        @Path("listId") listId: Long,
        @Path("eventId") eventId: Long,
    ): Response<Unit>

    /**
     * Usuwa powiązanie wydarzenia z prywatną listą.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @DELETE("api/lists/{listId}/events/{eventId}")
    suspend fun removeEvent(
        @Path("listId") listId: Long,
        @Path("eventId") eventId: Long,
    ): Response<Unit>

    /**
     * Zmienia nazwę wskazanego zasobu listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @PATCH("api/lists/{listId}/name")
    suspend fun rename(
        @Path("listId") listId: Long,
        @Query("name") name: String,
    ): Response<Unit>

    /**
     * Usuwa wskazany zapis listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @DELETE("api/lists/{listId}")
    suspend fun delete(@Path("listId") listId: Long): Response<Unit>
}
