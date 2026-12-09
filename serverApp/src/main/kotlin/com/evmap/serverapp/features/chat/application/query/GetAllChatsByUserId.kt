package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.api.dto.ViewChat
import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera widoczne rozmowy wskazanego uczestnika. */
@Service
class GetAllChatsByUserId(
    private val readRepo: ChatReadRepository,
) {
    /**
     * Pobiera widoczne rozmowy wskazanego uczestnika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long): List<ViewChat> = readRepo.findByUserId(userId)
}
