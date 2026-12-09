package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.api.dto.ViewChat
import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera podsumowanie danej rozmowy dla jej uczestnika. */
@Service
class GetChatInfo(
    private val readRepo: ChatReadRepository,
) {
    /**
     * Pobiera podsumowanie danej rozmowy dla jej uczestnika.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(chatId: Long, userId: Long): ViewChat = readRepo.findById(chatId, userId)
}
