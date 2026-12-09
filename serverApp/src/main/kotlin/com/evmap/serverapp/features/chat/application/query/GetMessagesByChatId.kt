package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.api.dto.ViewMessage
import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera fragment historii wskazanej rozmowy. */
@Service
class GetMessagesByChatId(
    private val readRepo: ChatReadRepository,
) {
    /**
     * Pobiera fragment historii wskazanej rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     * @param beforeId opcjonalny kursor wiadomości, przed którą pobierana jest historia.
     * @param afterId opcjonalny kursor wiadomości, po której pobierana jest historia.
     * @param limit maksymalna liczba zwracanych elementów.
     */
    fun handle(chatId: Long, userId: Long, beforeId: Long?, afterId: Long?, limit: Int?): List<ViewMessage> =
        readRepo.findMessages(
            chatId = chatId,
            userId = userId,
            beforeId = beforeId,
            afterId = afterId,
            limit = (limit ?: 50).coerceIn(1, 100),
        )
}
