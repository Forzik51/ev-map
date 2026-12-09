package com.evmap.serverapp.features.event.application.command

import com.evmap.serverapp.features.event.domain.EventRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Cofa udostępnienie wydarzenia przez użytkownika. */
@Service
class RemoveShare(
    private val repo: EventRepositoryPort,
) {
    /**
     * Cofa udostępnienie wydarzenia przez użytkownika.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(eventId: Long, userId: Long) {
        repo.removeShare(eventId, userId)
    }
}
