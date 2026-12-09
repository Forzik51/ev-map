package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.UserDto
import com.evmap.mobileapp.core.data.dto.UpdateProfileRequest
import com.evmap.mobileapp.core.data.dto.UserPhotoDto
import com.evmap.mobileapp.core.data.dto.UserShortDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface UsersApi {
    /** Pobiera publiczne profile udostępniane przez API. */
    @GET("api/users")
    suspend fun getUsers(): List<com.evmap.mobileapp.core.data.dto.PublicUserDto>

    /** Pobiera pełny profil bieżącego użytkownika. */
    @GET("api/users/me")
    suspend fun getMe(): UserDto

    /** Zapisuje edytowalne pola własnego profilu i zwraca ich aktualną reprezentację. */
    @PATCH("api/users/me")
    suspend fun updateMe(@Body profile: UpdateProfileRequest): UserDto

    /**
     * Pobiera publiczne dane wskazanego profilu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GET("api/users/{userId}")
    suspend fun getUser(
        @Path("userId") userId: Long,
    ): com.evmap.mobileapp.core.data.dto.PublicUserDto

    /**
     * Pobiera listę użytkowników obserwujących wskazane konto.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GET("api/users/{userId}/followers")
    suspend fun getFollowers(
        @Path("userId") userId: Long,
    ): List<UserShortDto>

    /**
     * Pobiera listę kont obserwowanych przez wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GET("api/users/{userId}/following")
    suspend fun getFollowing(
        @Path("userId") userId: Long,
    ): List<UserShortDto>

    /**
     * Aktualizuje opis przypisany do obsługiwanego formularza lub zasobu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @PATCH("api/users/{userId}/description")
    suspend fun updateDescription(
        @Path("userId") userId: Long,
        @Query("description") description: String,
    ): Response<Unit>

    /**
     * Tworzy relację obserwowania wskazanego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    @POST("api/users/{userId}/follow/{targetUserId}")
    suspend fun follow(
        @Path("userId") userId: Long,
        @Path("targetUserId") targetUserId: Long,
    ): Response<Unit>

    /**
     * Usuwa relację obserwowania wskazanego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    @DELETE("api/users/{userId}/follow/{targetUserId}")
    suspend fun unfollow(
        @Path("userId") userId: Long,
        @Path("targetUserId") targetUserId: Long,
    ): Response<Unit>

    /**
     * Wysyła zdjęcie wydarzenia lub profilu w postaci żądania wieloczęściowego.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @Multipart
    @POST("api/users/{userId}/photo")
    suspend fun uploadPhoto(
        @Path("userId") userId: Long,
        @Part file: MultipartBody.Part,
    ): UserPhotoDto

    /**
     * Pobiera dane zdjęcia profilowego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GET("api/users/{userId}/photo")
    suspend fun getPhoto(
        @Path("userId") userId: Long,
    ): UserPhotoDto

    /**
     * Zastępuje dotychczasowe zdjęcie wskazaną zawartością.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @Multipart
    @PUT("api/users/{userId}/photo")
    suspend fun replacePhoto(
        @Path("userId") userId: Long,
        @Part file: MultipartBody.Part,
    ): UserPhotoDto

    /**
     * Usuwa wskazane zdjęcie z zasobu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @DELETE("api/users/{userId}/photo")
    suspend fun deletePhoto(
        @Path("userId") userId: Long,
    ): Response<Unit>
}
