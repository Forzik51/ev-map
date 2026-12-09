package com.evmap.serverapp.features.chat.application.command

import com.evmap.serverapp.features.chat.domian.ChatRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Aktualizuje nazwę rozmowy. */
@Service
class ChangeChatName(
    private val repo: ChatRepositoryPort,
) {
    /**
     * Aktualizuje nazwę rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    fun handle(chatId: Long, name: String) {
        repo.changeName(chatId, name)
    }
}
