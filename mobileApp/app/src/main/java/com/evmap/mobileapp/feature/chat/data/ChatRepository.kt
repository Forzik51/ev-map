package com.evmap.mobileapp.feature.chat.data

import com.evmap.mobileapp.core.data.dto.MarkChatReadRequest
import com.evmap.mobileapp.core.data.dto.SendMessageRequest
import com.evmap.mobileapp.core.data.remote.ChatsApi
import com.evmap.mobileapp.core.data.session.TokenStore
import kotlinx.coroutines.CancellationException
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie rozmów, wiadomości i załączników. */
@Singleton
class ChatRepository @Inject constructor(private val api: ChatsApi, private val tokenStore: TokenStore) {
    /** Zwraca identyfikator zalogowanego użytkownika z bieżącej sesji. */
    fun currentUserId(): Long? = tokenStore.session()?.userId?.takeIf { it > 0 }

    /** Pobiera listę rozmów zalogowanego użytkownika. */
    suspend fun chats() = call { api.mine() }
    /**
     * Otwiera lub zakłada rozmowę bezpośrednią dla wskazanej pary użytkowników.
     *
     * @param peerId identyfikator rozmówcy.
     */
    suspend fun openDirect(peerId: Long) = call { api.openDirect(peerId) }
    /**
     * Pobiera podsumowanie wskazanej rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun chat(chatId: Long) = call { api.info(chatId) }
    /**
     * Pobiera fragment historii rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param beforeId opcjonalny kursor wiadomości, przed którą pobierana jest historia.
     * @param afterId opcjonalny kursor wiadomości, po której pobierana jest historia.
     */
    suspend fun messages(chatId: Long, beforeId: Long? = null, afterId: Long? = null) =
        call { api.messages(chatId, beforeId, afterId, PAGE_SIZE) }

    /**
     * Przekazuje wiadomość do wysłania w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun send(chatId: Long, text: String, clientId: String) = call { api.send(chatId, SendMessageRequest(text, clientId)) }
    /**
     * Przesyła plik do zapisu w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun upload(chatId: Long, media: ChatMediaDraft, file: MultipartBody.Part) =
        call { api.upload(chatId, media.kind.name, media.clientId, media.durationMs, file) }
    /**
     * Pobiera zawartość załącznika rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun download(chatId: Long, attachmentId: Long) = call { api.download(chatId, attachmentId) }
    /**
     * Pobiera aktualne potwierdzenia odczytu uczestników rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun readStates(chatId: Long) = call { api.readStates(chatId) }
    /**
     * Przesuwa kursor odczytu rozmowy do wskazanej wiadomości bez cofania jego pozycji.
     *
     * @param chatId identyfikator rozmowy.
     * @param messageId identyfikator wiadomości.
     */
    suspend fun markRead(chatId: Long, messageId: Long) = call { api.markRead(chatId, MarkChatReadRequest(messageId)).requireSuccess() }
    /**
     * Ukrywa rozmowę na liście bieżącego uczestnika, zachowując członkostwo i historię wiadomości.
     *
     * @param chatId identyfikator rozmowy.
     */
    suspend fun hide(chatId: Long) = call { api.hide(chatId).requireSuccess() }

    /** Kończy nieudaną odpowiedź HTTP wyjątkiem, aby obsłużyła ją warstwa repozytorium. */
    private fun Response<Unit>.requireSuccess() {
        if (!isSuccessful) throw HttpException(this)
    }

    /** Wykonuje żądanie rozmowy i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    /** Przechowuje deklaracje powiązane z typem [ChatRepository]. */
    companion object {
        const val PAGE_SIZE = 50
    }
}
