package com.evmap.serverapp.features.chat.application.query

import com.evmap.serverapp.features.chat.api.dto.ViewChat
import com.evmap.serverapp.features.chat.infra.read.ChatReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera zestawienie rozmów. */
@Service
class GetAllChats(
    private val readRepo: ChatReadRepository,
) {
    /** Pobiera zestawienie rozmów. */
    fun handle(): List<ViewChat> = readRepo.findAll()
}
