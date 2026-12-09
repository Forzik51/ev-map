package com.evmap.serverapp.features.chat.application.command

import com.evmap.serverapp.features.chat.domian.ChatRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Dodaje uczestnika do wskazanej rozmowy. */
@Service
class AddUserToChat(
    private val repo: ChatRepositoryPort,
) {
    /**
     * Dodaje uczestnika do wskazanej rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(chatId: Long, userId: Long) {
        repo.addUser(chatId, userId)
    }
}
