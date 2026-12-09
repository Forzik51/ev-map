package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Wyszukuje wiadomości w jednej dostępnej rozmowie. */
@Service
class SearchByChat(
    private val readRepo: ChatReadRepository,
) {
    /**
     * Wyszukuje wiadomości w jednej dostępnej rozmowie.
     *
     * @param chatId identyfikator rozmowy.
     * @param query tekst wyszukiwania.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(chatId: Long, query: String, userId: Long): List<String> = readRepo.searchByChat(chatId, query, userId)
}
