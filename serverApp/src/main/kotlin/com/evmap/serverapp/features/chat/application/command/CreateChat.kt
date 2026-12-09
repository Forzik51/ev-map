package com.evmap.serverapp.features.chat.application.command

import com.evmap.serverapp.features.chat.api.dto.CreateChat as CreateChatRequest
import com.evmap.serverapp.features.chat.domian.Chat
import com.evmap.serverapp.features.chat.domian.ChatRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Tworzy rozmowę i zapisuje jej uczestników. */
@Service
class CreateChat(private val repo: ChatRepositoryPort) {
    /**
     * Tworzy rozmowę i zapisuje jej uczestników.
     *
     * @param creatorUserId identyfikator twórcy rozmowy.
     */
    fun handle(dto: CreateChatRequest, creatorUserId: Long): Long =
        repo.save(
            chat = Chat(name = dto.name),
            creatorUserId = creatorUserId,
            participantUserIds = dto.participantUserIds
        )
}
