package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.ChatDto
import com.evmap.mobileapp.core.data.dto.ChatReadDto
import com.evmap.mobileapp.core.data.dto.CreateChatRequest
import com.evmap.mobileapp.core.data.dto.MarkChatReadRequest
import com.evmap.mobileapp.core.data.dto.MessageDto
import com.evmap.mobileapp.core.data.dto.SendMessageRequest
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface ChatsApi {
    /** Tworzy nowy zapis rozmowy. */
    @POST("api/chats")
    suspend fun create(@Body request: CreateChatRequest): Long

    /**
     * Otwiera lub zakłada rozmowę bezpośrednią dla wskazanej pary użytkowników.
     *
     * @param peerId identyfikator rozmówcy.
     */
    @POST("api/chats/direct/{peerId}")
    suspend fun openDirect(@Path("peerId") peerId: Long): Long

    /** Pobiera prywatne listy aktualnie zalogowanego użytkownika. */
    @GET("api/chats")
    suspend fun mine(): List<ChatDto>

    /**
     * Buduje podsumowanie wykorzystywane przez testową odpowiedź.
     *
     * @param chatId identyfikator rozmowy.
     */
    @GET("api/chats/{chatId}")
    suspend fun info(@Path("chatId") chatId: Long): ChatDto

    /**
     * Pobiera fragment historii rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param beforeId opcjonalny kursor wiadomości, przed którą pobierana jest historia.
     * @param afterId opcjonalny kursor wiadomości, po której pobierana jest historia.
     * @param limit maksymalna liczba zwracanych elementów.
     */
    @GET("api/chats/{chatId}/messages")
    suspend fun messages(
        @Path("chatId") chatId: Long,
        @Query("beforeId") beforeId: Long? = null,
        @Query("afterId") afterId: Long? = null,
        @Query("limit") limit: Int? = null,
    ): List<MessageDto>

    /**
     * Przekazuje wiadomość do wysłania w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @POST("api/chats/{chatId}/messages")
    suspend fun send(
        @Path("chatId") chatId: Long,
        @Body request: SendMessageRequest,
    ): MessageDto

    /**
     * Przesyła plik do zapisu w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param clientMessageId identyfikator operacji klienta pozwalający rozpoznać ponowienie wysyłki.
     */
    @Multipart
    @POST("api/chats/{chatId}/attachments")
    suspend fun upload(
        @Path("chatId") chatId: Long,
        @Query("kind") kind: String,
        @Query("clientMessageId") clientMessageId: String,
        @Query("durationMs") durationMs: Long?,
        @Part file: MultipartBody.Part,
    ): MessageDto

    /**
     * Pobiera zawartość załącznika rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @Streaming
    @GET("api/chats/{chatId}/attachments/{attachmentId}")
    suspend fun download(@Path("chatId") chatId: Long, @Path("attachmentId") attachmentId: Long): ResponseBody

    /**
     * Pobiera aktualne potwierdzenia odczytu uczestników rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @GET("api/chats/{chatId}/read")
    suspend fun readStates(@Path("chatId") chatId: Long): List<ChatReadDto>

    /**
     * Przesuwa kursor odczytu rozmowy do wskazanej wiadomości bez cofania jego pozycji.
     *
     * @param chatId identyfikator rozmowy.
     */
    @POST("api/chats/{chatId}/read")
    suspend fun markRead(
        @Path("chatId") chatId: Long,
        @Body request: MarkChatReadRequest,
    ): Response<Unit>

    /**
     * Pobiera wyniki aplikacji pasujące do zapytania i obsługiwanych filtrów.
     *
     * @param query tekst wyszukiwania.
     */
    @GET("api/chats/search")
    suspend fun search(@Query("query") query: String): List<ChatDto>

    /**
     * Zmienia nazwę wskazanego zasobu rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @PATCH("api/chats/{chatId}/name")
    suspend fun rename(
        @Path("chatId") chatId: Long,
        @Query("name") name: String,
    ): Response<Unit>

    /**
     * Ukrywa rozmowę na liście bieżącego uczestnika, zachowując członkostwo i historię wiadomości.
     *
     * @param chatId identyfikator rozmowy.
     */
    @POST("api/chats/{chatId}/hide")
    suspend fun hide(@Path("chatId") chatId: Long): Response<Unit>
}
