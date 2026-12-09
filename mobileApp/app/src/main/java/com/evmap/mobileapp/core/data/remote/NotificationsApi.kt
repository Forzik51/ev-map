package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.SendEmailRequest
import com.evmap.mobileapp.core.data.dto.EmailDeliverySummary
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface NotificationsApi {
    /** Uruchamia wysyłkę wiadomości do wszystkich odbiorców. */
    @POST("api/notifications/email/all")
    suspend fun sendToAll(@Body request: SendEmailRequest): EmailDeliverySummary

    /**
     * Przekazuje wiadomość do wysyłki do pojedynczego adresata.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @POST("api/notifications/email/user/{userId}")
    suspend fun sendToUser(
        @Path("userId") userId: Long,
        @Body request: SendEmailRequest,
    ): Response<Unit>
}
