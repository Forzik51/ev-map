package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.CreateEventRequest
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import com.evmap.mobileapp.core.data.dto.EventCommentDto
import com.evmap.mobileapp.core.data.dto.EventDto
import com.evmap.mobileapp.core.data.dto.EventPhotoDto
import com.evmap.mobileapp.core.data.dto.EventReactionDto
import com.evmap.mobileapp.core.data.dto.PageResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface EventsApi {
    /** Pobiera wydarzenia dla wskazanego użytkownika, katalogu lub listy. */
    @GET("api/events")
    suspend fun getEvents(
        @Query("page") page: Int,
        @Query("size") size: Int = 20,
    ): PageResponse<EventDto>

    /**
     * Pobiera stronę wydarzeń wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GET("api/users/{userId}/events")
    suspend fun getUserEvents(
        @Path("userId") userId: Long,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): PageResponse<EventDto>

    /**
     * Pobiera stronę strumienia wydarzeń dla zalogowanego użytkownika.
     *
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     */
    @GET("api/events/feed")
    suspend fun getFeed(
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("page") page: Int,
        @Query("size") size: Int = 20,
    ): PageResponse<EventDto>

    /** Pobiera szczegóły wskazanego wydarzenia z API. */
    @GET("api/events/{id}")
    suspend fun getEvent(
        @Path("id") id: Long,
    ): EventDto

    /** Pobiera kategorie używane przy obsłudze aplikacji. */
    @GET("api/events/categories")
    suspend fun getCategories(): List<EventCategoryDto>

    /** Wysyła dane formularza w celu utworzenia wydarzenia. */
    @POST("api/events")
    suspend fun createEvent(
        @Body request: CreateEventRequest,
    ): Long

    /** Przesyła zmienione dane wskazanego wydarzenia. */
    @PATCH("api/events/{id}")
    suspend fun updateEvent(
        @Path("id") id: Long,
        @Body request: CreateEventRequest,
    ): Response<Unit>

    /** Usuwa wskazane wydarzenie. */
    @DELETE("api/events/{id}")
    suspend fun deleteEvent(
        @Path("id") id: Long,
    ): Response<Unit>

    /** Pobiera stronicowane komentarze wskazanego wydarzenia. */
    @GET("api/events/{id}/comments")
    suspend fun getComments(
        @Path("id") id: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponse<EventCommentDto>

    /** Zapisuje komentarz powiązany z wydarzeniem i jego autorem. */
    @POST("api/events/{id}/comments")
    suspend fun addComment(
        @Path("id") id: Long,
        @Query("comment") comment: String,
    ): Response<Unit>

    /** Pobiera stronę ocen wskazanego wydarzenia. */
    @GET("api/events/{id}/reactions")
    suspend fun getReactions(
        @Path("id") id: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponse<EventReactionDto>

    /** Zapisuje lub aktualizuje ocenę wydarzenia użytkownika. */
    @POST("api/events/{id}/reactions")
    suspend fun addReaction(
        @Path("id") id: Long,
        @Query("reaction") reaction: String,
    ): Response<Unit>

    /** Rejestruje udostępnienie wydarzenia bieżącego użytkownika. */
    @POST("api/events/{id}/shares")
    suspend fun shareEvent(
        @Path("id") id: Long,
    ): Response<Unit>

    /** Wysyła żądanie cofnięcia udostępnienia wydarzenia. */
    @DELETE("api/events/{id}/shares")
    suspend fun unshareEvent(
        @Path("id") id: Long,
    ): Response<Unit>

    /**
     * Pobiera uporządkowaną galerię wskazanego wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    @GET("api/events/{eventId}/photos")
    suspend fun getPhotos(
        @Path("eventId") eventId: Long,
    ): List<EventPhotoDto>

    /**
     * Wysyła zdjęcie wydarzenia lub profilu w postaci żądania wieloczęściowego.
     *
     * @param eventId identyfikator wydarzenia.
     * @param uploadId identyfikator przesłania przydatny do rozpoznania ponowienia.
     */
    @Multipart
    @POST("api/events/{eventId}/photos")
    suspend fun uploadPhoto(
        @Path("eventId") eventId: Long,
        @Query("uploadId") uploadId: String,
        @Part file: MultipartBody.Part,
    ): EventPhotoDto

    /**
     * Zapisuje kolejność galerii zdjęć wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    @PUT("api/events/{eventId}/photos/order")
    suspend fun orderPhotos(@Path("eventId") eventId: Long, @Body ids: List<Long>): Response<Unit>

    /**
     * Usuwa wskazane zdjęcie z zasobu.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    @DELETE("api/events/{eventId}/photos/{photoId}")
    suspend fun deletePhoto(
        @Path("eventId") eventId: Long,
        @Path("photoId") photoId: Long,
    ): Response<Unit>
}
