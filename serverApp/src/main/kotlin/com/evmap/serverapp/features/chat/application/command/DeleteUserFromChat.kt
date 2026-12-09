package com.evmap.serverapp.features.chat.application.command

import com.evmap.serverapp.features.chat.domian.ChatRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa uczestnika z rozmowy. */
@Service
class DeleteUserFromChat(
    private val repo: ChatRepositoryPort,
) {
    /**
     * Usuwa uczestnika z rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(chatId: Long, userId: Long) {
        repo.removeUser(chatId, userId)
    }
}
