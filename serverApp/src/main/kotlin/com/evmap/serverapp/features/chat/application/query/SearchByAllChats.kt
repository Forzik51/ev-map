package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.api.dto.ViewChat
import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Wyszukuje rozmowy dostępne dla użytkownika. */
@Service
class SearchByAllChats(
    private val readRepo: ChatReadRepository,
) {
    /**
     * Wyszukuje rozmowy dostępne dla użytkownika.
     *
     * @param query tekst wyszukiwania.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(query: String, userId: Long): List<ViewChat> = readRepo.searchByAllChats(query, userId)
}
