package com.evmap.serverapp.features.chat.application.command

import com.evmap.serverapp.features.chat.domian.ChatRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa wskazaną rozmowę i dane powiązane. */
@Service
class DeleteChat(
    private val repo: ChatRepositoryPort,
) {
    /**
     * Usuwa wskazaną rozmowę i dane powiązane.
     *
     * @param chatId identyfikator rozmowy.
     */
    fun handle(chatId: Long) {
        repo.delete(chatId)
    }
}
